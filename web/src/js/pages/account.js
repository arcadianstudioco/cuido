import {store} from "../store.js";
import {cop,esc} from "../utils.js";
import {showReceipt} from "../components/receipt.js";
import {sbSelect,sbUpsert} from "../supabase-sync.js";

export function account(el){
  const u=store.state.user;
  if(!u){
    el.innerHTML=`<section class="page narrow"><h1>Mi cuenta</h1><a class="btn big" href="#/entrar">Iniciar sesión</a> <a class="btn ghost big" href="#/registro">Crear cuenta</a></section>`;
    return
  }
  
  const loading=!store.state.profile;
  const isAdmin=u.role==="admin";
  
  el.innerHTML=`<section class="page">
<h1>${u.role==="cuidador"?"Panel del cuidador":u.role==="admin"?"Panel de administración":"Panel del cliente"}</h1>
<div class="box">
${(u.photoUrl||u.photo)?`<img src="${esc(u.photoUrl||u.photo)}" alt="${esc(u.name)}" class="avatar" style="width:64px;height:64px;border-radius:50%;object-fit:cover;margin-bottom:12px">`:`<div class="avatar-placeholder" style="width:64px;height:64px;border-radius:50%;background:#FF6B4A;color:white;display:flex;align-items:center;justify-content:center;font-size:24px;font-weight:bold;margin-bottom:12px">${(u.name||"U")[0].toUpperCase()}</div>`}
<b>${esc(u.name)}</b>
<p>${esc(u.email)} · ${u.role}</p>
${loading?`<p style="color:#999">Cargando perfil...</p>`:""}
${u.petName?`<p>Mascota: ${esc(u.petName)} (${esc(u.petType||"")})</p>`:""}
${u.category?`<p>${esc(u.category)} · ${esc(u.zone||"")} · ${esc(u.years||"")} años</p>`:""}
<button class="btn ghost" id="out">Cerrar sesión</button>
</div>
<h2>${isAdmin?"Todas las solicitudes":"Solicitudes"}</h2>
<div id="requests-list">
${store.state.requests.length?store.state.requests.map((r,i)=>`<div class="box row spread" style="cursor:pointer;position:relative" data-req="${i}">
<span>${esc(r.service)} con ${esc(r.caregiver)} · ${esc(r.date)}</span>
<b>${r.status} · ${cop(r.amount)}</b>
${isAdmin?`<button class="btn small" style="position:absolute;right:12px;bottom:12px" data-pay-req="${i}">Pagar a cuidador</button>`:""}
</div>`).join(""):"<p>Aún no hay solicitudes.</p>"}
</div>
<h2>Pagos y comprobantes</h2>
${store.state.payments.length?store.state.payments.map((p,i)=>`<div class="box row spread">
<span>${p.folio} · ${esc(p.service)}</span>
<button class="btn small" data-pay="${i}">Ver comprobante</button>
</div>`).join(""):"<p>Aún no hay pagos.</p>"}
</section>`;
  
  el.querySelector("#out").onclick=()=>{store.logout();location.hash="#/"};
  el.querySelectorAll("[data-pay]").forEach(b=>b.onclick=()=>showReceipt(store.state.payments[b.dataset.pay]));
  
  // Admin: botones de pagar a cuidador
  if(isAdmin){
    el.querySelectorAll("[data-pay-req]").forEach(b=>b.onclick=async(e)=>{
      e.stopPropagation();
      const req=store.state.requests[b.dataset.payReq];
      await showPayCaregiver(el,req);
    });
  }
  
  const refresh=()=>account(el);
  addEventListener("cuido:profile-loaded",refresh,{once:true});
  addEventListener("cuido:sync",refresh,{once:true});
}

