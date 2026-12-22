(function () {
  var ENV = window.__CUIDO_ENV__ || {};
  var SUPABASE_URL = String(ENV.SUPABASE_URL || "https://ufllwzofdsxydtzaccdz.supabase.co").replace(/\/+$/, "");
  var SUPABASE_ANON_KEY = String(
    ENV.SUPABASE_ANON_KEY ||
      "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InVmbGx3em9mZHN4eWR0emFjY2R6Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTczNTAzMTUsImV4cCI6MjExMjkyNjMxNX0.qmWJRRoLWrT1hyGAiQ6Opq59oG8-Wqsk5Y84b7p7e3U"
  ).trim();
  var ADMIN_EMAIL = "agencyarcadian@gmail.com";
  var DATA_AUTH_VERSION = "autorizacion-datos-v1-2026-12-17";
  var ANTI_BYPASS_WARNING =
    "Advertencia de Cuido: si acuerdan o pagan este servicio por fuera, pierden el pago protegido, la garantía, la reseña y el respaldo de Cuido. Mantén la conversación y el pago dentro de Cuido.";
  var SESSION_KEY = "cuido-sb-session";
  var ACCOUNT_CACHE_KEY = "cuido-sb-account-cache";

  function detectAntiBypassAttempt(rawText) {
    var txt = String(rawText || "").trim();
    if (!txt) return null;
    var low = txt.toLowerCase();
    // Teléfonos colombianos (ej. 3001234567, +57 300 123 4567, 604 123 4567) sin disparar por precios o fechas
    if (/(?:\+?57[\s.-]?)?(?:3\d{2}|60\d|6\d{2})[\s.-]?\d{3}[\s.-]?\d{4}/.test(txt)) {
      return "Número de teléfono";
    }
    if (/(?:^|\D)\d(?:[\s.-]?\d){9}(?:\D|$)/.test(txt)) {
      return "Número de contacto";
    }
    if (/\b(?:whatsapp|wasap|wsp|wa\.me|telegram|t\.me)\b|https?:\/\/\S+|escr[ií]beme al|ll[aá]mame al|mi n[uú]mero|mi cel/i.test(low)) {
      return "Enlace o mención de WhatsApp / contacto externo";
    }
    if (/p[aá]game por fuera|pagar por fuera|pago por fuera|por fuera de (?:cuido|la app|la plataforma)|acordemos por fuera|te pago directo|pagarte directo|pago directo|sin comisi[oó]n/i.test(low)) {
      return "Intento de acuerdo o pago por fuera";
    }
    var mentionsCuidoInside = /\bdentro de cuido\b|\ben cuido\b/.test(low) && !/por fuera/.test(low);
    if (!mentionsCuidoInside && /(?:mi|tu|al|por|otro|este|p[aá]same|env[ií]ame|transfi[eé]reme|cons[ií]gname)\s+(?:mi\s+)?(?:nequi|daviplata|bancolombia|cuenta|llave)|\b(?:nequi|daviplata)\b/i.test(low)) {
      return "Mención de Nequi u otra cuenta por fuera";
    }
    return null;
  }

  async function logAntiBypassAlert(auth, convId, convType, messageText, reason, platform) {
    if (!auth || !auth.user) return null;
    try {
      var profName = (auth.user.user_metadata && auth.user.user_metadata.nombre) || auth.user.email || "Usuario Cuido";
      var profRole = (auth.user.user_metadata && auth.user.user_metadata.rol) || "cliente";
      try {
        var pr = await sbRest("profiles?id=eq." + encodeURIComponent(auth.user.id) + "&select=nombre,rol&limit=1", { token: auth.token });
        if (pr.ok && Array.isArray(pr.data) && pr.data[0]) {
          profName = pr.data[0].nombre || profName;
          profRole = pr.data[0].rol || profRole;
        }
      } catch (e) {}
      var row = {
        user_id: auth.user.id,
        user_name: profName,
        user_email: auth.user.email || "",
        user_role: profRole,
        conversation_id: String(convId || ""),
        conversation_type: convType || "cuidador",
        message_text: String(messageText || "").slice(0, 1000),
        detected_reason: reason || "Posible pago o contacto por fuera",
        platform: platform || "web"
      };
      var ins = await sbRest("anti_bypass_alerts", {
        method: "POST",
        token: auth.token,
        prefer: "return=representation",
        body: row
      });
      if (ins.ok && Array.isArray(ins.data) && ins.data[0]) return ins.data[0];
    } catch (e) {}
    return null;
  }

  async function upsertProfileWithDataAuthFallback(tok, bodyObj) {
    var first = await sbRest("profiles?on_conflict=id", {
      method: "POST",
      token: tok,
      prefer: "resolution=merge-duplicates,return=representation",
      body: bodyObj
    });
    if (first.ok) return first;
    var errStr = JSON.stringify(first.data || "");
    if (/data_auth_|42703|PGRST204|column/i.test(errStr)) {
      var trimmed = Object.assign({}, bodyObj);
      delete trimmed.data_auth_accepted_at;
      delete trimmed.data_auth_version;
      delete trimmed.data_auth_role;
      delete trimmed.data_auth_platform;
      return await sbRest("profiles?on_conflict=id", {
        method: "POST",
        token: tok,
        prefer: "resolution=merge-duplicates,return=representation",
        body: trimmed
      });
    }
    return first;
  }

  var ZONE_COORDS = {
    "Medellín": [6.2442, -75.5812],
    "Laureles": [6.2455, -75.5955],
    "El Poblado": [6.2088, -75.5659],
    "Belén": [6.2305, -75.6032],
    "Envigado": [6.1719, -75.5869],
    "Itagüí": [6.1719, -75.6114],
    "Sabaneta": [6.1516, -75.6166]
  };

  function coordsForZone(zone) {
    return ZONE_COORDS[zone] || ZONE_COORDS["Medellín"];
  }

  var realFetch = window.fetch.bind(window);

  function loadSession() {
    try {
      var raw = localStorage.getItem(SESSION_KEY) || sessionStorage.getItem(SESSION_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch (e) {
      return null;
    }
  }

  function loadCachedAccount() {
    try {
      var raw = localStorage.getItem(ACCOUNT_CACHE_KEY) || sessionStorage.getItem(ACCOUNT_CACHE_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch (e) {
      return null;
    }
  }

  function saveCachedAccount(acc) {
    try {
      localStorage.removeItem(ACCOUNT_CACHE_KEY);
      sessionStorage.removeItem(ACCOUNT_CACHE_KEY);
      if (!acc) return;
      localStorage.setItem(ACCOUNT_CACHE_KEY, JSON.stringify(acc));
    } catch (e) {}
  }

  function saveSession(sess, persist) {
    try {
      localStorage.removeItem(SESSION_KEY);
      sessionStorage.removeItem(SESSION_KEY);
      if (!sess) {
        localStorage.removeItem("cuido-token");
        sessionStorage.removeItem("cuido-token");
        saveCachedAccount(null);
        return;
      }
      var keepInLocal = persist !== false || Boolean(sess.refresh_token);
      var target = keepInLocal ? localStorage : sessionStorage;
      target.setItem(SESSION_KEY, JSON.stringify(sess));
      if (sess.access_token) {
        target.setItem("cuido-token", sess.access_token);
      }
    } catch (e) {}
  }

  // Sincronizar token persistido antes de que monte React para mantener sesión tras cerrar/abrir pestaña o navegador
  (function bootstrapPersistedToken() {
    try {
      var sess = loadSession();
      if (sess && sess.access_token) {
        localStorage.setItem(SESSION_KEY, JSON.stringify(sess));
        localStorage.setItem("cuido-token", sess.access_token);
      } else {
        var orphanTok = sessionStorage.getItem("cuido-token");
        if (orphanTok && !localStorage.getItem("cuido-token")) {
          localStorage.setItem("cuido-token", orphanTok);
        }
      }
    } catch (e) {}
  })();

  function getActiveToken(argToken) {
    var sess = loadSession();
    if (sess && sess.access_token) return sess.access_token;
    if (argToken) return argToken;
    try {
      return localStorage.getItem("cuido-token") || sessionStorage.getItem("cuido-token") || "";
    } catch (e) {
      return "";
    }
  }

  async function ensureFreshToken(argToken, forceRefresh) {
    var sess = loadSession();
    var token = getActiveToken(argToken);
    if (!sess) return token;
    var nowSec = Math.floor(Date.now() / 1000);
    if (sess.refresh_token && (forceRefresh || !sess.expires_at || sess.expires_at - nowSec < 120)) {
      try {
        var res = await realFetch(SUPABASE_URL + "/auth/v1/token?grant_type=refresh_token", {
          method: "POST",
          headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
          body: JSON.stringify({ refresh_token: sess.refresh_token })
        });
        if (res.ok) {
          var refreshed = await res.json();
          if (refreshed.access_token) {
            sess.access_token = refreshed.access_token;
            sess.refresh_token = refreshed.refresh_token || sess.refresh_token;
            sess.expires_at = Math.floor(Date.now() / 1000) + (refreshed.expires_in || 3600);
            if (refreshed.user) sess.user = refreshed.user;
            saveSession(sess, true);
            return sess.access_token;
          }
        }
      } catch (e) {}
    }
    return sess.access_token || token;
  }

  async function sbRest(path, opts) {
    opts = opts || {};
    var token = opts.token !== undefined ? opts.token : await ensureFreshToken();
    var headers = {
      apikey: SUPABASE_ANON_KEY,
      Authorization: "Bearer " + (token || SUPABASE_ANON_KEY)
    };
    if (opts.body !== undefined) headers["content-type"] = "application/json";
    if (opts.prefer) headers.Prefer = opts.prefer;
    var res = await realFetch(SUPABASE_URL + "/rest/v1/" + path, {
      method: opts.method || "GET",
      headers: headers,
      body: opts.body !== undefined ? JSON.stringify(opts.body) : undefined
    });
    var text = await res.text();
    var json = null;
    try {
      json = text ? JSON.parse(text) : null;
    } catch (e) {
      json = null;
    }
    return { ok: res.ok, status: res.status, data: json, raw: text };
  }

  function requireOk(res, fallbackMsg) {
    if (res.ok) return res.data;
    var msg = (res.data && (res.data.message || res.data.error_description || res.data.msg)) || "";
    var code = res.data && res.data.code;
    if (res.status === 401 && msg.toLowerCase().indexOf("invalid api key") !== -1) {
      throw new Error(
        "La clave API de Supabase no es válida o fue cambiada en tu proyecto. Actualiza VITE_SUPABASE_ANON_KEY."
      );
    }
    if (code === "42501" || res.status === 401 || code === "PGRST205" || res.status === 404) {
      throw new Error(
        "Permiso o tabla pendiente en Supabase (" + (code || res.status) + "): " + (msg || "revisa schema.sql y tu sesión.")
      );
    }
    throw new Error(msg || fallbackMsg || "No pudimos completar la operación.");
  }

  function base64ToBlob(dataBase64, mimeType) {
    var bin = atob(dataBase64);
    var len = bin.length;
    var arr = new Uint8Array(len);
    for (var i = 0; i < len; i++) arr[i] = bin.charCodeAt(i);
    return new Blob([arr], { type: mimeType || "image/webp" });
  }

  function extForMime(mime) {
    if (mime === "image/png") return "png";
    if (mime === "image/jpeg" || mime === "image/jpg") return "jpg";
    return "webp";
  }

  async function uploadPhoto(bucket, objectPath, photoObj, token) {
    if (!photoObj || !photoObj.dataBase64) return null;
    var blob = base64ToBlob(photoObj.dataBase64, photoObj.mimeType);
    var tok = token || (await ensureFreshToken());
    var res = await realFetch(SUPABASE_URL + "/storage/v1/object/" + bucket + "/" + objectPath, {
      method: "POST",
      headers: {
        apikey: SUPABASE_ANON_KEY,
        Authorization: "Bearer " + (tok || SUPABASE_ANON_KEY),
        "content-type": photoObj.mimeType || "image/webp",
        "x-upsert": "true"
      },
      body: blob
    });
    if (!res.ok) {
      var errTxt = await res.text();
      throw new Error("No se pudo subir la imagen al bucket '" + bucket + "': " + errTxt);
    }
    if (bucket === "fotos" || bucket === "qr") {
      return SUPABASE_URL + "/storage/v1/object/public/" + bucket + "/" + objectPath;
    }
    return "private:" + bucket + "/" + objectPath;
  }

  async function resolveStorageUrl(val, token) {
    if (!val) return null;
    if (val.indexOf("private:") !== 0) return val;
    var rest = val.slice("private:".length);
    var slash = rest.indexOf("/");
    if (slash === -1) return null;
    var bucket = rest.slice(0, slash);
    var objPath = rest.slice(slash + 1);
    var tok = token || (await ensureFreshToken());
    if (!tok) return null;
    try {
      var res = await realFetch(SUPABASE_URL + "/storage/v1/object/sign/" + bucket + "/" + objPath, {
        method: "POST",
        headers: {
          apikey: SUPABASE_ANON_KEY,
          Authorization: "Bearer " + tok,
          "content-type": "application/json"
        },
        body: JSON.stringify({ expiresIn: 3600 })
      });
      if (!res.ok) return null;
      var data = await res.json();
      if (data && data.signedURL) {
        return data.signedURL.indexOf("http") === 0 ? data.signedURL : SUPABASE_URL + "/storage/v1" + data.signedURL;
      }
      if (data && data.signedUrl) return data.signedUrl;
    } catch (e) {}
    return null;
  }

  async function getAuthUser(token) {
    var tok = await ensureFreshToken(token, false);
    if (!tok) return null;
    try {
      var res = await realFetch(SUPABASE_URL + "/auth/v1/user", {
        headers: { apikey: SUPABASE_ANON_KEY, Authorization: "Bearer " + tok }
      });
      if (res.status === 401 || res.status === 403) {
        var refreshedTok = await ensureFreshToken(tok, true);
        if (refreshedTok && refreshedTok !== tok) {
          tok = refreshedTok;
          res = await realFetch(SUPABASE_URL + "/auth/v1/user", {
            headers: { apikey: SUPABASE_ANON_KEY, Authorization: "Bearer " + tok }
          });
        }
      }
      if (res.ok) {
        var u = await res.json();
        if (u && u.id) return { user: u, token: tok };
      }
    } catch (e) {}
    var sessFallback = loadSession();
    if (sessFallback && sessFallback.user && sessFallback.user.id) {
      return { user: sessFallback.user, token: sessFallback.access_token || tok, offlineFallback: true };
    }
    return null;
  }

  function mapCaregiver(row) {
    var prof = row.profiles || {};
    var servicesRows = Array.isArray(row.caregiver_services) ? row.caregiver_services : [];
    var details = Array.isArray(row.service_details) && row.service_details.length
      ? row.service_details
      : servicesRows.map(function (s) {
          return {
            key: s.tipo,
            zone: s.zona || row.zona || "Medellín",
            neighborhood: s.zona_detalle || "",
            priceCop: Number(s.precio_cop) || 0,
            priceUnit: s.unidad || "dia",
            experienceYears: Number(row.anos_experiencia) || 0
          };
        });
    var precios = row.precios && typeof row.precios === "object" ? row.precios : {};
    var services = Array.isArray(row.servicios) && row.servicios.length
      ? row.servicios
      : details.length
        ? details.map(function (d) { return d.key; })
        : Object.keys(precios);
    var firstDetail = details[0] || {};
    var firstPrice = firstDetail.priceCop || Number(Object.values(precios)[0]) || 40000;
    return {
      id: row.id,
      profileId: row.profile_id,
      isExample: false,
      name: row.nombre || prof.nombre || "Cuidador Cuido",
      specialty: row.especialidad || row.categoria || "Cuidado integral de mascotas",
      services: services.length ? services : [row.categoria || "paseo"],
      pets: Array.isArray(row.tipos_mascota) && row.tipos_mascota.length === 1 ? row.tipos_mascota[0].toLowerCase() : "ambos",
      zone: row.zona || "Medellín",
      neighborhood: row.zona_detalle || "",
      priceCop: firstPrice,
      priceUnit: firstDetail.priceUnit || "dia",
      experienceYears: Number(row.anos_experiencia) || 0,
      servicePrices: Object.keys(precios).length
        ? precios
        : Object.fromEntries(details.map(function (d) { return [d.key, d.priceCop]; })),
      serviceDetails: details,
      nequiNumber: row.nequi_number || "",
      nequiQrUrl: row.qr_nequi_url || null,
      nuAccount: row.nu_account || "",
      nuQrUrl: row.qr_nu_url || null,
      bancolombiaAccount: row.bancolombia_account || "",
      bancolombiaQrUrl: row.qr_bancolombia_url || null,
      photoUrl: row.foto_perfil_url || prof.foto_url || null,
      bannerUrls: Array.isArray(row.banners) ? row.banners.filter(Boolean) : [],
      available: row.activo !== false,
      verified: Boolean(row.verified),
      rating: (Number(row.review_count) || 0) > 0 && row.calificacion_promedio != null ? Number(row.calificacion_promedio) : null,
      reviewCount: Number(row.review_count) || 0,
      bio: row.experiencia || "",
      createdAt: row.creado_en || new Date().toISOString()
    };
  }

  function mapStore(row) {
    var products = Array.isArray(row.store_products) ? row.store_products : [];
    products = products
      .filter(function (p) { return p.activo !== false; })
      .sort(function (a, b) { return (a.orden || 0) - (b.orden || 0); });
    return {
      id: row.id,
      profileId: row.profile_id,
      isExample: false,
      name: row.nombre || "",
      category: row.categoria || "alimentos",
      zone: row.zona || "Medellín",
      neighborhood: row.zona_detalle || row.zona || "",
      address: row.direccion || "",
      description: row.descripcion || "",
      products: products.map(function (p) { return p.nombre; }).join(", "),
      catalog: products.map(function (p) {
        return {
          id: p.id,
          name: p.nombre,
          detail: p.presentacion || "",
          priceCop: Number(p.precio_cop) || 0,
          description: p.descripcion || "",
          photoUrl: p.foto_url || null
        };
      }),
      notProducts: row.no_vende_texto || (Array.isArray(row.no_vende) ? row.no_vende.join(", ") : ""),
      hours: row.horario || "",
      delivery: Boolean(row.hace_domicilios),
      phone: "",
      email: "",
      ownerName: row.owner_name || "",
      plan: row.plan || "basico",
      status: row.status || (row.activo ? "aprobada" : "pendiente"),
      photoUrl: row.foto_url || null,
      contractAcceptedAt: row.contract_accepted_at || "",
      createdAt: row.creado_en || new Date().toISOString(),
      lat: row.latitud || coordsForZone(row.zona)[0],
      lng: row.longitud || coordsForZone(row.zona)[1]
    };
  }

  function computeAmounts(amountCop, pct) {
    var total = Math.max(0, Math.round(Number(amountCop) || 0));
    var rate = Math.min(50, Math.max(0, Number(pct != null ? pct : 12)));
    var commission = Math.round((total * rate) / 100);
    return {
      total: total,
      commissionPercent: rate,
      commissionCop: commission,
      caregiverPayoutCop: Math.max(0, total - commission)
    };
  }

  async function mapPayment(p, token, reqMap, cgMap, profMap, viewer) {
    var req = (reqMap && reqMap[p.solicitud_id]) || {};
    var cg = (cgMap && cgMap[p.cuidador_id]) || {};
    var cli = (profMap && profMap[p.cliente_id]) || {};
    var isAdminViewer = Boolean(viewer && viewer.email && viewer.email.toLowerCase() === ADMIN_EMAIL);
    var isCaregiverOwner = Boolean(viewer && cg && cg.profile_id && viewer.id === cg.profile_id);
    var canSeeInternalSplit = isAdminViewer || isCaregiverOwner;
    var pct = canSeeInternalSplit ? (p.commission_percent != null ? Number(p.commission_percent) : 12) : 0;
    var amt = Number(p.total_cop || p.monto_cop || 0);
    var comm = canSeeInternalSplit
      ? (p.commission_cop != null ? Number(p.commission_cop) : Number(p.comision_cuidador_cop || 0))
      : 0;
    var pay = canSeeInternalSplit
      ? (p.caregiver_payout_cop != null ? Number(p.caregiver_payout_cop) : Math.max(0, amt - comm))
      : 0;
    var signedReceipt = await resolveStorageUrl(p.comprobante_url, token);
    return {
      id: p.id,
      requestId: p.solicitud_id,
      caregiverId: p.cuidador_id,
      caregiverPhotoUrl: cg.foto_perfil_url || (cg.profiles && cg.profiles.foto_url) || null,
      caregiverZone: cg.zona || "Medellín",
      clientId: p.cliente_id,
      clientName: req.cliente_nombre || cli.nombre || "Cliente Cuido",
      caregiverName: cg.nombre || (cg.profiles && cg.profiles.nombre) || "Cuidador Cuido",
      service: req.servicio || "",
      petName: (req.mascota && req.mascota.nombre) || "",
      startDate: req.fecha || "",
      endDate: req.fecha_fin || req.fecha || "",
      method: p.metodo || "nequi",
      amountCop: amt,
      commissionPercent: pct,
      commissionCop: comm,
      caregiverPayoutCop: pay,
      folio: p.folio || ("CUIDO-" + String(p.id).slice(0, 6).toUpperCase()),
      status: p.estado || "pendiente_verificacion",
      receiptUrl: signedReceipt,
      requestStatus: req.estado || "pendiente",
      caregiverFinishedAt: req.caregiver_finished_at || null,
      clientConfirmedAt: req.client_confirmed_at || null,
      createdAt: p.creado_en || new Date().toISOString(),
      releasedAt: p.liberado_en || null
    };
  }

  function mapRequest(r, cgMap, profMap, payMap, viewer) {
    var cg = (cgMap && cgMap[r.cuidador_id]) || {};
    var cli = (profMap && profMap[r.cliente_id]) || {};
    var p = payMap && payMap[r.id];
    var m = r.mascota || {};
    var isAdminViewer = Boolean(viewer && viewer.email && viewer.email.toLowerCase() === ADMIN_EMAIL);
    var isCaregiverOwner = Boolean(viewer && cg && cg.profile_id && viewer.id === cg.profile_id);
    var canSeeInternalSplit = isAdminViewer || isCaregiverOwner;
    return {
      id: r.id,
      caregiverId: r.cuidador_id,
      caregiverName: cg.nombre || (cg.profiles && cg.profiles.nombre) || "Cuidador",
      caregiverPhotoUrl: cg.foto_perfil_url || (cg.profiles && cg.profiles.foto_url) || null,
      caregiverZone: cg.zona || "Medellín",
      caregiverNeighborhood: cg.zona_detalle || "",
      clientId: r.cliente_id,
      clientName: r.cliente_nombre || cli.nombre || "Cliente",
      hasClientAccount: Boolean(r.cliente_id),
      petType: m.tipo || "perro",
      petName: m.nombre || "Mascota",
      service: r.servicio || "paseo",
      servicePriceCop: Number(r.precio_cop) || 0,
      priceCop: Number(r.precio_cop) || 0,
      priceUnit: "dia",
      startDate: r.fecha || "",
      endDate: r.fecha_fin || r.fecha || "",
      message: r.mensaje || "",
      status: r.estado || "pendiente",
      flowStatus: r.flujo_estado || "solicitado",
      caregiverFinishedAt: r.caregiver_finished_at || null,
      clientConfirmedAt: r.client_confirmed_at || null,
      paymentStatus: p ? p.status : null,
      paymentMethod: p ? p.method : null,
      paymentAmountCop: p ? p.amountCop : 0,
      paymentCommissionCop: canSeeInternalSplit && p ? p.commissionCop : 0,
      paymentPayoutCop: canSeeInternalSplit && p ? p.caregiverPayoutCop : 0,
      paymentFolio: p ? p.folio : "",
      createdAt: r.creado_en || new Date().toISOString()
    };
  }

  function normalizePetTipoDb(t) {
    var low = String(t || "").trim().toLowerCase();
    if (low === "gato") return "Gato";
    if (low === "otro") return "Otro";
    return "Perro";
  }

  async function writePetSafe(userId, token, payloadObj, existingId) {
    var cloned = Object.assign({}, payloadObj, {
      profile_id: userId,
      tipo: normalizePetTipoDb(payloadObj.tipo)
    });
    var exec = function (body) {
      if (existingId) {
        return sbRest("pets?id=eq." + encodeURIComponent(existingId), { method: "PATCH", token: token, body: body });
      }
      return sbRest("pets", { method: "POST", token: token, body: body });
    };
    var res = await exec(cloned);
    if (res.ok) return res;
    if (cloned.cuidados_especiales !== undefined) {
      var noCare = Object.assign({}, cloned);
      delete noCare.cuidados_especiales;
      var resNoCare = await exec(noCare);
      if (resNoCare.ok) return resNoCare;
      var lowFallback = Object.assign({}, noCare, { tipo: String(cloned.tipo || "Perro").toLowerCase() });
      return exec(lowFallback);
    }
    var lowOnly = Object.assign({}, cloned, { tipo: String(cloned.tipo || "Perro").toLowerCase() });
    return exec(lowOnly);
  }

  async function buildAccount(user, token) {
    var email = String(user.email || "").toLowerCase();
    var pRes = await sbRest("profiles?id=eq." + encodeURIComponent(user.id) + "&select=*", { token: token });
    var prof = pRes.ok && Array.isArray(pRes.data) && pRes.data[0] ? pRes.data[0] : null;
    var petRes = await sbRest("pets?profile_id=eq." + encodeURIComponent(user.id) + "&select=*&limit=1", { token: token });
    var pet = petRes.ok && Array.isArray(petRes.data) && petRes.data[0] ? petRes.data[0] : null;
    var cgRes = await sbRest("caregivers?profile_id=eq." + encodeURIComponent(user.id) + "&select=id&limit=1", { token: token });
    var cg = cgRes.ok && Array.isArray(cgRes.data) && cgRes.data[0] ? cgRes.data[0] : null;
    var stRes = await sbRest("stores?profile_id=eq." + encodeURIComponent(user.id) + "&select=id&limit=1", { token: token });
    var st = stRes.ok && Array.isArray(stRes.data) && stRes.data[0] ? stRes.data[0] : null;
    var uMeta = (user && user.user_metadata) || {};

    var roles = prof && Array.isArray(prof.roles) && prof.roles.length ? prof.roles.slice() : [];
    var primaryRole = email === ADMIN_EMAIL ? "admin" : (prof && prof.rol) || (cg ? "cuidador" : st ? "tienda" : "cliente");
    if (roles.indexOf(primaryRole) === -1 && primaryRole !== "admin") roles.push(primaryRole);
    if (cg && roles.indexOf("cuidador") === -1) roles.push("cuidador");
    if (st && roles.indexOf("tienda") === -1) roles.push("tienda");
    if (roles.indexOf("cliente") === -1 && primaryRole !== "tienda") roles.push("cliente");
    if (email === ADMIN_EMAIL && roles.indexOf("admin") === -1) roles.unshift("admin");

    return {
      id: user.id,
      name: (prof && prof.nombre) || uMeta.nombre || email.split("@")[0] || "Usuario Cuido",
      email: email,
      role: primaryRole,
      roles: roles,
      photoUrl: (prof && prof.foto_url) || null,
      petName: (pet && pet.nombre) || uMeta.pet_name || "",
      petType: String((pet && pet.tipo) || uMeta.pet_type || "perro").toLowerCase(),
      petBreed: (pet && pet.raza) || uMeta.pet_breed || "",
      petAge: (pet && pet.edad) || uMeta.pet_age || "",
      petPhotoUrl: (pet && pet.foto_url) || uMeta.pet_photo_url || null,
      petCareNotes: (pet && pet.cuidados_especiales) || uMeta.pet_care_notes || "",
      caregiverId: cg ? cg.id : null,
      storeId: st ? st.id : null,
      zone: (prof && prof.zona) || "Medellín",
      category: (prof && prof.categoria) || "",
      experienceYears: prof && prof.anos_experiencia != null ? Number(prof.anos_experiencia) : 0,
      contractAcceptedAt: (prof && prof.contract_accepted_at) || "",
      contractKind: primaryRole,
      hasPassword: true,
      createdAt: (prof && prof.creado_en) || user.created_at || new Date().toISOString()
    };
  }

  async function handleAction(action, args) {
    args = args || {};
    var token = await ensureFreshToken(args.token);

    switch (action) {
      case "me": {
        if (!token) {
          var cachedOnly = loadCachedAccount();
          var sessOnly = loadSession();
          if (cachedOnly && sessOnly && sessOnly.access_token) {
            return { account: cachedOnly };
          }
          return { account: null };
        }
        var auth = await getAuthUser(token);
        if (!auth) {
          var cachedAcc = loadCachedAccount();
          return { account: cachedAcc || null };
        }
        try {
          var acc = await buildAccount(auth.user, auth.token);
          saveCachedAccount(acc);
          return { account: acc };
        } catch (e) {
          var fallbackAcc = loadCachedAccount();
          if (fallbackAcc) return { account: fallbackAcc };
          throw e;
        }
      }

      case "logout": {
        if (token) {
          try {
            await realFetch(SUPABASE_URL + "/auth/v1/logout", {
              method: "POST",
              headers: { apikey: SUPABASE_ANON_KEY, Authorization: "Bearer " + token }
            });
          } catch (e) {}
        }
        saveSession(null);
        return { ok: true };
      }

      case "login": {
        var email = String(args.email || "").trim().toLowerCase();
        var password = String(args.password || "");
        var requestedRole = args.role || "cliente";
        var res = await realFetch(SUPABASE_URL + "/auth/v1/token?grant_type=password", {
          method: "POST",
          headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
          body: JSON.stringify({ email: email, password: password })
        });
        var data = await res.json();
        if (!res.ok || !data.access_token) {
          var errMsg = String(data.error_description || data.msg || data.message || "").toLowerCase();
          if (errMsg.indexOf("email not confirmed") !== -1) {
            return { error: "Tu correo aún no ha sido confirmado. Revisa tu bandeja de entrada y abre el enlace de confirmación." };
          }
          return { error: "Correo o contraseña incorrectos. Verifica tus datos o usa «¿Olvidaste tu contraseña?»." };
        }
        var sess = {
          access_token: data.access_token,
          refresh_token: data.refresh_token,
          expires_at: Math.floor(Date.now() / 1000) + (data.expires_in || 3600),
          user: data.user
        };
        saveSession(sess, true);
        var pRes = await sbRest("profiles?id=eq." + encodeURIComponent(data.user.id) + "&select=*", { token: data.access_token });
        if (pRes.ok && Array.isArray(pRes.data)) {
          var isAdm = email === ADMIN_EMAIL;
          var targetRole = isAdm ? "admin" : (requestedRole === "admin" ? "cliente" : requestedRole);
          var existing = pRes.data[0];
          if (!existing) {
            var pendingRaw = null;
            try { pendingRaw = localStorage.getItem("cuido-pending-signup-" + email); } catch (e) {}
            var pending = pendingRaw ? JSON.parse(pendingRaw) : null;
            var pRole = isAdm ? "admin" : (pending && pending.role !== "admin" ? pending.role : targetRole);
            await upsertProfileWithDataAuthFallback(data.access_token, {
              id: data.user.id,
              nombre: isAdm ? "Edwin Guzmán" : ((pending && pending.name) || email.split("@")[0]),
              correo: email,
              celular: (pending && pending.phone) || "",
              whatsapp: "",
              rol: pRole,
              roles: isAdm ? ["admin"] : (pRole === "cuidador" ? ["cuidador", "cliente"] : [pRole]),
              categoria: (pending && pending.category) || "",
              experiencia: (pending && pending.experience) || "",
              anos_experiencia: (pending && pending.experienceYears) || 0,
              zona: (pending && pending.zone) || "Medellín",
              contract_accepted_at: (pending && pending.contractAcceptedAt) || new Date().toISOString(),
              contract_version: "2026-12-16",
              data_auth_accepted_at: (pending && pending.dataAuthAcceptedAt) || new Date().toISOString(),
              data_auth_version: (pending && pending.dataAuthVersion) || DATA_AUTH_VERSION,
              data_auth_role: pRole,
              data_auth_platform: "web"
            });
            if (pending && pending.role === "cliente" && pending.petName) {
              await writePetSafe(data.user.id, data.access_token, {
                nombre: pending.petName,
                tipo: pending.petType || "perro",
                raza: pending.petBreed || "",
                edad: pending.petAge || ""
              });
            } else if (pending && pending.role === "cuidador") {
              var pc = coordsForZone(pending.zone || "Medellín");
              await sbRest("caregivers", {
                method: "POST",
                token: data.access_token,
                body: {
                  profile_id: data.user.id,
                  nombre: pending.name || email.split("@")[0],
                  especialidad: pending.category || "Cuidado integral de mascotas",
                  categoria: pending.category || "guarderia",
                  anos_experiencia: pending.experienceYears || 0,
                  experiencia: pending.experience || "",
                  zona: pending.zone || "Medellín",
                  latitud: pc[0],
                  longitud: pc[1],
                  servicios: pending.category ? [pending.category] : ["guarderia"],
                  precios: { [pending.category || "guarderia"]: 40000 },
                  service_details: [{ key: pending.category || "guarderia", zone: pending.zone || "Medellín", neighborhood: "", priceCop: 40000, priceUnit: "dia", experienceYears: pending.experienceYears || 0 }],
                  activo: true,
                  verified: false
                }
              });
            }
            try { localStorage.removeItem("cuido-pending-signup-" + email); } catch (e) {}
          } else {
            var actualRole = isAdm ? "admin" : (existing.rol || "cliente");
            if (isAdm && existing.rol !== "admin") {
              await sbRest("profiles?id=eq." + encodeURIComponent(data.user.id), {
                method: "PATCH",
                token: data.access_token,
                body: { rol: "admin", roles: ["admin"] }
              });
            }
          }
        }
        return { token: data.access_token };
      }

      case "registerAccount": {
        if (!args.contractAccepted) {
          return { error: "Debes leer y aceptar el contrato y normas de Cuido para crear tu cuenta." };
        }
        if (!args.dataAuthAccepted) {
          return { error: "Para crear tu cuenta debes autorizar el tratamiento de tus datos personales." };
        }
        var regEmail = String(args.email || "").trim().toLowerCase();
        var regPass = String(args.password || "");
        var regRole = regEmail === ADMIN_EMAIL ? "admin" : args.role === "cuidador" ? "cuidador" : "cliente";
        var acceptedAtNow = new Date().toISOString();
        var dataAuthAt = acceptedAtNow;
        var dataAuthVer = args.dataAuthVersion || DATA_AUTH_VERSION;
        var dataAuthPlat = args.dataAuthPlatform || "web";
        var sRes = await realFetch(SUPABASE_URL + "/auth/v1/signup", {
          method: "POST",
          headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
          body: JSON.stringify({
            email: regEmail,
            password: regPass,
            data: {
              nombre: args.name,
              rol: regRole,
              data_auth_accepted_at: dataAuthAt,
              data_auth_version: dataAuthVer,
              data_auth_role: regRole,
              data_auth_platform: dataAuthPlat
            }
          })
        });
        var sData = {};
        try { sData = await sRes.json(); } catch (e) { sData = {}; }
        var msgLower = String(sData.msg || sData.message || sData.error_description || "").toLowerCase();
        if (sRes.status === 401 && msgLower.indexOf("invalid api key") !== -1) {
          return { error: "La clave API de Supabase fue cambiada o deshabilitada. Actualiza la clave anon/publishable en Supabase y Vercel." };
        }
        var idList = sData.identities || (sData.user && sData.user.identities);
        if (
          !sRes.ok ||
          (Array.isArray(idList) && idList.length === 0) ||
          msgLower.indexOf("already registered") !== -1 ||
          msgLower.indexOf("already exists") !== -1
        ) {
          if (
            msgLower.indexOf("already registered") !== -1 ||
            msgLower.indexOf("already exists") !== -1 ||
            (Array.isArray(idList) && idList.length === 0)
          ) {
            return { error: "Este correo ya tiene una cuenta en Cuido. Por favor inicia sesión con tu contraseña." };
          }
          return { error: sData.msg || sData.message || "No se pudo crear la cuenta en Supabase Auth." };
        }
        var tok = sData.access_token || (sData.session && sData.session.access_token) || "";
        var rTok = sData.refresh_token || (sData.session && sData.session.refresh_token) || "";
        var expIn = sData.expires_in || (sData.session && sData.session.expires_in) || 3600;
        var sUser = sData.user || (sData.session && sData.session.user) || null;
        if (!tok) {
          try {
            var autoLoginRes = await realFetch(SUPABASE_URL + "/auth/v1/token?grant_type=password", {
              method: "POST",
              headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
              body: JSON.stringify({ email: regEmail, password: regPass })
            });
            if (autoLoginRes.ok) {
              var alData = await autoLoginRes.json();
              if (alData && alData.access_token) {
                tok = alData.access_token;
                rTok = alData.refresh_token || rTok;
                expIn = alData.expires_in || expIn;
                sUser = alData.user || sUser;
              }
            }
          } catch (e) {}
        }
        if (!tok) {
          try {
            localStorage.setItem(
              "cuido-pending-signup-" + regEmail,
              JSON.stringify({
                name: String(args.name || "").trim(),
                role: regRole,
                phone: String(args.phone || "").trim(),
                category: args.category || "",
                experience: String(args.experience || "").trim(),
                experienceYears: args.experienceYears != null ? Number(args.experienceYears) : 0,
                zone: args.zone || "Medellín",
                petName: String(args.petName || "").trim(),
                petType: args.petType || "perro",
                petBreed: String(args.petBreed || "").trim(),
                petAge: String(args.petAge || "").trim(),
                contractAcceptedAt: acceptedAtNow,
                dataAuthAcceptedAt: dataAuthAt,
                dataAuthVersion: dataAuthVer,
                dataAuthRole: regRole,
                dataAuthPlatform: dataAuthPlat
              })
            );
          } catch (e) {}
          return { error: "Cuenta creada. Revisa tu correo para confirmarla y luego inicia sesión aquí." };
        }
        var uid = (sUser && sUser.id) || sData.id;
        saveSession(
          {
            access_token: tok,
            refresh_token: rTok,
            expires_at: Math.floor(Date.now() / 1000) + expIn,
            user: sUser
          },
          true
        );
        var regPhotoUrl = args.photo
          ? await uploadPhoto("fotos", "profiles/" + uid + "/avatar_" + Date.now() + "." + extForMime(args.photo.mimeType), args.photo, tok)
          : "";
        var acceptedAt = acceptedAtNow;
        var profWrite = await upsertProfileWithDataAuthFallback(tok, {
          id: uid,
          nombre: String(args.name || "").trim(),
          correo: regEmail,
          celular: String(args.phone || "").trim(),
          whatsapp: "",
          rol: regRole,
          roles: regRole === "cuidador" ? ["cuidador", "cliente"] : [regRole],
          categoria: args.category || "",
          experiencia: args.experience || "",
          anos_experiencia: args.experienceYears != null ? Number(args.experienceYears) : 0,
          foto_url: regPhotoUrl || "",
          zona: args.zone || "Medellín",
          contract_accepted_at: acceptedAt,
          contract_version: "2026-12-16",
          data_auth_accepted_at: dataAuthAt,
          data_auth_version: dataAuthVer,
          data_auth_role: regRole,
          data_auth_platform: dataAuthPlat
        });
        requireOk(profWrite, "Cuenta creada, pero falta ejecutar schema.sql en Supabase.");
        if (regRole === "cliente" && args.petName) {
          await writePetSafe(uid, tok, {
            nombre: String(args.petName || "").trim(),
            tipo: args.petType || "perro",
            raza: String(args.petBreed || "").trim(),
            edad: String(args.petAge || "").trim()
          });
        } else if (regRole === "cuidador") {
          var coords = coordsForZone(args.zone || "Medellín");
          var rawServices = Array.isArray(args.serviceDetails) && args.serviceDetails.length
            ? args.serviceDetails
            : null;
          var catLow = String(args.category || "").toLowerCase();
          var fallbackCatKey = catLow.indexOf("paseo") !== -1 ? "paseo"
            : catLow.indexOf("gato") !== -1 ? "gatos"
            : catLow.indexOf("hospedaje") !== -1 || catLow.indexOf("alojamiento") !== -1 ? "hospedaje"
            : catLow.indexOf("visita") !== -1 ? "visitas"
            : catLow.indexOf("baño") !== -1 || catLow.indexOf("bano") !== -1 ? "bano"
            : catLow.indexOf("entrena") !== -1 || catLow.indexOf("adiestra") !== -1 ? "entrenamiento"
            : "guarderia";
          var normalizedServices = rawServices
            ? rawServices.map(function (sd) {
                return {
                  key: sd.key || fallbackCatKey,
                  zone: sd.zone || args.zone || "Medellín",
                  neighborhood: String(sd.neighborhood || "").trim(),
                  priceCop: Number(sd.priceCop) || 40000,
                  priceUnit: sd.priceUnit || "dia",
                  experienceYears: sd.experienceYears != null ? Number(sd.experienceYears) : (Number(args.experienceYears) || 0)
                };
              })
            : [{ key: fallbackCatKey, zone: args.zone || "Medellín", neighborhood: "", priceCop: 40000, priceUnit: "dia", experienceYears: Number(args.experienceYears) || 0 }];
          var uploadedBannersReg = [];
          var bFilesReg = Array.isArray(args.bannerFiles) ? args.bannerFiles : [];
          for (var bri = 0; bri < bFilesReg.length && bri < 3; bri++) {
            var bRegUrl = await uploadPhoto(
              "fotos",
              "caregivers/" + uid + "/banner_" + Date.now() + "_" + bri + "." + extForMime(bFilesReg[bri].mimeType),
              bFilesReg[bri],
              tok
            );
            if (bRegUrl) uploadedBannersReg.push(bRegUrl);
          }
          var svcKeys = normalizedServices.map(function (s) { return s.key; });
          var preciosObj = {};
          normalizedServices.forEach(function (s) { preciosObj[s.key] = s.priceCop; });
          var cgUp = await sbRest("caregivers?on_conflict=profile_id", {
            method: "POST",
            token: tok,
            prefer: "resolution=merge-duplicates,return=representation",
            body: {
              profile_id: uid,
              nombre: String(args.name || "").trim(),
              especialidad: args.category || "Cuidado integral de mascotas",
              categoria: svcKeys[0] || fallbackCatKey,
              anos_experiencia: args.experienceYears != null ? Number(args.experienceYears) : 0,
              experiencia: String(args.experience || "").trim(),
              zona: args.zone || "Medellín",
              latitud: coords[0],
              longitud: coords[1],
              servicios: svcKeys,
              precios: preciosObj,
              service_details: normalizedServices,
              foto_perfil_url: regPhotoUrl || "",
              banners: uploadedBannersReg,
              activo: true,
              verified: false
            }
          });
          var savedCgRow = requireOk(cgUp, "No se pudo crear el perfil de cuidador en Supabase.")[0];
          if (savedCgRow && savedCgRow.id) {
            for (var si = 0; si < normalizedServices.length; si++) {
              var sItem = normalizedServices[si];
              await sbRest("caregiver_services", {
                method: "POST",
                token: tok,
                body: {
                  caregiver_id: savedCgRow.id,
                  tipo: sItem.key,
                  zona: sItem.zone || args.zone || "Medellín",
                  zona_detalle: sItem.neighborhood || "",
                  precio_cop: sItem.priceCop,
                  unidad: sItem.priceUnit || "dia",
                  experiencia: String(args.experience || "").trim()
                }
              });
            }
            if (args.docFront && args.docBack) {
              var tsDoc = Date.now();
              var docFrontUrl = await uploadPhoto("documentos", savedCgRow.id + "/front_" + tsDoc + "." + extForMime(args.docFront.mimeType), args.docFront, tok);
              var docBackUrl = await uploadPhoto("documentos", savedCgRow.id + "/back_" + tsDoc + "." + extForMime(args.docBack.mimeType), args.docBack, tok);
              await sbRest("caregiver_verifications?on_conflict=caregiver_id", {
                method: "POST",
                token: tok,
                prefer: "resolution=merge-duplicates",
                body: {
                  caregiver_id: savedCgRow.id,
                  profile_id: uid,
                  documento_tipo: args.docType || "cedula_ciudadania",
                  frente_url: docFrontUrl,
                  reverso_url: docBackUrl,
                  metodo: "manual",
                  estado: "en_revision"
                }
              });
            }
          }
        }
        return { token: tok };
      }

      case "registerStore": {
        if (!args.contractAccepted) {
          return { error: "Debes leer y aceptar el contrato de tienda de Cuido." };
        }
        if (!args.dataAuthAccepted) {
          return { error: "Para crear tu cuenta debes autorizar el tratamiento de tus datos personales." };
        }
        var stEmail = String(args.email || "").trim().toLowerCase();
        var stPass = String(args.password || "");
        var stNowIso = new Date().toISOString();
        var stDataAuthVer = args.dataAuthVersion || DATA_AUTH_VERSION;
        var stDataAuthPlat = args.dataAuthPlatform || "web";
        var stSignup = await realFetch(SUPABASE_URL + "/auth/v1/signup", {
          method: "POST",
          headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
          body: JSON.stringify({
            email: stEmail,
            password: stPass,
            data: {
              nombre: args.ownerName || args.name,
              rol: "tienda",
              data_auth_accepted_at: stNowIso,
              data_auth_version: stDataAuthVer,
              data_auth_role: "tienda",
              data_auth_platform: stDataAuthPlat
            }
          })
        });
        var stAuth = await stSignup.json();
        var stErr = String(stAuth.msg || stAuth.message || "").toLowerCase();
        var stIdList = stAuth.identities || (stAuth.user && stAuth.user.identities);
        if (!stSignup.ok || (Array.isArray(stIdList) && stIdList.length === 0) || stErr.indexOf("already registered") !== -1) {
          return { error: "Este correo ya está registrado. Inicia sesión con tu contraseña." };
        }
        var stTok = stAuth.access_token || (stAuth.session && stAuth.session.access_token) || "";
        var stRefresh = stAuth.refresh_token || (stAuth.session && stAuth.session.refresh_token) || "";
        var stExpIn = stAuth.expires_in || (stAuth.session && stAuth.session.expires_in) || 3600;
        var stUser = stAuth.user || (stAuth.session && stAuth.session.user) || null;
        if (!stTok) {
          try {
            var stAutoRes = await realFetch(SUPABASE_URL + "/auth/v1/token?grant_type=password", {
              method: "POST",
              headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
              body: JSON.stringify({ email: stEmail, password: stPass })
            });
            if (stAutoRes.ok) {
              var stAlData = await stAutoRes.json();
              if (stAlData && stAlData.access_token) {
                stTok = stAlData.access_token;
                stRefresh = stAlData.refresh_token || stRefresh;
                stExpIn = stAlData.expires_in || stExpIn;
                stUser = stAlData.user || stUser;
              }
            }
          } catch (e) {}
        }
        if (!stTok) {
          throw new Error("Tienda preregistrada. Confirma tu correo en la bandeja de entrada e inicia sesión.");
        }
        var stUid = (stUser && stUser.id) || stAuth.id;
        saveSession(
          {
            access_token: stTok,
            refresh_token: stRefresh,
            expires_at: Math.floor(Date.now() / 1000) + stExpIn,
            user: stUser
          },
          true
        );
        var storePhotoUrl = args.photo
          ? await uploadPhoto("fotos", "stores/" + stUid + "/cover_" + Date.now() + "." + extForMime(args.photo.mimeType), args.photo, stTok)
          : "";
        var stNow = stNowIso;
        requireOk(
          await upsertProfileWithDataAuthFallback(stTok, {
            id: stUid,
            nombre: String(args.ownerName || args.name || "").trim(),
            correo: stEmail,
            celular: String(args.phone || "").trim(),
            whatsapp: "",
            rol: "tienda",
            roles: ["tienda"],
            foto_url: storePhotoUrl || "",
            zona: args.zone || "Medellín",
            contract_accepted_at: stNow,
            contract_version: "2026-12-16",
            data_auth_accepted_at: stNow,
            data_auth_version: stDataAuthVer,
            data_auth_role: "tienda",
            data_auth_platform: stDataAuthPlat
          }),
          "No se pudo guardar el perfil de tienda."
        );
        var stCoords = coordsForZone(args.zone || "Medellín");
        var stInsert = requireOk(
          await sbRest("stores", {
            method: "POST",
            token: stTok,
            prefer: "return=representation",
            body: {
              profile_id: stUid,
              nombre: String(args.name || "").trim(),
              categoria: args.category || "alimentos",
              zona: args.zone || "Medellín",
              zona_detalle: String(args.neighborhood || "").trim(),
              direccion: String(args.address || "").trim(),
              latitud: stCoords[0],
              longitud: stCoords[1],
              descripcion: String(args.description || "").trim(),
              no_vende_texto: String(args.notProducts || "").trim(),
              horario: String(args.hours || "").trim(),
              hace_domicilios: Boolean(args.delivery),
              solo_recogida: !args.delivery,
              telefono: String(args.phone || "").trim(),
              correo: stEmail,
              owner_name: String(args.ownerName || "").trim(),
              plan: args.plan || "basico",
              status: "pendiente",
              activo: false,
              foto_url: storePhotoUrl || "",
              contract_accepted_at: stNow
            }
          }),
          "No se pudo guardar la tienda."
        );
        var createdStore = stInsert[0];
        var catalog = Array.isArray(args.catalog) ? args.catalog : [];
        for (var i = 0; i < catalog.length; i++) {
          var prod = catalog[i];
          var pUrl = prod.photo
            ? await uploadPhoto("fotos", "stores/" + stUid + "/prod_" + Date.now() + "_" + i + "." + extForMime(prod.photo.mimeType), prod.photo, stTok)
            : prod.existingPhotoUrl || "";
          await sbRest("store_products", {
            method: "POST",
            token: stTok,
            body: {
              store_id: createdStore.id,
              nombre: String(prod.name || "").trim(),
              presentacion: String(prod.detail || "").trim(),
              descripcion: String(prod.description || "").trim(),
              precio_cop: Number(prod.priceCop) || 0,
              foto_url: pUrl,
              activo: true,
              orden: i
            }
          });
        }
        return { token: stTok, store: mapStore(createdStore) };
      }

      case "switchRole": {
        var swAuth = await getAuthUser(token);
        if (!swAuth) throw new Error("Inicia sesión para cambiar de panel.");
        var swEmail = String(swAuth.user.email || "").toLowerCase();
        var nextRole = swEmail === ADMIN_EMAIL ? "admin" : (args.role === "admin" ? "cliente" : args.role || "cliente");
        await sbRest("profiles?id=eq." + encodeURIComponent(swAuth.user.id), {
          method: "PATCH",
          token: swAuth.token,
          body: { rol: nextRole }
        });
        return { ok: true, role: nextRole };
      }

      case "requestPasswordReset": {
        var recEmail = String(args.email || "").trim().toLowerCase();
        var rRes = await realFetch(SUPABASE_URL + "/auth/v1/recover", {
          method: "POST",
          headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
          body: JSON.stringify({ email: recEmail })
        });
        if (!rRes.ok) {
          throw new Error("No se pudo enviar el código de recuperación.");
        }
        return { ok: true, message: "Te enviamos un código de 6 dígitos a tu correo para cambiar tu contraseña." };
      }

      case "confirmPasswordReset": {
        var vRes = await realFetch(SUPABASE_URL + "/auth/v1/verify", {
          method: "POST",
          headers: { apikey: SUPABASE_ANON_KEY, "content-type": "application/json" },
          body: JSON.stringify({
            type: "recovery",
            email: String(args.email || "").trim().toLowerCase(),
            token: String(args.code || "").trim()
          })
        });
        var vData = await vRes.json();
        if (!vRes.ok || !vData.access_token) {
          return { ok: false, error: "El código es inválido o ya venció. Solicita uno nuevo." };
        }
        var uRes = await realFetch(SUPABASE_URL + "/auth/v1/user", {
          method: "PUT",
          headers: {
            apikey: SUPABASE_ANON_KEY,
            Authorization: "Bearer " + vData.access_token,
            "content-type": "application/json"
          },
          body: JSON.stringify({ password: String(args.newPassword || "") })
        });
        if (!uRes.ok) return { ok: false, error: "No pudimos actualizar tu contraseña." };
        return { ok: true };
      }

      case "adminResetPassword": {
        throw new Error(
          "Por seguridad sin service_role en el frontend, el usuario debe usar «¿Olvidaste tu contraseña?» con código a su correo (o restablecer desde Supabase Auth Users)."
        );
      }

      case "listCaregivers": {
        var cgRes = await sbRest("caregivers?select=*,caregiver_services(*)&activo=eq.true&order=creado_en.desc", { token: SUPABASE_ANON_KEY });
        if (!cgRes.ok || !Array.isArray(cgRes.data)) {
          return { caregivers: [], totalCaregivers: 0, totalRequests: 0, totalReviews: 0 };
        }
        var list = cgRes.data.map(mapCaregiver).filter(function (c) {
          if (args.zone && c.zone !== args.zone) return false;
          if (args.service && c.services.indexOf(args.service) === -1) return false;
          if (args.query) {
            var q = String(args.query).toLowerCase();
            var hay = (c.name + " " + c.specialty + " " + c.zone + " " + c.neighborhood + " " + c.bio).toLowerCase();
            if (hay.indexOf(q) === -1) return false;
          }
          return true;
        });
        var revRes = await sbRest("reviews?select=id", { token: SUPABASE_ANON_KEY });
        return {
          caregivers: list,
          totalCaregivers: cgRes.data.length,
          totalRequests: 0,
          totalReviews: revRes.ok && Array.isArray(revRes.data) ? revRes.data.length : 0
        };
      }

      case "getCaregiver": {
        var gcRes = await sbRest(
          "caregivers?id=eq." + encodeURIComponent(args.id) + "&select=*,caregiver_services(*)",
          { token: token || SUPABASE_ANON_KEY }
        );
        if (!gcRes.ok || !Array.isArray(gcRes.data) || !gcRes.data[0]) {
          return { caregiver: null, chatUnlocked: false, myRequestStatus: "", reviews: [] };
        }
        var cgObj = mapCaregiver(gcRes.data[0]);
        var revRes2 = await sbRest("reviews?cuidador_id=eq." + encodeURIComponent(cgObj.id) + "&order=creado_en.desc", { token: SUPABASE_ANON_KEY });
        var revs = revRes2.ok && Array.isArray(revRes2.data)
          ? revRes2.data.map(function (r) {
              return {
                id: r.id,
                authorName: r.autor_nombre || "Cliente Cuido",
                petName: r.mascota_nombre || "Mascota",
                rating: Number(r.estrellas) || 5,
                comment: r.comentario || "",
                createdAt: r.creado_en
              };
            })
          : [];
        var unlocked = false;
        var myStatus = "";
        var curAuth = token ? await getAuthUser(token) : null;
        if (curAuth) {
          var myReq = await sbRest(
            "service_requests?cliente_id=eq." + encodeURIComponent(curAuth.user.id) + "&cuidador_id=eq." + encodeURIComponent(cgObj.id) + "&order=creado_en.desc&limit=1",
            { token: curAuth.token }
          );
          if (myReq.ok && Array.isArray(myReq.data) && myReq.data[0]) {
            myStatus = myReq.data[0].estado;
            unlocked = myStatus !== "rechazada" && myStatus !== "cancelada";
          }
        }
        return { caregiver: cgObj, chatUnlocked: unlocked, myRequestStatus: myStatus, reviews: revs };
      }

      case "createCaregiver":
      case "updateCaregiver": {
        var cgAuth = await getAuthUser(token);
        if (!cgAuth) throw new Error("Inicia sesión para guardar tu perfil.");
        var uid2 = cgAuth.user.id;
        var ts = Date.now();
        var photoUrl = args.removePhoto
          ? ""
          : args.photo
            ? await uploadPhoto("fotos", "profiles/" + uid2 + "/avatar_" + ts + "." + extForMime(args.photo.mimeType), args.photo, cgAuth.token)
            : undefined;
        var nequiQr = args.removeNequiQr
          ? ""
          : args.nequiQr
            ? await uploadPhoto("qr", "caregivers/" + uid2 + "/nequi_" + ts + "." + extForMime(args.nequiQr.mimeType), args.nequiQr, cgAuth.token)
            : undefined;
        var nuQr = args.removeNuQr
          ? ""
          : args.nuQr
            ? await uploadPhoto("qr", "caregivers/" + uid2 + "/nu_" + ts + "." + extForMime(args.nuQr.mimeType), args.nuQr, cgAuth.token)
            : undefined;
        var banQr = args.removeBancolombiaQr
          ? ""
          : args.bancolombiaQr
            ? await uploadPhoto("qr", "caregivers/" + uid2 + "/ban_" + ts + "." + extForMime(args.bancolombiaQr.mimeType), args.bancolombiaQr, cgAuth.token)
            : undefined;

        var uploadedBanners = [];
        var bannerFiles = Array.isArray(args.bannerFiles) ? args.bannerFiles : [];
        for (var bi = 0; bi < bannerFiles.length; bi++) {
          var bUrl = await uploadPhoto(
            "fotos",
            "caregivers/" + uid2 + "/banner_" + ts + "_" + bi + "." + extForMime(bannerFiles[bi].mimeType),
            bannerFiles[bi],
            cgAuth.token
          );
          if (bUrl) uploadedBanners.push(bUrl);
        }
        var keepBanners = Array.isArray(args.keepBannerUrls) ? args.keepBannerUrls : [];
        var allBanners = keepBanners.concat(uploadedBanners).slice(0, 3);
        var coords2 = coordsForZone(args.zone || "Medellín");

        var cgPayload = {
          profile_id: uid2,
          nombre: String(args.name || "").trim(),
          especialidad: String(args.specialty || "").trim(),
          categoria: (args.services && args.services[0]) || "guarderia",
          anos_experiencia: Number(args.experienceYears) || 0,
          experiencia: String(args.bio || "").trim(),
          zona: args.zone || "Medellín",
          zona_detalle: String(args.neighborhood || "").trim(),
          latitud: coords2[0],
          longitud: coords2[1],
          servicios: Array.isArray(args.services) ? args.services : [],
          tipos_mascota: args.pets === "perros" ? ["Perros"] : args.pets === "gatos" ? ["Gatos"] : ["Perros", "Gatos"],
          precios: args.servicePrices || {},
          service_details: Array.isArray(args.serviceDetails) ? args.serviceDetails : [],
          banners: allBanners,
          nequi_number: String(args.nequiNumber || "").trim(),
          nu_account: String(args.nuAccount || "").trim(),
          bancolombia_account: String(args.bancolombiaAccount || "").trim()
        };
        if (photoUrl !== undefined) cgPayload.foto_perfil_url = photoUrl;
        if (nequiQr !== undefined) cgPayload.qr_nequi_url = nequiQr || null;
        if (nuQr !== undefined) cgPayload.qr_nu_url = nuQr || null;
        if (banQr !== undefined) cgPayload.qr_bancolombia_url = banQr || null;

        var savedCg;
        if (args.id && action === "updateCaregiver") {
          savedCg = requireOk(
            await sbRest("caregivers?id=eq." + encodeURIComponent(args.id), {
              method: "PATCH",
              token: cgAuth.token,
              prefer: "return=representation",
              body: cgPayload
            }),
            "No se pudo actualizar el perfil."
          )[0];
        } else {
          savedCg = requireOk(
            await sbRest("caregivers?on_conflict=profile_id", {
              method: "POST",
              token: cgAuth.token,
              prefer: "resolution=merge-duplicates,return=representation",
              body: cgPayload
            }),
            "No se pudo guardar el perfil de cuidador."
          )[0];
        }

        // Sync profile name & photo
        var profPatch = { nombre: cgPayload.nombre, zona: cgPayload.zona };
        if (photoUrl !== undefined) profPatch.foto_url = photoUrl;
        await sbRest("profiles?id=eq." + encodeURIComponent(uid2), {
          method: "PATCH",
          token: cgAuth.token,
          body: profPatch
        });

        // Sync caregiver_services
        if (savedCg && savedCg.id && Array.isArray(args.serviceDetails)) {
          await sbRest("caregiver_services?caregiver_id=eq." + encodeURIComponent(savedCg.id), {
            method: "DELETE",
            token: cgAuth.token
          });
          for (var si = 0; si < args.serviceDetails.length; si++) {
            var sd = args.serviceDetails[si];
            await sbRest("caregiver_services", {
              method: "POST",
              token: cgAuth.token,
              body: {
                caregiver_id: savedCg.id,
                tipo: sd.key,
                zona: sd.zone || cgPayload.zona,
                zona_detalle: sd.neighborhood || "",
                precio_cop: Number(sd.priceCop) || 0,
                unidad: sd.priceUnit || "dia",
                experiencia: cgPayload.experiencia
              }
            });
          }
        }
        return { id: savedCg.id };
      }

      case "setAvailable": {
        var avAuth = await getAuthUser(token);
        if (!avAuth) throw new Error("Inicia sesión primero.");
        requireOk(
          await sbRest("caregivers?id=eq." + encodeURIComponent(args.id), {
            method: "PATCH",
            token: avAuth.token,
            body: { activo: Boolean(args.available) }
          })
        );
        return { ok: true };
      }

      case "deleteCaregiver": {
        var delAuth = await getAuthUser(token);
        if (!delAuth) throw new Error("Inicia sesión primero.");
        requireOk(
          await sbRest("caregivers?id=eq." + encodeURIComponent(args.id), {
            method: "DELETE",
            token: delAuth.token
          })
        );
        return { ok: true };
      }

      case "updateClientProfile": {
        var clAuth = await getAuthUser(token);
        if (!clAuth) throw new Error("Inicia sesión primero.");
        var cid = clAuth.user.id;
        var tsCl = Date.now();
        var pUrl2 = args.removePhoto
          ? ""
          : args.photo
            ? await uploadPhoto("fotos", "profiles/" + cid + "/avatar_" + tsCl + "." + extForMime(args.photo.mimeType), args.photo, clAuth.token)
            : undefined;
        var petUrl2 = args.removePetPhoto
          ? ""
          : args.petPhoto
            ? await uploadPhoto("fotos", "pets/" + cid + "/pet_" + tsCl + "." + extForMime(args.petPhoto.mimeType), args.petPhoto, clAuth.token)
            : undefined;
        var pPatch = { nombre: String(args.name || "").trim() };
        if (pUrl2 !== undefined) pPatch.foto_url = pUrl2;
        requireOk(await sbRest("profiles?id=eq." + encodeURIComponent(cid), { method: "PATCH", token: clAuth.token, body: pPatch }));

        var petNotes = String(args.petCareNotes || "").trim();
        var existingPets = await sbRest("pets?profile_id=eq." + encodeURIComponent(cid) + "&limit=1", { token: clAuth.token });
        var existingPetId = existingPets.ok && Array.isArray(existingPets.data) && existingPets.data[0] ? existingPets.data[0].id : null;
        var petPayload = {
          nombre: String(args.petName || "").trim(),
          tipo: args.petType || "perro",
          raza: String(args.petBreed || "").trim(),
          edad: String(args.petAge || "").trim(),
          cuidados_especiales: petNotes
        };
        if (petUrl2 !== undefined) petPayload.foto_url = petUrl2;

        requireOk(await writePetSafe(cid, clAuth.token, petPayload, existingPetId), "No se pudo guardar la información de tu mascota.");

        try {
          await realFetch(SUPABASE_URL + "/auth/v1/user", {
            method: "PUT",
            headers: {
              apikey: SUPABASE_ANON_KEY,
              Authorization: "Bearer " + clAuth.token,
              "content-type": "application/json"
            },
            body: JSON.stringify({
              data: {
                nombre: String(args.name || "").trim(),
                pet_name: petPayload.nombre,
                pet_type: String(args.petType || "perro").toLowerCase(),
                pet_breed: petPayload.raza,
                pet_age: petPayload.edad,
                pet_care_notes: petNotes,
                pet_photo_url: petUrl2 !== undefined ? petUrl2 : ((existingPets.data && existingPets.data[0] && existingPets.data[0].foto_url) || "")
              }
            })
          });
        } catch (e) {}

        var freshAcc = await buildAccount(clAuth.user, clAuth.token);
        freshAcc.petCareNotes = petNotes;
        if (petUrl2 !== undefined) freshAcc.petPhotoUrl = petUrl2 || null;
        saveCachedAccount(freshAcc);
        return { ok: true, account: freshAcc };
      }

      case "myPanel": {
        var mpAuth = await getAuthUser(token);
        if (!mpAuth) return { account: null, caregiver: null, requests: [], payments: [] };
        var mpAcc = await buildAccount(mpAuth.user, mpAuth.token);
        saveCachedAccount(mpAcc);
        var mpCg = null;
        if (mpAcc.caregiverId) {
          var mcg = await sbRest("caregivers?id=eq." + encodeURIComponent(mpAcc.caregiverId) + "&select=*,profiles(nombre,celular,foto_url),caregiver_services(*)", { token: mpAuth.token });
          if (mcg.ok && Array.isArray(mcg.data) && mcg.data[0]) mpCg = mapCaregiver(mcg.data[0]);
        }
        var filterQ = mpAcc.caregiverId
          ? "or=(cliente_id.eq." + encodeURIComponent(mpAcc.id) + ",cuidador_id.eq." + encodeURIComponent(mpAcc.caregiverId) + ")"
          : "cliente_id=eq." + encodeURIComponent(mpAcc.id);
        var reqRes = await sbRest("service_requests?" + filterQ + "&order=creado_en.desc", { token: mpAuth.token });
        var payRes = await sbRest("payments?" + filterQ + "&order=creado_en.desc", { token: mpAuth.token });
        var cgsRes = await sbRest("caregivers?select=id,profile_id,nombre,zona,zona_detalle,foto_perfil_url,profiles(nombre,foto_url)", { token: mpAuth.token });
        var profsRes = await sbRest("profiles?select=id,nombre", { token: mpAuth.token });
        var cgMap = {};
        (cgsRes.ok && Array.isArray(cgsRes.data) ? cgsRes.data : []).forEach(function (c) { cgMap[c.id] = c; });
        var profMap = {};
        (profsRes.ok && Array.isArray(profsRes.data) ? profsRes.data : []).forEach(function (p) { profMap[p.id] = p; });
        var reqMap = {};
        (reqRes.ok && Array.isArray(reqRes.data) ? reqRes.data : []).forEach(function (r) { reqMap[r.id] = r; });
        var payByReq = {};
        var mappedPayments = [];
        var payRows = payRes.ok && Array.isArray(payRes.data) ? payRes.data : [];
        for (var pi = 0; pi < payRows.length; pi++) {
          var mappedP = await mapPayment(payRows[pi], mpAuth.token, reqMap, cgMap, profMap, mpAuth.user);
          mappedPayments.push(mappedP);
          if (!payByReq[mappedP.requestId]) payByReq[mappedP.requestId] = mappedP;
        }
        var requests = (reqRes.ok && Array.isArray(reqRes.data) ? reqRes.data : []).map(function (r) {
          return mapRequest(r, cgMap, profMap, payByReq, mpAuth.user);
        });
        return { account: mpAcc, caregiver: mpCg, requests: requests, payments: mappedPayments };
      }

      case "createRequest": {
        var rqAuth = await getAuthUser(token);
        if (!rqAuth) throw new Error("Debes iniciar sesión para enviar una solicitud.");
        if (!args.startDate) throw new Error("Elige una fecha válida para tu cita.");
        if (args.endDate && args.endDate < args.startDate) throw new Error("La fecha de fin no puede ser anterior a la de inicio.");
        var cgRowR = requireOk(
          await sbRest("caregivers?id=eq." + encodeURIComponent(args.caregiverId) + "&select=id,precios,service_details", { token: rqAuth.token }),
          "No encontramos ese cuidador en la base de datos."
        )[0];
        var price = 0;
        if (cgRowR && Array.isArray(cgRowR.service_details)) {
          var foundSrv = cgRowR.service_details.find(function (s) { return s.key === args.service; });
          if (foundSrv) price = Number(foundSrv.priceCop) || 0;
        }
        if (!price && cgRowR && cgRowR.precios) price = Number(cgRowR.precios[args.service]) || 0;
        var insertedReq = requireOk(
          await sbRest("service_requests", {
            method: "POST",
            token: rqAuth.token,
            prefer: "return=representation",
            body: {
              cliente_id: rqAuth.user.id,
              cliente_nombre: String(args.clientName || "").trim(),
              cuidador_id: args.caregiverId,
              servicio: args.service || "paseo",
              mascota: { nombre: args.petName || "Mascota", tipo: args.petType || "perro" },
              fecha: args.startDate,
              fecha_fin: args.endDate || args.startDate,
              hora: String(args.startTime || "09:00:00").trim(),
              mensaje: String(args.message || "").trim(),
              precio_cop: price,
              estado: "pendiente",
              flujo_estado: "solicitado"
            }
          }),
          "No se pudo enviar la solicitud."
        )[0];
        // Unlock Chat Cuido immediately by creating/ensuring conversation row
        await sbRest("conversations?on_conflict=cliente_id,cuidador_id", {
          method: "POST",
          token: rqAuth.token,
          prefer: "resolution=merge-duplicates",
          body: { cliente_id: rqAuth.user.id, cuidador_id: args.caregiverId, solicitud_id: insertedReq.id }
        });
        return { id: insertedReq.id, status: insertedReq.estado };
      }

      case "updateRequestStatus": {
        var ursAuth = await getAuthUser(token);
        if (!ursAuth) throw new Error("Inicia sesión primero.");
        var patch = { estado: args.status };
        if (args.status === "aceptada") patch.flujo_estado = "servicio_en_curso";
        if (args.status === "completada") patch.caregiver_finished_at = new Date().toISOString();
        requireOk(
          await sbRest("service_requests?id=eq." + encodeURIComponent(args.id), {
            method: "PATCH",
            token: ursAuth.token,
            body: patch
          })
        );
        return { ok: true };
      }

      case "markServiceFinished": {
        var msAuth = await getAuthUser(token);
        if (!msAuth) throw new Error("Inicia sesión primero.");
        requireOk(
          await sbRest("service_requests?id=eq." + encodeURIComponent(args.requestId), {
            method: "PATCH",
            token: msAuth.token,
            body: { caregiver_finished_at: new Date().toISOString(), estado: "completada" }
          })
        );
        return { ok: true };
      }

      case "confirmServiceDone": {
        var csAuth = await getAuthUser(token);
        if (!csAuth) throw new Error("Inicia sesión primero.");
        var rCheck = requireOk(await sbRest("service_requests?id=eq." + encodeURIComponent(args.requestId) + "&select=*", { token: csAuth.token }))[0];
        var nextFlow = rCheck && rCheck.caregiver_finished_at ? "servicio_hecho_confirmado" : rCheck.flujo_estado;
        requireOk(
          await sbRest("service_requests?id=eq." + encodeURIComponent(args.requestId), {
            method: "PATCH",
            token: csAuth.token,
            body: { client_confirmed_at: new Date().toISOString(), flujo_estado: nextFlow }
          })
        );
        return { ok: true };
      }

      case "getPaymentMethods": {
        var gpmAuth = token ? await getAuthUser(token) : null;
        var isAdminFlag = Boolean(gpmAuth && gpmAuth.user.email.toLowerCase() === ADMIN_EMAIL);
        var psRes = await sbRest("payment_settings?id=eq.1&select=*", { token: token || SUPABASE_ANON_KEY });
        var row = psRes.ok && Array.isArray(psRes.data) && psRes.data[0] ? psRes.data[0] : null;
        return {
          isAdmin: isAdminFlag,
          methods: row
            ? {
                configured: Boolean(row.nequi_llave || row.nu_llave || row.bancolombia_llave || row.nequi_qr_url || row.nu_qr_url || row.bancolombia_qr_url),
                holderName: row.titular || "Cuido",
                nequiNumber: row.nequi_llave || "3127792985",
                nequiQrUrl: row.nequi_qr_url || "./assets/qr-nequi-cuido.jpg",
                nuAccount: row.nu_llave || "43074249",
                nuQrUrl: row.nu_qr_url || "./assets/qr-nu-cuido.webp",
                bancolombiaAccount: row.bancolombia_llave || "",
                bancolombiaQrUrl: row.bancolombia_qr_url || null,
                commissionPercent: isAdminFlag ? (row.commission_percent != null ? Number(row.commission_percent) : 12) : 0,
                instructions: row.instrucciones || ""
              }
            : {
                configured: true,
                holderName: "Cuido",
                nequiNumber: "3127792985",
                nequiQrUrl: "./assets/qr-nequi-cuido.jpg",
                nuAccount: "43074249",
                nuQrUrl: "./assets/qr-nu-cuido.webp",
                bancolombiaAccount: "",
                bancolombiaQrUrl: null,
                commissionPercent: isAdminFlag ? 12 : 0,
                instructions: ""
              }
        };
      }

      case "savePaymentSettings": {
        var spsAuth = await getAuthUser(token);
        if (!spsAuth || spsAuth.user.email.toLowerCase() !== ADMIN_EMAIL) {
          throw new Error("Solo el administrador puede editar las cuentas de pago de Cuido.");
        }
        var tsPs = Date.now();
        var prevPs = await sbRest("payment_settings?id=eq.1&select=*", { token: spsAuth.token });
        var curPs = prevPs.ok && Array.isArray(prevPs.data) && prevPs.data[0] ? prevPs.data[0] : {};
        var nqUrl = args.removeNequiQr ? null : args.nequiQr ? await uploadPhoto("qr", "admin/nequi_" + tsPs + "." + extForMime(args.nequiQr.mimeType), args.nequiQr, spsAuth.token) : curPs.nequi_qr_url || null;
        var nuUrl = args.removeNuQr ? null : args.nuQr ? await uploadPhoto("qr", "admin/nu_" + tsPs + "." + extForMime(args.nuQr.mimeType), args.nuQr, spsAuth.token) : curPs.nu_qr_url || null;
        var bqUrl = args.removeBancolombiaQr ? null : args.bancolombiaQr ? await uploadPhoto("qr", "admin/ban_" + tsPs + "." + extForMime(args.bancolombiaQr.mimeType), args.bancolombiaQr, spsAuth.token) : curPs.bancolombia_qr_url || null;
        var savedPs = requireOk(
          await sbRest("payment_settings?on_conflict=id", {
            method: "POST",
            token: spsAuth.token,
            prefer: "resolution=merge-duplicates,return=representation",
            body: {
              id: 1,
              titular: String(args.holderName || "").trim(),
              nequi_llave: String(args.nequiNumber || "").trim(),
              nu_llave: String(args.nuAccount || "").trim(),
              bancolombia_llave: String(args.bancolombiaAccount || "").trim(),
              commission_percent: Math.min(50, Math.max(0, Math.round(Number(args.commissionPercent != null ? args.commissionPercent : 12)))),
              instrucciones: String(args.instructions || "").trim(),
              nequi_qr_url: nqUrl,
              nu_qr_url: nuUrl,
              bancolombia_qr_url: bqUrl,
              actualizado_en: new Date().toISOString()
            }
          }),
          "No se pudieron guardar las cuentas de pago."
        )[0];
        return {
          methods: {
            configured: true,
            holderName: savedPs.titular || "",
            nequiNumber: savedPs.nequi_llave || "",
            nequiQrUrl: savedPs.nequi_qr_url || null,
            nuAccount: savedPs.nu_llave || "",
            nuQrUrl: savedPs.nu_qr_url || null,
            bancolombiaAccount: savedPs.bancolombia_llave || "",
            bancolombiaQrUrl: savedPs.bancolombia_qr_url || null,
            commissionPercent: Number(savedPs.commission_percent) || 12,
            instructions: savedPs.instrucciones || ""
          }
        };
      }

      case "createPayment": {
        var cpAuth = await getAuthUser(token);
        if (!cpAuth) throw new Error("Inicia sesión para subir tu comprobante.");
        var reqRowP = requireOk(await sbRest("service_requests?id=eq." + encodeURIComponent(args.requestId) + "&select=*", { token: cpAuth.token }))[0];
        var psRowP = await sbRest("payment_settings?id=eq.1&select=commission_percent", { token: cpAuth.token });
        var pctP = psRowP.ok && Array.isArray(psRowP.data) && psRowP.data[0] ? Number(psRowP.data[0].commission_percent) : 12;
        var calc = computeAmounts(args.amountCop || reqRowP.precio_cop, pctP);
        var proofPath = args.receipt
          ? await uploadPhoto("comprobantes", cpAuth.user.id + "/" + args.requestId + "_" + Date.now() + "." + extForMime(args.receipt.mimeType), args.receipt, cpAuth.token)
          : "";
        var pIns = requireOk(
          await sbRest("payments", {
            method: "POST",
            token: cpAuth.token,
            prefer: "return=representation",
            body: {
              solicitud_id: reqRowP.id,
              cliente_id: cpAuth.user.id,
              cuidador_id: reqRowP.cuidador_id,
              metodo: args.method || "nequi",
              monto_cop: calc.total,
              total_cop: calc.total,
              tarifa_cliente_cop: 0,
              commission_percent: calc.commissionPercent,
              comision_cuidador_cop: calc.commissionCop,
              commission_cop: calc.commissionCop,
              caregiver_payout_cop: calc.caregiverPayoutCop,
              comprobante_url: proofPath,
              estado: "pendiente_verificacion"
            }
          }),
          "No se pudo registrar el pago."
        )[0];
        await sbRest("service_requests?id=eq." + encodeURIComponent(reqRowP.id), {
          method: "PATCH",
          token: cpAuth.token,
          body: { flujo_estado: "pagado_por_verificar", precio_cop: calc.total }
        });
        return { payment: await mapPayment(pIns, cpAuth.token, { [reqRowP.id]: reqRowP }, {}, {}, cpAuth.user) };
      }

      case "listPayments": {
        var lpAuth = await getAuthUser(token);
        if (!lpAuth) return { payments: [] };
        var pRows = await sbRest("payments?select=*&order=creado_en.desc", { token: lpAuth.token });
        if (!pRows.ok || !Array.isArray(pRows.data)) return { payments: [] };
        var rAll = await sbRest("service_requests?select=*", { token: lpAuth.token });
        var cAll = await sbRest("caregivers?select=id,profile_id,nombre,zona,zona_detalle,foto_perfil_url,profiles(nombre,foto_url)", { token: lpAuth.token });
        var uAll = await sbRest("profiles?select=id,nombre", { token: lpAuth.token });
        var rMap = {}, cMap = {}, uMap = {};
        (rAll.ok && Array.isArray(rAll.data) ? rAll.data : []).forEach(function (x) { rMap[x.id] = x; });
        (cAll.ok && Array.isArray(cAll.data) ? cAll.data : []).forEach(function (x) { cMap[x.id] = x; });
        (uAll.ok && Array.isArray(uAll.data) ? uAll.data : []).forEach(function (x) { uMap[x.id] = x; });
        var outP = [];
        for (var k = 0; k < pRows.data.length; k++) {
          outP.push(await mapPayment(pRows.data[k], lpAuth.token, rMap, cMap, uMap, lpAuth.user));
        }
        return { payments: outP };
      }

      case "reviewPayment": {
        var rvpAuth = await getAuthUser(token);
        if (!rvpAuth || rvpAuth.user.email.toLowerCase() !== ADMIN_EMAIL) {
          throw new Error("Solo el administrador puede verificar o liberar pagos.");
        }
        var payRow = requireOk(await sbRest("payments?id=eq." + encodeURIComponent(args.id) + "&select=*", { token: rvpAuth.token }))[0];
        var reqLink = requireOk(await sbRest("service_requests?id=eq." + encodeURIComponent(payRow.solicitud_id) + "&select=*", { token: rvpAuth.token }))[0];
        var newStatus = payRow.estado;
        var reqFlow = reqLink.flujo_estado;
        var payPatch = {};
        if (args.action === "verify") {
          newStatus = "protegido";
          reqFlow = reqLink.estado === "aceptada" ? "servicio_en_curso" : "pago_verificado";
        } else if (args.action === "reject") {
          newStatus = "rechazado";
        } else if (args.action === "refund") {
          newStatus = "reembolsado";
        } else if (args.action === "release") {
          if (!reqLink.caregiver_finished_at || !reqLink.client_confirmed_at) {
            throw new Error("Sin doble confirmación (cuidador y cliente) no se puede liberar el dinero.");
          }
          newStatus = "liberado";
          reqFlow = "pago_liberado";
          payPatch.liberado_en = new Date().toISOString();
        }
        payPatch.estado = newStatus;
        requireOk(await sbRest("payments?id=eq." + encodeURIComponent(args.id), { method: "PATCH", token: rvpAuth.token, body: payPatch }));
        await sbRest("service_requests?id=eq." + encodeURIComponent(reqLink.id), {
          method: "PATCH",
          token: rvpAuth.token,
          body: { flujo_estado: reqFlow }
        });
        return { ok: true };
      }

      case "myVerification": {
        var mvAuth = await getAuthUser(token);
        if (!mvAuth) return { status: "", verified: false, docType: "" };
        var cgM = await sbRest("caregivers?profile_id=eq." + encodeURIComponent(mvAuth.user.id) + "&select=id,verified&limit=1", { token: mvAuth.token });
        var cgRowM = cgM.ok && Array.isArray(cgM.data) && cgM.data[0] ? cgM.data[0] : null;
        if (!cgRowM) return { status: "", verified: false, docType: "" };
        var verM = await sbRest("caregiver_verifications?caregiver_id=eq." + encodeURIComponent(cgRowM.id) + "&select=*&limit=1", { token: mvAuth.token });
        var vr = verM.ok && Array.isArray(verM.data) && verM.data[0] ? verM.data[0] : null;
        var stNorm = !vr ? "" : vr.estado === "en_revision" ? "pendiente" : vr.estado;
        if (vr && !vr.frente_url && vr.qr_token) stNorm = "";
        return {
          status: stNorm,
          verified: Boolean(cgRowM.verified),
          docType: vr ? vr.documento_tipo || "" : "",
          note: vr ? vr.nota || "" : ""
        };
      }

      case "submitVerification": {
        var svAuth = await getAuthUser(token);
        if (!svAuth) throw new Error("Inicia sesión para verificar tu identidad.");
        var svCg = requireOk(await sbRest("caregivers?profile_id=eq." + encodeURIComponent(svAuth.user.id) + "&select=id&limit=1", { token: svAuth.token }))[0];
        var tsV = Date.now();
        var frontPath = await uploadPhoto("documentos", svAuth.user.id + "/front_" + tsV + "." + extForMime(args.front.mimeType), args.front, svAuth.token);
        var backPath = await uploadPhoto("documentos", svAuth.user.id + "/back_" + tsV + "." + extForMime(args.back.mimeType), args.back, svAuth.token);
        requireOk(
          await sbRest("caregiver_verifications?on_conflict=caregiver_id", {
            method: "POST",
            token: svAuth.token,
            prefer: "resolution=merge-duplicates",
            body: {
              caregiver_id: svCg.id,
              profile_id: svAuth.user.id,
              documento_tipo: args.docType || "cedula_ciudadania",
              frente_url: frontPath,
              reverso_url: backPath,
              metodo: "manual",
              estado: "en_revision",
              qr_token: null,
              qr_expira_en: null
            }
          }),
          "No se pudo enviar tu documento."
        );
        return { ok: true };
      }

      case "createVerificationHandoff": {
        var qhAuth = await getAuthUser(token);
        if (!qhAuth) throw new Error("Inicia sesión primero.");
        var qhCg = requireOk(await sbRest("caregivers?profile_id=eq." + encodeURIComponent(qhAuth.user.id) + "&select=id&limit=1", { token: qhAuth.token }))[0];
        var randCode = "CU-" + Math.random().toString(36).slice(2, 10).toUpperCase();
        var expIso = new Date(Date.now() + 10 * 60 * 1000).toISOString();
        requireOk(
          await sbRest("caregiver_verifications?on_conflict=caregiver_id", {
            method: "POST",
            token: qhAuth.token,
            prefer: "resolution=merge-duplicates",
            body: {
              caregiver_id: qhCg.id,
              profile_id: qhAuth.user.id,
              metodo: "qr",
              qr_token: randCode,
              qr_expira_en: expIso
            }
          }),
          "No se pudo generar el código QR temporal."
        );
        return { code: randCode, expiresAt: expIso };
      }

      case "submitVerificationWithCode": {
        if (!args.code || !args.front || !args.back) throw new Error("Faltan las fotos del documento.");
        var tsQ = Date.now();
        var fPath = await uploadPhoto("documentos", "qr_handoff/" + encodeURIComponent(args.code) + "_front_" + tsQ + "." + extForMime(args.front.mimeType), args.front, SUPABASE_ANON_KEY);
        var bPath = await uploadPhoto("documentos", "qr_handoff/" + encodeURIComponent(args.code) + "_back_" + tsQ + "." + extForMime(args.back.mimeType), args.back, SUPABASE_ANON_KEY);
        var rpcRes = await sbRest("rpc/submit_verification_by_qr_code", {
          method: "POST",
          token: SUPABASE_ANON_KEY,
          body: { p_code: args.code, p_doc_type: args.docType || "cedula_ciudadania", p_front_url: fPath, p_back_url: bPath }
        });
        var payload = requireOk(rpcRes, "El código QR venció o no es válido.");
        if (!payload || !payload.ok) throw new Error((payload && payload.error) || "Código inválido o vencido.");
        return { ok: true };
      }

      case "reviewVerification": {
        var rvvAuth = await getAuthUser(token);
        if (!rvvAuth || rvvAuth.user.email.toLowerCase() !== ADMIN_EMAIL) {
          throw new Error("Solo el administrador puede aprobar o rechazar verificaciones.");
        }
        var dec = args.decision === "aprobada" ? "aprobada" : "rechazada";
        requireOk(
          await sbRest("caregiver_verifications?caregiver_id=eq." + encodeURIComponent(args.caregiverId), {
            method: "PATCH",
            token: rvvAuth.token,
            body: { estado: dec, nota: args.note || "" }
          })
        );
        requireOk(
          await sbRest("caregivers?id=eq." + encodeURIComponent(args.caregiverId), {
            method: "PATCH",
            token: rvvAuth.token,
            body: { verified: dec === "aprobada" }
          })
        );
        return { ok: true };
      }

      case "adminOverview": {
        var aoAuth = await getAuthUser(token);
        if (!aoAuth || aoAuth.user.email.toLowerCase() !== ADMIN_EMAIL) {
          throw new Error("Solo la cuenta administradora puede ver este panel.");
        }
        var aoTok = aoAuth.token;
        var aoAccs = await sbRest("profiles?select=*&order=creado_en.desc", { token: aoTok });
        var aoPets = await sbRest("pets?select=profile_id,nombre", { token: aoTok });
        var aoCgs = await sbRest("caregivers?select=*,profiles(nombre,celular,foto_url),caregiver_services(*)&order=creado_en.desc", { token: aoTok });
        var aoVerifs = await sbRest("caregiver_verifications?select=*&order=creado_en.desc", { token: aoTok });
        var aoStores = await sbRest("stores?select=*,store_products(*)&order=creado_en.desc", { token: aoTok });
        var aoReqs = await sbRest("service_requests?select=*&order=creado_en.desc", { token: aoTok });
        var aoPays = await sbRest("payments?select=*&order=creado_en.desc", { token: aoTok });
        var aoAlerts = await sbRest("anti_bypass_alerts?select=*&order=creado_en.desc", { token: aoTok });

        var petByUser = {};
        (aoPets.ok && Array.isArray(aoPets.data) ? aoPets.data : []).forEach(function (pt) { petByUser[pt.profile_id] = pt.nombre; });
        var cgById = {}, profById = {}, reqById = {};
        (aoCgs.ok && Array.isArray(aoCgs.data) ? aoCgs.data : []).forEach(function (c) { cgById[c.id] = c; });
        (aoAccs.ok && Array.isArray(aoAccs.data) ? aoAccs.data : []).forEach(function (p) { profById[p.id] = p; });
        (aoReqs.ok && Array.isArray(aoReqs.data) ? aoReqs.data : []).forEach(function (r) { reqById[r.id] = r; });

        var paymentsMapped = [];
        var pRaw = aoPays.ok && Array.isArray(aoPays.data) ? aoPays.data : [];
        for (var pi2 = 0; pi2 < pRaw.length; pi2++) {
          paymentsMapped.push(await mapPayment(pRaw[pi2], aoTok, reqById, cgById, profById));
        }
        var payByReq2 = {};
        paymentsMapped.forEach(function (pm) { if (!payByReq2[pm.requestId]) payByReq2[pm.requestId] = pm; });

        var verifsOut = [];
        var vRaw = aoVerifs.ok && Array.isArray(aoVerifs.data) ? aoVerifs.data : [];
        for (var vi = 0; vi < vRaw.length; vi++) {
          var vr2 = vRaw[vi];
          if (!vr2.frente_url && !vr2.reverso_url) continue;
          var vCg = cgById[vr2.caregiver_id] || {};
          var vProf = profById[vCg.profile_id || vr2.profile_id] || {};
          verifsOut.push({
            id: vr2.id,
            caregiverId: vr2.caregiver_id,
            caregiverName: vCg.nombre || vProf.nombre || "Cuidador",
            photoUrl: vCg.foto_perfil_url || vProf.foto_url || null,
            verified: Boolean(vCg.verified),
            docType: vr2.documento_tipo || "cedula_ciudadania",
            zone: vCg.zona || "Medellín",
            status: vr2.estado === "en_revision" ? "pendiente" : vr2.estado || "pendiente",
            note: vr2.nota || "",
            frontUrl: await resolveStorageUrl(vr2.frente_url, aoTok),
            backUrl: await resolveStorageUrl(vr2.reverso_url, aoTok),
            submittedAt: vr2.creado_en
          });
        }

        var verifByCgId = {};
        (aoVerifs.ok && Array.isArray(aoVerifs.data) ? aoVerifs.data : []).forEach(function (v) {
          if (!verifByCgId[v.caregiver_id]) verifByCgId[v.caregiver_id] = v;
        });
        var caregiversMapped = (aoCgs.ok && Array.isArray(aoCgs.data) ? aoCgs.data : []).map(function (c) {
          var mapped = mapCaregiver(c);
          var vr = verifByCgId[c.id];
          mapped.verificationStatus = mapped.verified ? "aprobada" : (vr && (vr.frente_url || vr.reverso_url) ? (vr.estado || "en_revision") : "sin_enviar");
          return mapped;
        });

        return {
          accounts: (aoAccs.ok && Array.isArray(aoAccs.data) ? aoAccs.data : []).map(function (p) {
            return {
              id: p.id,
              name: p.nombre,
              email: p.correo,
              roles: Array.isArray(p.roles) && p.roles.length ? p.roles : [p.rol || "cliente"],
              hasPassword: true,
              zone: p.zona || "",
              category: p.categoria || "",
              petName: petByUser[p.id] || "",
              contractAcceptedAt: p.contract_accepted_at || "",
              contractKind: p.rol || "cliente",
              dataAuthAcceptedAt: p.data_auth_accepted_at || p.contract_accepted_at || "",
              dataAuthVersion: p.data_auth_version || (p.data_auth_accepted_at ? DATA_AUTH_VERSION : ""),
              dataAuthRole: p.data_auth_role || p.rol || "cliente",
              dataAuthPlatform: p.data_auth_platform || "web",
              createdAt: p.creado_en
            };
          }),
          caregivers: caregiversMapped,
          verifications: verifsOut,
          stores: (aoStores.ok && Array.isArray(aoStores.data) ? aoStores.data : []).map(mapStore),
          requests: (aoReqs.ok && Array.isArray(aoReqs.data) ? aoReqs.data : []).map(function (r) {
            return mapRequest(r, cgById, profById, payByReq2);
          }),
          payments: paymentsMapped,
          antiBypassAlerts: (aoAlerts.ok && Array.isArray(aoAlerts.data) ? aoAlerts.data : []).map(function (al) {
            return {
              id: al.id,
              userId: al.user_id || "",
              userName: al.user_name || "Usuario Cuido",
              userEmail: al.user_email || "",
              userRole: al.user_role || "cliente",
              conversationId: al.conversation_id || "",
              conversationType: al.conversation_type || "cuidador",
              messageText: al.message_text || "",
              detectedReason: al.detected_reason || "",
              platform: al.platform || "web",
              createdAt: al.creado_en
            };
          })
        };
      }

      case "listStores": {
        var stList = await sbRest("stores?select=*,store_products(*)&or=(activo.eq.true,status.eq.aprobada)&order=creado_en.desc", { token: SUPABASE_ANON_KEY });
        if (!stList.ok || !Array.isArray(stList.data)) return { stores: [] };
        return { stores: stList.data.map(mapStore) };
      }

      case "listStoreApplications": {
        var saAuth = await getAuthUser(token);
        if (!saAuth || saAuth.user.email.toLowerCase() !== ADMIN_EMAIL) return { stores: [] };
        var saRes = await sbRest("stores?select=*,store_products(*)&order=creado_en.desc", { token: saAuth.token });
        return { stores: saRes.ok && Array.isArray(saRes.data) ? saRes.data.map(mapStore) : [] };
      }

      case "reviewStore": {
        var rsAuth = await getAuthUser(token);
        if (!rsAuth || rsAuth.user.email.toLowerCase() !== ADMIN_EMAIL) throw new Error("Solo administración puede aprobar tiendas.");
        requireOk(
          await sbRest("stores?id=eq." + encodeURIComponent(args.id), {
            method: "PATCH",
            token: rsAuth.token,
            body: { status: args.status, activo: args.status === "aprobada", plan: args.plan || "basico" }
          })
        );
        return { ok: true };
      }

      case "getMyStore": {
        var gmsAuth = await getAuthUser(token);
        if (!gmsAuth) return { store: null };
        var gmsRes = await sbRest("stores?profile_id=eq." + encodeURIComponent(gmsAuth.user.id) + "&select=*,store_products(*)&limit=1", { token: gmsAuth.token });
        return { store: gmsRes.ok && Array.isArray(gmsRes.data) && gmsRes.data[0] ? mapStore(gmsRes.data[0]) : null };
      }

      case "updateMyStoreCatalog": {
        var umcAuth = await getAuthUser(token);
        if (!umcAuth) throw new Error("Inicia sesión primero.");
        var mySt = requireOk(await sbRest("stores?profile_id=eq." + encodeURIComponent(umcAuth.user.id) + "&select=id&limit=1", { token: umcAuth.token }))[0];
        await sbRest("store_products?store_id=eq." + encodeURIComponent(mySt.id), { method: "DELETE", token: umcAuth.token });
        var catArr = Array.isArray(args.catalog) ? args.catalog : [];
        for (var ci = 0; ci < catArr.length; ci++) {
          var item = catArr[ci];
          var imgUrl = item.photo
            ? await uploadPhoto("fotos", "stores/" + umcAuth.user.id + "/prod_" + Date.now() + "_" + ci + "." + extForMime(item.photo.mimeType), item.photo, umcAuth.token)
            : item.existingPhotoUrl || item.photoUrl || "";
          requireOk(
            await sbRest("store_products", {
              method: "POST",
              token: umcAuth.token,
              body: {
                store_id: mySt.id,
                nombre: String(item.name || "").trim(),
                presentacion: String(item.detail || "").trim(),
                descripcion: String(item.description || "").trim(),
                precio_cop: Number(item.priceCop) || 0,
                foto_url: imgUrl,
                activo: true,
                orden: ci
              }
            })
          );
        }
        return { ok: true };
      }

      case "createReview": {
        var crAuth = await getAuthUser(token);
        if (!crAuth) throw new Error("Inicia sesión como cliente para dejar tu reseña.");
        var doneReqs = await sbRest(
          "service_requests?cliente_id=eq." + encodeURIComponent(crAuth.user.id) + "&cuidador_id=eq." + encodeURIComponent(args.caregiverId) + "&select=id,estado,flujo_estado&order=creado_en.desc",
          { token: crAuth.token }
        );
        var reqList = doneReqs.ok && Array.isArray(doneReqs.data) ? doneReqs.data : [];
        var eligible = reqList.find(function (r) {
          return r.estado === "completada" || r.flujo_estado === "servicio_hecho_confirmado" || r.flujo_estado === "pago_liberado";
        });
        if (!eligible) {
          throw new Error("Solo puedes dejar reseña después de completar un servicio con este cuidador.");
        }
        requireOk(
          await sbRest("reviews", {
            method: "POST",
            token: crAuth.token,
            prefer: "return=representation",
            body: {
              cliente_id: crAuth.user.id,
              cuidador_id: args.caregiverId,
              solicitud_id: eligible.id,
              autor_nombre: String(args.authorName || "").trim(),
              mascota_nombre: String(args.petName || "").trim(),
              estrellas: Math.min(5, Math.max(1, Number(args.rating) || 5)),
              comentario: String(args.comment || "").trim()
            }
          }),
          "Ya dejaste una reseña para este servicio o ocurrió un error."
        );
        return { ok: true };
      }

      case "listPosts": {
        var lpAuth2 = token ? await getAuthUser(token) : null;
        var uidP = lpAuth2 ? lpAuth2.user.id : "";
        var pRes2 = await sbRest(
          "community_posts?select=*,profiles!community_posts_autor_id_fkey(nombre,rol,foto_url),post_likes(profile_id),post_comments(id,autor_id,texto,oculto,creado_en,profiles(nombre,rol))&oculto=eq.false&order=creado_en.desc&limit=40",
          { token: token || SUPABASE_ANON_KEY }
        );
        if (!pRes2.ok || !Array.isArray(pRes2.data)) {
          return { isModerator: Boolean(lpAuth2 && lpAuth2.user.email.toLowerCase() === ADMIN_EMAIL), posts: [] };
        }
        var posts = pRes2.data.map(function (p) {
          var prof = p.profiles || {};
          var likes = Array.isArray(p.post_likes) ? p.post_likes : [];
          var comments = Array.isArray(p.post_comments) ? p.post_comments : [];
          return {
            id: p.id,
            isExample: false,
            authorAccountId: p.autor_id,
            authorName: prof.nombre || "Usuario Cuido",
            authorRole: prof.rol === "cuidador" ? "cuidador" : "cliente",
            kind: p.tipo || "historia",
            petName: p.pet_name || "",
            petType: p.pet_type || "perro",
            zone: p.zona || "Medellín",
            text: p.texto || "",
            photoUrl: p.foto_url || null,
            rating: p.rating || null,
            caregiverName: p.caregiver_name || "",
            caregiverId: null,
            mine: Boolean(uidP && p.autor_id === uidP),
            likeCount: likes.length,
            likedByMe: Boolean(uidP && likes.some(function (l) { return l.profile_id === uidP; })),
            createdAt: p.creado_en,
            comments: comments.filter(function (c) { return !c.oculto; }).map(function (c) {
              return {
                id: c.id,
                authorName: (c.profiles && c.profiles.nombre) || "Usuario",
                text: c.texto,
                mine: Boolean(uidP && c.autor_id === uidP),
                createdAt: c.creado_en
              };
            })
          };
        });
        return { isModerator: Boolean(lpAuth2 && lpAuth2.user.email.toLowerCase() === ADMIN_EMAIL), posts: posts };
      }

      case "createPost": {
        var cpAuth2 = await getAuthUser(token);
        if (!cpAuth2) throw new Error("Inicia sesión para publicar en la comunidad.");
        var pPhoto = args.photo
          ? await uploadPhoto("fotos", "community/" + cpAuth2.user.id + "/" + Date.now() + "." + extForMime(args.photo.mimeType), args.photo, cpAuth2.token)
          : null;
        var temaMap = { cuidado: "Cómo nos va cuidando", recomendacion: "Recomendaciones", pregunta: "Nuestras mascotas", historia: "Nuestras mascotas" };
        requireOk(
          await sbRest("community_posts", {
            method: "POST",
            token: cpAuth2.token,
            body: {
              autor_id: cpAuth2.user.id,
              author_id: cpAuth2.user.id,
              tema: temaMap[args.kind] || "Nuestras mascotas",
              tipo: args.kind || "historia",
              pet_name: String(args.petName || "").trim(),
              pet_type: args.petType || "perro",
              caregiver_name: String(args.caregiverName || "").trim(),
              rating: args.rating || null,
              texto: String(args.text || "").trim(),
              foto_url: pPhoto,
              zona: args.zone || "Medellín"
            }
          }),
          "No se pudo publicar en la comunidad."
        );
        return { ok: true };
      }

      case "toggleLike": {
        var tlAuth = await getAuthUser(token);
        if (!tlAuth) throw new Error("Inicia sesión para dar me gusta.");
        var existingL = await sbRest(
          "post_likes?post_id=eq." + encodeURIComponent(args.postId) + "&profile_id=eq." + encodeURIComponent(tlAuth.user.id),
          { token: tlAuth.token }
        );
        var liked = false;
        if (existingL.ok && Array.isArray(existingL.data) && existingL.data.length > 0) {
          await sbRest("post_likes?post_id=eq." + encodeURIComponent(args.postId) + "&profile_id=eq." + encodeURIComponent(tlAuth.user.id), {
            method: "DELETE",
            token: tlAuth.token
          });
          liked = false;
        } else {
          await sbRest("post_likes", {
            method: "POST",
            token: tlAuth.token,
            body: { post_id: args.postId, profile_id: tlAuth.user.id }
          });
          liked = true;
        }
        var countL = await sbRest("post_likes?post_id=eq." + encodeURIComponent(args.postId) + "&select=post_id", { token: tlAuth.token });
        return { liked: liked, likeCount: countL.ok && Array.isArray(countL.data) ? countL.data.length : 0 };
      }

      case "createComment": {
        var ccAuth = await getAuthUser(token);
        if (!ccAuth) throw new Error("Inicia sesión para comentar.");
        requireOk(
          await sbRest("post_comments", {
            method: "POST",
            token: ccAuth.token,
            body: { post_id: args.postId, autor_id: ccAuth.user.id, texto: String(args.text || "").trim() }
          })
        );
        return { ok: true };
      }

      case "deletePost": {
        var dpAuth = await getAuthUser(token);
        if (!dpAuth) throw new Error("Inicia sesión primero.");
        requireOk(await sbRest("community_posts?id=eq." + encodeURIComponent(args.id), { method: "DELETE", token: dpAuth.token }));
        return { ok: true };
      }

      case "deleteComment": {
        var dcAuth = await getAuthUser(token);
        if (!dcAuth) throw new Error("Inicia sesión primero.");
        requireOk(await sbRest("post_comments?id=eq." + encodeURIComponent(args.id), { method: "DELETE", token: dcAuth.token }));
        return { ok: true };
      }

      case "reportContent": {
        var rcAuth = await getAuthUser(token);
        if (!rcAuth) throw new Error("Inicia sesión para reportar contenido.");
        var payloadR = {
          target_type: args.targetType || "post",
          reportante_id: rcAuth.user.id,
          motivo: args.reason || "Contenido inapropiado"
        };
        if (args.targetType === "comment") payloadR.comment_id = args.targetId;
        else payloadR.post_id = args.targetId;
        requireOk(await sbRest("content_reports", { method: "POST", token: rcAuth.token, body: payloadR }));
        return { hidden: false };
      }

      case "moderationQueue": {
        var mqAuth = await getAuthUser(token);
        if (!mqAuth || mqAuth.user.email.toLowerCase() !== ADMIN_EMAIL) return { items: [] };
        var rpts = await sbRest("content_reports?select=*&order=creado_en.desc", { token: mqAuth.token });
        if (!rpts.ok || !Array.isArray(rpts.data)) return { items: [] };
        var pAll = await sbRest("community_posts?select=id,texto,oculto,creado_en,profiles!community_posts_autor_id_fkey(nombre)", { token: mqAuth.token });
        var cAll2 = await sbRest("post_comments?select=id,texto,oculto,creado_en,profiles(nombre)", { token: mqAuth.token });
        var pm = {}, cm = {}, grouped = {};
        (pAll.ok && Array.isArray(pAll.data) ? pAll.data : []).forEach(function (x) { pm[x.id] = x; });
        (cAll2.ok && Array.isArray(cAll2.data) ? cAll2.data : []).forEach(function (x) { cm[x.id] = x; });
        rpts.data.forEach(function (r) {
          var tType = r.target_type === "comment" ? "comment" : "post";
          var tid = tType === "comment" ? r.comment_id : r.post_id;
          if (!tid) return;
          var key = tType + ":" + tid;
          var obj = tType === "comment" ? cm[tid] : pm[tid];
          if (!obj) return;
          if (!grouped[key]) {
            grouped[key] = {
              targetType: tType,
              id: tid,
              authorName: (obj.profiles && obj.profiles.nombre) || "Usuario",
              text: obj.texto || "",
              hidden: Boolean(obj.oculto),
              reportCount: 0,
              createdAt: r.creado_en
            };
          }
          grouped[key].reportCount++;
        });
        return { items: Object.values(grouped) };
      }

      case "moderateContent": {
        var mcAuth = await getAuthUser(token);
        if (!mcAuth || mcAuth.user.email.toLowerCase() !== ADMIN_EMAIL) throw new Error("Solo administración puede moderar.");
        var tblM = args.targetType === "comment" ? "post_comments" : "community_posts";
        if (args.action === "delete") {
          requireOk(await sbRest(tblM + "?id=eq." + encodeURIComponent(args.id), { method: "DELETE", token: mcAuth.token }));
        } else {
          requireOk(await sbRest(tblM + "?id=eq." + encodeURIComponent(args.id), { method: "PATCH", token: mcAuth.token, body: { oculto: args.action === "hide" } }));
        }
        return { ok: true };
      }

      case "getMemberProfile": {
        var tokG = token || SUPABASE_ANON_KEY;
        var mpRes = await sbRest("profiles?id=eq." + encodeURIComponent(args.accountId) + "&select=*", { token: tokG });
        if (!mpRes.ok || !Array.isArray(mpRes.data) || !mpRes.data[0]) return { member: null, posts: [] };
        var mProf = mpRes.data[0];
        var cgMember = await sbRest("caregivers?profile_id=eq." + encodeURIComponent(mProf.id) + "&select=id,verified&limit=1", { token: tokG });
        var cgMRow = cgMember.ok && Array.isArray(cgMember.data) && cgMember.data[0] ? cgMember.data[0] : null;
        var postsM = await sbRest("community_posts?autor_id=eq." + encodeURIComponent(mProf.id) + "&oculto=eq.false&order=creado_en.desc", { token: tokG });
        return {
          member: {
            id: mProf.id,
            name: mProf.nombre,
            roles: Array.isArray(mProf.roles) && mProf.roles.length ? mProf.roles : [mProf.rol || "cliente"],
            zone: mProf.zona || "Medellín",
            category: mProf.categoria || "",
            experienceYears: Number(mProf.anos_experiencia) || 0,
            caregiverId: cgMRow ? cgMRow.id : null,
            verified: Boolean(cgMRow && cgMRow.verified),
            chatUnlocked: false
          },
          posts: (postsM.ok && Array.isArray(postsM.data) ? postsM.data : []).map(function (p) {
            return {
              id: p.id,
              isExample: false,
              authorAccountId: p.autor_id,
              authorName: mProf.nombre,
              authorRole: mProf.rol || "cliente",
              kind: p.tipo || "historia",
              petName: p.pet_name || "",
              petType: p.pet_type || "perro",
              zone: p.zona || mProf.zona || "Medellín",
              text: p.texto || "",
              photoUrl: p.foto_url || null,
              rating: p.rating || null,
              caregiverName: p.caregiver_name || "",
              caregiverId: null,
              mine: false,
              likeCount: 0,
              likedByMe: false,
              createdAt: p.creado_en,
              comments: []
            };
          })
        };
      }

      case "listConversations": {
        var lcAuth = await getAuthUser(token);
        if (!lcAuth) return { conversations: [], unreadTotal: 0 };
        var cvs = await sbRest("conversations?select=*,caregivers(id,profile_id,nombre,foto_perfil_url,profiles(nombre,foto_url)),profiles!conversations_cliente_id_fkey(id,nombre,foto_url)&order=creado_en.desc", { token: lcAuth.token });
        if (!cvs.ok || !Array.isArray(cvs.data)) return { conversations: [], unreadTotal: 0 };
        var msgsAll = await sbRest("chat_messages?select=*&order=creado_en.desc", { token: lcAuth.token });
        var latestByConv = {};
        (msgsAll.ok && Array.isArray(msgsAll.data) ? msgsAll.data : []).forEach(function (m) {
          if (!latestByConv[m.conversation_id]) latestByConv[m.conversation_id] = m;
        });
        var convList = cvs.data.map(function (cv) {
          var isClient = cv.cliente_id === lcAuth.user.id;
          var cg = cv.caregivers || {};
          var cgProf = cg.profiles || {};
          var cliProf = cv.profiles || {};
          var lastM = latestByConv[cv.id];
          var unread = isClient ? Number(cv.unread_cliente) || 0 : Number(cv.unread_cuidador) || 0;
          return {
            id: cv.id,
            otherName: isClient ? cg.nombre || cgProf.nombre || "Cuidador" : cliProf.nombre || "Cliente",
            otherPhotoUrl: isClient ? cg.foto_perfil_url || cgProf.foto_url || null : cliProf.foto_url || null,
            otherRole: isClient ? "cuidador" : "cliente",
            caregiverId: cv.cuidador_id,
            chatUnlocked: true,
            lastMessage: lastM ? lastM.texto || "Foto enviada" : "Solicitud enviada · Chat abierto",
            lastMessageAt: lastM ? lastM.creado_en : cv.creado_en,
            lastFromMe: Boolean(lastM && lastM.autor_id === lcAuth.user.id),
            unread: unread
          };
        });
        var unreadTotal = convList.reduce(function (sum, c) { return sum + c.unread; }, 0);
        return { conversations: convList, unreadTotal: unreadTotal };
      }

      case "openChatForRequest":
      case "openChatWithCaregiver": {
        var ocAuth = await getAuthUser(token);
        if (!ocAuth) throw new Error("Inicia sesión para chatear.");
        var cgIdChat = args.caregiverId;
        var reqIdChat = args.requestId || null;
        if (reqIdChat && !cgIdChat) {
          var rqRow = requireOk(await sbRest("service_requests?id=eq." + encodeURIComponent(reqIdChat) + "&select=*", { token: ocAuth.token }))[0];
          cgIdChat = rqRow.cuidador_id;
          var clientIdForReq = rqRow.cliente_id;
          var upsertR = requireOk(
            await sbRest("conversations?on_conflict=cliente_id,cuidador_id", {
              method: "POST",
              token: ocAuth.token,
              prefer: "resolution=merge-duplicates,return=representation",
              body: { cliente_id: clientIdForReq, cuidador_id: cgIdChat, solicitud_id: reqIdChat }
            })
          )[0];
          return { conversation: { id: upsertR.id } };
        }
        // Check client already sent a request to this caregiver before unlocking
        var checkRq = await sbRest(
          "service_requests?cliente_id=eq." + encodeURIComponent(ocAuth.user.id) + "&cuidador_id=eq." + encodeURIComponent(cgIdChat) + "&estado=neq.rechazada&limit=1",
          { token: ocAuth.token }
        );
        if (!checkRq.ok || !Array.isArray(checkRq.data) || !checkRq.data[0]) {
          throw new Error("El chat está bloqueado hasta que envíes una solicitud de servicio.");
        }
        var convC = requireOk(
          await sbRest("conversations?on_conflict=cliente_id,cuidador_id", {
            method: "POST",
            token: ocAuth.token,
            prefer: "resolution=merge-duplicates,return=representation",
            body: { cliente_id: ocAuth.user.id, cuidador_id: cgIdChat, solicitud_id: checkRq.data[0].id }
          })
        )[0];
        return { conversation: { id: convC.id } };
      }

      case "getChatMessages": {
        var gmAuth = await getAuthUser(token);
        if (!gmAuth) return { conversation: { unread: 0 }, messages: [] };
        var gmRes = await sbRest("conversations?id=eq." + encodeURIComponent(args.conversationId) + "&select=*,caregivers(nombre,foto_perfil_url,profiles(nombre,foto_url)),profiles!conversations_cliente_id_fkey(nombre,foto_url)", { token: gmAuth.token });
        var cvRow = gmRes.ok && Array.isArray(gmRes.data) && gmRes.data[0] ? gmRes.data[0] : null;
        var mRes = await sbRest("chat_messages?conversation_id=eq." + encodeURIComponent(args.conversationId) + "&order=creado_en.asc", { token: gmAuth.token });
        var isClientGm = cvRow && cvRow.cliente_id === gmAuth.user.id;
        return {
          conversation: {
            id: args.conversationId,
            otherName: cvRow ? (isClientGm ? (cvRow.caregivers && cvRow.caregivers.nombre) || "Cuidador" : (cvRow.profiles && cvRow.profiles.nombre) || "Cliente") : "Chat Cuido",
            otherPhotoUrl: cvRow ? (isClientGm ? cvRow.caregivers && cvRow.caregivers.foto_perfil_url : cvRow.profiles && cvRow.profiles.foto_url) : null,
            otherRole: isClientGm ? "cuidador" : "cliente",
            caregiverId: cvRow ? cvRow.cuidador_id : null,
            chatUnlocked: true,
            unread: 0
          },
          messages: (mRes.ok && Array.isArray(mRes.data) ? mRes.data : []).map(function (m) {
            return {
              id: m.id,
              mine: m.autor_id === gmAuth.user.id,
              text: m.texto || "",
              photoUrl: m.foto_url || null,
              read: Boolean(m.leido),
              createdAt: m.creado_en
            };
          })
        };
      }

      case "sendChatMessage": {
        var scmAuth = await getAuthUser(token);
        if (!scmAuth) throw new Error("Inicia sesión para enviar mensajes.");
        var convLookup = await sbRest(
          "conversations?id=eq." + encodeURIComponent(args.conversationId) + "&select=id,cliente_id,cuidador_id&limit=1",
          { token: scmAuth.token }
        );
        var cvInfo = convLookup.ok && Array.isArray(convLookup.data) && convLookup.data[0] ? convLookup.data[0] : null;
        var computedThreadKey = cvInfo && cvInfo.cliente_id && cvInfo.cuidador_id
          ? cvInfo.cliente_id + "__" + cvInfo.cuidador_id
          : String(args.conversationId);
        var cleanMsgText = String(args.text || "").trim();
        var bypassReason = detectAntiBypassAttempt(cleanMsgText);
        if (bypassReason) {
          await logAntiBypassAlert(scmAuth, args.conversationId, "cuidador", cleanMsgText, bypassReason, "web");
        }
        var cPhoto = args.photo
          ? await uploadPhoto("fotos", "chat/" + scmAuth.user.id + "/" + Date.now() + "." + extForMime(args.photo.mimeType), args.photo, scmAuth.token)
          : null;
        var insM = requireOk(
          await sbRest("chat_messages", {
            method: "POST",
            token: scmAuth.token,
            prefer: "return=representation",
            body: {
              conversation_id: args.conversationId,
              thread_key: computedThreadKey,
              autor_id: scmAuth.user.id,
              sender_id: scmAuth.user.id,
              texto: cleanMsgText,
              text: cleanMsgText,
              foto_url: cPhoto
            }
          }),
          "No se pudo enviar el mensaje."
        )[0];
        return {
          message: {
            id: insM.id,
            mine: true,
            text: insM.texto || "",
            photoUrl: insM.foto_url || null,
            read: false,
            createdAt: insM.creado_en
          },
          warning: bypassReason ? ANTI_BYPASS_WARNING : ""
        };
      }

      case "listStoreConversations": {
        var lscAuth = await getAuthUser(token);
        if (!lscAuth) return { conversations: [] };
        var scRes = await sbRest("store_conversations?select=*,stores(id,profile_id,nombre,foto_url,zona,hace_domicilios),profiles!store_conversations_cliente_id_fkey(id,nombre,foto_url)&order=creado_en.desc", { token: lscAuth.token });
        if (!scRes.ok || !Array.isArray(scRes.data)) return { conversations: [] };
        var smAll = await sbRest("store_chat_messages?select=*&order=creado_en.desc", { token: lscAuth.token });
        var latestS = {};
        (smAll.ok && Array.isArray(smAll.data) ? smAll.data : []).forEach(function (m) { if (!latestS[m.conversation_id]) latestS[m.conversation_id] = m; });
        return {
          conversations: scRes.data.map(function (cv) {
            var isClientS = cv.cliente_id === lscAuth.user.id;
            var st = cv.stores || {};
            var cl = cv.profiles || {};
            var lastSM = latestS[cv.id];
            return {
              id: cv.id,
              otherName: isClientS ? st.nombre || "Tienda" : cl.nombre || "Cliente",
              otherPhotoUrl: isClientS ? st.foto_url || null : cl.foto_url || null,
              otherRole: isClientS ? "tienda" : "cliente",
              storeId: cv.store_id,
              storeZone: st.zona || "Medellín",
              delivery: Boolean(st.hace_domicilios),
              lastMessage: lastSM ? lastSM.texto || "Foto enviada" : "Consulta sobre producto",
              lastMessageAt: lastSM ? lastSM.creado_en : cv.creado_en,
              lastFromMe: Boolean(lastSM && lastSM.autor_id === lscAuth.user.id),
              unread: 0
            };
          })
        };
      }

      case "openStoreChat": {
        var oscAuth = await getAuthUser(token);
        if (!oscAuth) throw new Error("Inicia sesión para escribir a la tienda.");
        var scIns = requireOk(
          await sbRest("store_conversations?on_conflict=cliente_id,store_id", {
            method: "POST",
            token: oscAuth.token,
            prefer: "resolution=merge-duplicates,return=representation",
            body: { cliente_id: oscAuth.user.id, store_id: args.storeId }
          }),
          "No se pudo abrir el chat con la tienda."
        )[0];
        return { conversation: { id: scIns.id } };
      }

      case "getStoreChatMessages": {
        var gscAuth = await getAuthUser(token);
        if (!gscAuth) return { conversation: { unread: 0 }, messages: [] };
        var gscRes = await sbRest("store_conversations?id=eq." + encodeURIComponent(args.conversationId) + "&select=*,stores(nombre,foto_url,zona,hace_domicilios),profiles!store_conversations_cliente_id_fkey(nombre,foto_url)", { token: gscAuth.token });
        var scRow = gscRes.ok && Array.isArray(gscRes.data) && gscRes.data[0] ? gscRes.data[0] : null;
        var smRes = await sbRest("store_chat_messages?conversation_id=eq." + encodeURIComponent(args.conversationId) + "&order=creado_en.asc", { token: gscAuth.token });
        var isClientGsc = scRow && scRow.cliente_id === gscAuth.user.id;
        return {
          conversation: {
            id: args.conversationId,
            otherName: scRow ? (isClientGsc ? (scRow.stores && scRow.stores.nombre) || "Tienda" : (scRow.profiles && scRow.profiles.nombre) || "Cliente") : "Tienda",
            otherPhotoUrl: scRow ? (isClientGsc ? scRow.stores && scRow.stores.foto_url : scRow.profiles && scRow.profiles.foto_url) : null,
            otherRole: isClientGsc ? "tienda" : "cliente",
            storeId: scRow ? scRow.store_id : null,
            unread: 0
          },
          messages: (smRes.ok && Array.isArray(smRes.data) ? smRes.data : []).map(function (m) {
            return {
              id: m.id,
              mine: m.autor_id === gscAuth.user.id,
              text: m.texto || "",
              photoUrl: m.foto_url || null,
              read: Boolean(m.leido),
              createdAt: m.creado_en
            };
          })
        };
      }

      case "sendStoreChatMessage": {
        var sscmAuth = await getAuthUser(token);
        if (!sscmAuth) throw new Error("Inicia sesión para enviar mensajes.");
        var cleanStoreMsg = String(args.text || "").trim();
        var storeBypassReason = detectAntiBypassAttempt(cleanStoreMsg);
        if (storeBypassReason) {
          await logAntiBypassAlert(sscmAuth, args.conversationId, "tienda", cleanStoreMsg, storeBypassReason, "web");
        }
        var sPhoto = args.photo
          ? await uploadPhoto("fotos", "store_chat/" + sscmAuth.user.id + "/" + Date.now() + "." + extForMime(args.photo.mimeType), args.photo, sscmAuth.token)
          : null;
        var insSM = requireOk(
          await sbRest("store_chat_messages", {
            method: "POST",
            token: sscmAuth.token,
            prefer: "return=representation",
            body: {
              conversation_id: args.conversationId,
              autor_id: sscmAuth.user.id,
              texto: cleanStoreMsg,
              foto_url: sPhoto
            }
          }),
          "No se pudo enviar el mensaje a la tienda."
        )[0];
        return {
          message: {
            id: insSM.id,
            mine: true,
            text: insSM.texto || "",
            photoUrl: insSM.foto_url || null,
            read: false,
            createdAt: insSM.creado_en
          },
          warning: storeBypassReason ? ANTI_BYPASS_WARNING : ""
        };
      }

      case "listRequests": {
        var resP = await handleAction("myPanel", { token: token });
        return { requests: resP.requests || [] };
      }

      default:
        throw new Error("Acción no soportada: " + action);
    }
  }

  // Supabase Realtime WebSocket bridge (sync web <-> app immediately)
  function startRealtime() {
    if (!SUPABASE_URL || !SUPABASE_ANON_KEY) return;
    var wsUrl = SUPABASE_URL.replace(/^https:\/\//, "wss://") + "/realtime/v1/websocket?apikey=" + encodeURIComponent(SUPABASE_ANON_KEY) + "&vsn=1.0.0";
    var tables = [
      "profiles", "caregivers", "caregiver_services", "caregiver_verifications",
      "service_requests", "payments", "payment_settings", "reviews",
      "community_posts", "post_likes", "post_comments", "content_reports",
      "conversations", "chat_messages", "stores", "store_products",
      "store_conversations", "store_chat_messages", "anti_bypass_alerts"
    ];
    function triggerRefresh() {
      if (window.__cuidoQC && typeof window.__cuidoQC.invalidateQueries === "function") {
        window.__cuidoQC.invalidateQueries();
      }
    }
    var refCounter = 1;
    var hbTimer = null;
    function connect() {
      try {
        var ws = new WebSocket(wsUrl);
        ws.onopen = function () {
          var tok = getActiveToken();
          var joinPayload = {
            config: {
              broadcast: { self: false },
              presence: { key: "" },
              postgres_changes: tables.map(function (t) {
                return { event: "*", schema: "public", table: t };
              })
            }
          };
          if (tok) joinPayload.access_token = tok;
          ws.send(
            JSON.stringify({
              topic: "realtime:public",
              event: "phx_join",
              payload: joinPayload,
              ref: String(refCounter++)
            })
          );
          hbTimer = window.setInterval(function () {
            if (ws.readyState === 1) {
              ws.send(JSON.stringify({ topic: "phoenix", event: "heartbeat", payload: {}, ref: String(refCounter++) }));
            }
          }, 25000);
        };
        ws.onmessage = function (ev) {
          try {
            var msg = JSON.parse(ev.data);
            if (msg.event === "postgres_changes") {
              triggerRefresh();
            }
          } catch (e) {}
        };
        ws.onclose = function () {
          if (hbTimer) window.clearInterval(hbTimer);
          window.setTimeout(connect, 4000);
        };
      } catch (e) {}
    }
    connect();
    try {
      document.addEventListener("visibilitychange", function () {
        if (!document.hidden) triggerRefresh();
      });
      window.setInterval(function () {
        if (!document.hidden) triggerRefresh();
      }, 12000);
    } catch (e) {}
  }

  startRealtime();

  window.fetch = function (input, init) {
    var url = typeof input === "string" ? input : input && input.url ? input.url : "";
    var isActions = /\/actions(\?|$)/.test(url) || url === "./actions";
    if (!isActions) return realFetch(input, init);
    var body = {};
    try {
      body = JSON.parse((init && init.body) || "{}");
    } catch (e) {
      body = {};
    }
    return handleAction(body.action, body.args)
      .then(function (data) {
        return new Response(JSON.stringify({ data: data }), {
          status: 200,
          headers: { "content-type": "application/json" }
        });
      })
      .catch(function (err) {
        var cleanErr = String((err && err.message) || "No pudimos completar la operación.")
          .replace(/[\r\n]+/g, " ")
          .replace(/^Error:\s*/i, "")
          .trim()
          .slice(0, 480);
        return new Response(
          JSON.stringify({ error: cleanErr || "No pudimos completar la operación." }),
          { status: 400, headers: { "content-type": "application/json" } }
        );
      });
  };
})();