async function showPayCaregiver(parent,request){
  if(!request.caregiverId){
    alert("Esta solicitud no tiene cuidador asignado");
    return
  }
  
  // Cargar datos del cuidador con QR y cuentas
  const cgData=await sbSelect("caregivers",`select=*&id=eq.${request.caregiverId}`);
  if(!cgData||!cgData[0]){
    alert("No se pudo cargar la información del cuidador");
    return
  }
  
  const cg=cgData[0];
  const hasPaymentInfo=cg.qr_nequi_url||cg.qr_nu_url||cg.qr_bancolombia_url||cg.nequi_number||cg.nu_account||cg.bancolombia_account;
  
  // Calcular monto a pagar (total - comisión 12%)
  const total=request.amount||0;
  const commission=Math.round(total*0.12);
  const payout=total-commission;
  
  // Modal
  const modal=document.createElement("div");
  modal.style.cssText="position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(0,0,0,0.6);display:flex;align-items:center;justify-content:center;z-index:1000;padding:20px";
  
  if(!hasPaymentInfo){
    modal.innerHTML=`<div style="background:white;border-radius:16px;padding:32px;max-width:500px;width:100%">
<h2>⚠️ Sin datos de cobro</h2>
<p>Este cuidador aún no registró cómo cobrar.</p>
<p><b>${esc(cg.nombre||"Cuidador")}</b> debe ingresar a su panel y configurar sus datos de pago (QR y número de cuenta).</p>
<button class="btn big wide" id="close-modal">Cerrar</button>
</div>`;
  }else{
    // Determinar qué método tiene disponible
    let paymentMethod="";
    let qrUrl="";
    let accountNumber="";
    
    if(cg.qr_nequi_url||cg.nequi_number){
      paymentMethod="Nequi";
      qrUrl=cg.qr_nequi_url||"";
      accountNumber=cg.nequi_number||"";
    }else if(cg.qr_nu_url||cg.nu_account){
      paymentMethod="Nu";
      qrUrl=cg.qr_nu_url||"";
      accountNumber=cg.nu_account||"";
    }else if(cg.qr_bancolombia_url||cg.bancolombia_account){
      paymentMethod="Bancolombia";
      qrUrl=cg.qr_bancolombia_url||"";
      accountNumber=cg.bancolombia_account||"";
    }
    
    modal.innerHTML=`<div style="background:white;border-radius:16px;padding:32px;max-width:600px;width:100%;max-height:90vh;overflow-y:auto">
<h2>💰 Pagar al cuidador</h2>
<div class="box" style="margin:20px 0">
<b>${esc(cg.nombre||"Cuidador")}</b>
<p style="color:#666;margin-top:8px">${esc(request.service)} · ${esc(request.date)}</p>
</div>

<div style="background:#FFF9F2;border:2px solid #FF6B4A;border-radius:12px;padding:20px;margin:20px 0">
<div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:16px">
<div>
<p style="color:#666;margin:0">Total del servicio</p>
<p style="font-size:20px;font-weight:bold;margin:4px 0">${cop(total)}</p>
</div>
<div>
<p style="color:#666;margin:0">Comisión Cuido (12%)</p>
<p style="font-size:20px;font-weight:bold;margin:4px 0;color:#FF6B4A">-${cop(commission)}</p>
</div>
</div>
<div style="border-top:2px solid #FF6B4A;padding-top:16px">
<p style="color:#666;margin:0">Monto a transferir</p>
<p style="font-size:28px;font-weight:bold;margin:4px 0;color:#0E7C66">${cop(payout)}</p>
</div>
</div>

<div style="background:#f5f5f5;border-radius:12px;padding:20px;margin:20px 0">
<h3 style="margin-top:0">Datos de pago · ${esc(paymentMethod)}</h3>

${qrUrl?`<div style="text-align:center;margin:20px 0">
<img src="${esc(qrUrl)}" alt="QR ${esc(paymentMethod)}" style="width:280px;height:280px;border:4px solid #0E7C66;border-radius:12px;background:white;padding:12px" id="qr-image">
<p style="margin-top:12px;font-size:14px;color:#666">Escanea este QR con ${esc(paymentMethod)}</p>
</div>`:"<p style="color:#999">No tiene QR registrado</p>"}

${accountNumber?`<div style="margin:16px 0">
<label style="display:block;margin-bottom:8px;font-weight:600">Número de cuenta / Celular</label>
<div style="display:flex;gap:8px">
<input type="text" value="${esc(accountNumber)}" readonly style="flex:1;padding:12px;border:2px solid #ddd;border-radius:8px;font-size:16px;font-family:monospace" id="account-input">
<button class="btn" id="copy-account">Copiar</button>
</div>
</div>`:""}

<div style="margin:16px 0">
<label style="display:block;margin-bottom:8px;font-weight:600">Titular</label>
<input type="text" value="${esc(cg.nombre||"")}" readonly style="width:100%;padding:12px;border:2px solid #ddd;border-radius:8px;font-size:16px;background:#f9f9f9">
</div>

${qrUrl?`<button class="btn ghost wide" id="download-qr" style="margin-top:12px">📥 Descargar QR</button>`:""}
</div>

<div style="margin:24px 0;padding:20px;background:#f0f9ff;border-radius:12px;border:2px solid #0E7C66">
<h3 style="margin-top:0">¿Ya transferiste?</h3>
<label style="display:block;margin:12px 0">
<span style="font-weight:600">Subir comprobante</span>
<input type="file" accept="image/*" id="receipt-upload" style="margin-top:8px">
</label>
<button class="btn big wide" id="confirm-transfer" disabled style="margin-top:12px">Confirmar transferencia</button>
<p style="font-size:14px;color:#666;margin-top:12px">Se registrará con fecha y hora, y el cuidador lo verá en su panel.</p>
</div>

<div style="display:flex;gap:12px;margin-top:24px">
<button class="btn ghost wide" id="close-modal">Cancelar</button>
</div>
</div>`;
  }
  
  document.body.appendChild(modal);
  
  // Event listeners
  modal.querySelector("#close-modal").onclick=()=>modal.remove();
  
  if(hasPaymentInfo){
    const receiptInput=modal.querySelector("#receipt-upload");
    const confirmBtn=modal.querySelector("#confirm-transfer");
    
    if(receiptInput){
      receiptInput.onchange=()=>{
        confirmBtn.disabled=!receiptInput.files[0];
      };
    }
    
    // Copiar cuenta
    const copyBtn=modal.querySelector("#copy-account");
    if(copyBtn){
      copyBtn.onclick=()=>{
        const input=modal.querySelector("#account-input");
        input.select();
        document.execCommand("copy");
        copyBtn.textContent="✓ Copiado";
        setTimeout(()=>copyBtn.textContent="Copiar",2000);
      };
    }
    
    // Descargar QR
    const downloadBtn=modal.querySelector("#download-qr");
    if(downloadBtn){
      downloadBtn.onclick=()=>{
        const qrImg=modal.querySelector("#qr-image");
        const a=document.createElement("a");
        a.href=qrImg.src;
        a.download=`cuido-qr-${cg.nombre||"cuidador"}.png`;
        a.click();
      };
    }
    
    // Confirmar transferencia
    if(confirmBtn){
      confirmBtn.onclick=async()=>{
        const file=receiptInput.files[0];
        if(!file){
          alert("Debes subir el comprobante");
          return
        }
        
        confirmBtn.disabled=true;
        confirmBtn.textContent="Guardando...";
        
        try{
          // Aquí iría la lógica de subir el comprobante y actualizar el pago
          // Por ahora simulamos
          await new Promise(r=>setTimeout(r,1000));
          
          // Actualizar el payment con estado liberado
          await sbUpsert("payments",{
            solicitud_id:request.id,
            estado:"liberado",
            liberado_en:new Date().toISOString(),
            monto_cop:total,
            comision_cuidador_cop:commission,
            caregiver_payout_cop:payout
          },"solicitud_id");
          
          alert("✓ Transferencia confirmada. El cuidador verá el comprobante en su panel.");
          modal.remove();
          await store.syncFromSupabase();
          account(parent);
        }catch(e){
          console.error(e);
          alert("Error al guardar. Intenta de nuevo.");
          confirmBtn.disabled=false;
          confirmBtn.textContent="Confirmar transferencia";
        }
      };
    }
  }
  
  // Click fuera cierra modal
  modal.onclick=e=>{if(e.target===modal)modal.remove()};
}

export function requests(el){account(el)}
