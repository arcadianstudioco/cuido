import {store} from "../store.js";
import {cop,esc} from "../utils.js";
import {sbSelect,sbUpsert} from "../supabase-sync.js";

export async function adminPayments(el){
  const u=store.state.user;
  if(!u||u.role!=="admin"){
    el.innerHTML=`<section class="page narrow"><h1>Acceso denegado</h1><p>Solo administradores pueden ver esta página.</p></section>`;
    return
  }
  
  // Cargar pagos con datos de cuidadores
  const payments=await sbSelect("payments",`select=*,service_requests(*),caregivers(nombre,zona,foto_perfil_url,nequi_number,qr_nequi_url,nu_account,qr_nu_url,bancolombia_account,qr_bancolombia_url)&order=creado_en.desc`);
  
  if(!payments){
    el.innerHTML=`<section class="page"><h1>Error</h1><p>No se pudieron cargar los pagos.</p></section>`;
    return
  }
  
  // Calcular estadísticas
  const total=payments.reduce((sum,p)=>sum+(p.total_cop||p.monto_cop||0),0);
  const pending=payments.filter(p=>p.estado==="pendiente"||p.estado==="pendiente_verificacion");
  const completed=payments.filter(p=>p.estado==="liberado"||p.estado==="verificado");
  const failed=payments.filter(p=>p.estado==="rechazado"||p.estado==="fallido");
  
  const pendingAmount=pending.reduce((sum,p)=>sum+(p.total_cop||p.monto_cop||0),0);
  const completedCount=completed.length;
  const caregiversPaid=new Set(completed.map(p=>p.cuidador_id)).size;
  
  // Calcular cambios porcentuales (simulado)
  const totalChange=4.5;
  const completedChange=8;
  const paidChange=5;
  
  let currentFilter="todos";
  
  const render=()=>{
    const filtered=currentFilter==="todos"?payments:
      currentFilter==="completados"?completed:
      currentFilter==="pendientes"?pending:failed;
    
    el.innerHTML=`<section class="page admin-payments">
<div class="admin-header">
<div class="admin-title">
<div style="width:48px;height:48px;background:#0E7C66;border-radius:12px;display:flex;align-items:center;justify-content:center;margin-right:16px">
<svg width="24" height="24" fill="white" viewBox="0 0 24 24"><rect x="3" y="6" width="18" height="12" rx="2"/><path d="M3 10h18M7 15h2"/></svg>
</div>
<div>
<h1 style="margin:0;font-size:32px;font-weight:800">Pagos</h1>
<p style="margin:4px 0 0;color:#666">Gestiona los pagos de los cuidadores en la plataforma.</p>
</div>
</div>
<div class="admin-actions">
<button class="btn ghost" style="display:flex;align-items:center;gap:8px">
<svg width="20" height="20" fill="currentColor" viewBox="0 0 24 24"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
Exportar reporte
</button>
<button class="btn ghost" style="display:flex;align-items:center;gap:8px">
<svg width="20" height="20" fill="currentColor" viewBox="0 0 24 24"><path d="M9 11H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2zm2-7h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V9h14v11z"/></svg>
Últimos 30 días
</button>
</div>
</div>

<div class="stats-grid">
<div class="stat-card green">
<div class="stat-icon">
<svg width="24" height="24" fill="white" viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm.31-8.86c-1.77-.45-2.34-.94-2.34-1.67 0-.84.79-1.43 2.1-1.43 1.38 0 1.9.66 1.94 1.64h1.71c-.05-1.34-.87-2.57-2.49-2.97V5H10.9v1.69c-1.51.32-2.72 1.3-2.72 2.81 0 1.79 1.49 2.69 3.66 3.21 1.95.46 2.34 1.15 2.34 1.87 0 .53-.39 1.39-2.1 1.39-1.6 0-2.23-.72-2.32-1.64H8.04c.1 1.7 1.36 2.66 2.86 2.97V19h2.34v-1.67c1.52-.29 2.72-1.16 2.73-2.77-.01-2.2-1.9-2.96-3.66-3.42z"/></svg>
</div>
<div class="stat-content">
<p class="stat-label">Total Pagado</p>
<p class="stat-value">${cop(total)}</p>
<p class="stat-change positive">+${totalChange}%</p>
</div>
<div class="stat-chart green-chart"></div>
</div>

<div class="stat-card yellow">
<div class="stat-icon yellow-icon">
<svg width="24" height="24" fill="white" viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
</div>
<div class="stat-content">
<p class="stat-label">Pagos Pendientes</p>
<p class="stat-value">${cop(pendingAmount)}</p>
</div>
<div class="stat-chart yellow-chart"></div>
</div>

<div class="stat-card green">
<div class="stat-icon">
<svg width="24" height="24" fill="white" viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
</div>
<div class="stat-content">
<p class="stat-label">Pagos Completados</p>
<p class="stat-value">${completedCount} <span style="font-size:16px;font-weight:normal">↑${completedChange}%</span></p>
</div>
<div class="stat-chart green-chart"></div>
</div>

<div class="stat-card blue">
<div class="stat-icon blue-icon">
<svg width="24" height="24" fill="white" viewBox="0 0 24 24"><path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg>
</div>
<div class="stat-content">
<p class="stat-label">Cuidadores Pagados</p>
<p class="stat-value">${caregiversPaid} <span style="font-size:16px;font-weight:normal">↑${paidChange}%</span></p>
</div>
<div class="stat-chart blue-chart"></div>
</div>
</div>

<div class="filter-tabs">
<button class="tab ${currentFilter==="todos"?"active":""}" data-filter="todos">Todos (${payments.length})</button>
<button class="tab ${currentFilter==="completados"?"active":""}" data-filter="completados">Completados (${completed.length})</button>
<button class="tab ${currentFilter==="pendientes"?"active":""}" data-filter="pendientes">Pendientes (${pending.length})</button>
<button class="tab ${currentFilter==="fallidos"?"active":""}" data-filter="fallidos">Fallidos (${failed.length})</button>
</div>

<div class="payments-table">
<table>
<thead>
<tr>
<th>Cuidador</th>
<th>Monto</th>
<th>Método de pago</th>
<th>Fecha</th>
<th>Estado</th>
<th>Acciones</th>
</tr>
</thead>
<tbody>
${filtered.map(p=>{
  const cg=p.caregivers||{};
  const req=p.service_requests||{};
  const amount=p.total_cop||p.monto_cop||0;
  const date=new Date(p.creado_en||Date.now());
  const dateStr=date.toLocaleDateString("es-CO",{day:"2-digit",month:"2-digit",year:"numeric"});
  const timeStr=date.toLocaleTimeString("es-CO",{hour:"2-digit",minute:"2-digit",hour12:true});
  
  const statusClass=p.estado==="liberado"||p.estado==="verificado"?"completed":
    p.estado==="pendiente"||p.estado==="pendiente_verificacion"?"pending":"failed";
  const statusText=p.estado==="liberado"||p.estado==="verificado"?"Completado":
    p.estado==="pendiente"||p.estado==="pendiente_verificacion"?"Pendiente":"Fallido";
  
  const methodIcon=p.metodo==="nequi"?`<div style="width:32px;height:32px;background:#652D90;border-radius:8px;display:flex;align-items:center;justify-content:center;color:white;font-weight:bold;font-size:12px">N</div>`:
    p.metodo==="nu"?`<div style="width:32px;height:32px;background:#820AD1;border-radius:8px;display:flex;align-items:center;justify-content:center;color:white;font-weight:bold;font-size:12px">Nu</div>`:
    `<div style="width:32px;height:32px;background:#FEDB00;border-radius:8px;display:flex;align-items:center;justify-content:center;color:#003DA5;font-weight:bold;font-size:10px">BC</div>`;
  
  const methodName=p.metodo==="nequi"?"Nequi":p.metodo==="nu"?"Nu":"Bancolombia";
  
  return `<tr data-payment-id="${p.id}">
<td>
<div style="display:flex;align-items:center;gap:12px">
${cg.foto_perfil_url?`<img src="${esc(cg.foto_perfil_url)}" alt="${esc(cg.nombre||"")}" style="width:48px;height:48px;border-radius:50%;object-fit:cover">`:`<div style="width:48px;height:48px;border-radius:50%;background:#FF6B4A;color:white;display:flex;align-items:center;justify-content:center;font-weight:bold;font-size:18px">${(cg.nombre||"C")[0].toUpperCase()}</div>`}
<div>
<p style="margin:0;font-weight:600">${esc(cg.nombre||"Cuidador")}</p>
<p style="margin:4px 0 0;font-size:14px;color:#666"><svg width="14" height="14" fill="currentColor" viewBox="0 0 24 24" style="vertical-align:middle;margin-right:4px"><path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/></svg>${esc(cg.zona||"")}</p>
</div>
</div>
</td>
<td><span style="font-weight:600;font-size:16px">${cop(amount)}</span></td>
<td>
<div style="display:flex;align-items:center;gap:8px">
${methodIcon}
<span>${methodName}</span>
</div>
</td>
<td>
<div style="display:flex;align-items:center;gap:8px">
<svg width="16" height="16" fill="#666" viewBox="0 0 24 24"><path d="M9 11H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2zm2-7h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V9h14v11z"/></svg>
<div>
<p style="margin:0">${dateStr}</p>
<p style="margin:2px 0 0;font-size:12px;color:#999">${timeStr}</p>
</div>
</div>
</td>
<td>
<span class="status-badge ${statusClass}">${statusText}</span>
</td>
<td>
<div class="actions-menu">
<button class="actions-btn" data-payment="${p.id}">
<svg width="20" height="20" fill="currentColor" viewBox="0 0 24 24"><circle cx="12" cy="5" r="2"/><circle cx="12" cy="12" r="2"/><circle cx="12" cy="19" r="2"/></svg>
</button>
</div>
</td>
</tr>`
}).join("")}
</tbody>
</table>
</div>

<div class="pagination">
<p style="color:#666">Mostrando 1 - ${Math.min(filtered.length,5)} de ${filtered.length} pagos</p>
<div class="pagination-buttons">
<button class="btn ghost small">‹</button>
<button class="btn small active">1</button>
<button class="btn ghost small">2</button>
<button class="btn ghost small">3</button>
<button class="btn ghost small">...</button>
<button class="btn ghost small">9</button>
<button class="btn ghost small">›</button>
</div>
</div>
</section>`;
    
    // Event listeners
    el.querySelectorAll("[data-filter]").forEach(btn=>btn.onclick=()=>{
      currentFilter=btn.dataset.filter;
      render();
    });
    
    el.querySelectorAll("[data-payment]").forEach(btn=>btn.onclick=(e)=>{
      e.stopPropagation();
      const paymentId=btn.dataset.payment;
      const payment=payments.find(p=>p.id===paymentId);
      showPaymentActions(e.currentTarget,payment);
    });
  };
  
  render();
}

function showPaymentActions(btn,payment){
  // Remover menús existentes
  document.querySelectorAll(".actions-dropdown").forEach(d=>d.remove());
  
  const dropdown=document.createElement("div");
  dropdown.className="actions-dropdown";
  dropdown.innerHTML=`
<button class="dropdown-item" data-action="receipt">
<svg width="20" height="20" fill="currentColor" viewBox="0 0 24 24"><path d="M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zM6 20V4h7v5h5v11H6z"/></svg>
Ver comprobante
</button>
<button class="dropdown-item" data-action="pay">
<svg width="20" height="20" fill="currentColor" viewBox="0 0 24 24"><rect x="2" y="6" width="20" height="12" rx="2"/><path d="M2 10h20"/></svg>
Abrir formas de pago
</button>`;
  
  const rect=btn.getBoundingClientRect();
  dropdown.style.top=rect.bottom+5+"px";
  dropdown.style.right=window.innerWidth-rect.right+"px";
  document.body.appendChild(dropdown);
  
  dropdown.querySelector("[data-action='receipt']").onclick=()=>{
    alert("Ver comprobante: "+payment.folio);
    dropdown.remove();
  };
  
  dropdown.querySelector("[data-action='pay']").onclick=async()=>{
    dropdown.remove();
    await showPayCaregiver(payment);
  };
  
  // Cerrar al click fuera
  setTimeout(()=>{
    document.addEventListener("click",function closeDropdown(){
      dropdown.remove();
      document.removeEventListener("click",closeDropdown);
    });
  },100);
}

async function showPayCaregiver(payment){
  if(!payment.cuidador_id){
    alert("Este pago no tiene cuidador asignado");
    return
  }
  
  const cgData=await sbSelect("caregivers",`select=*&id=eq.${payment.cuidador_id}`);
  if(!cgData||!cgData[0]){
    alert("No se pudo cargar la información del cuidador");
    return
  }
  
  const cg=cgData[0];
  const hasPaymentInfo=cg.qr_nequi_url||cg.qr_nu_url||cg.qr_bancolombia_url||cg.nequi_number||cg.nu_account||cg.bancolombia_account;
  
  const total=payment.total_cop||payment.monto_cop||0;
  const commission=Math.round(total*0.12);
  const payout=total-commission;
  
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
<p style="color:#666;margin-top:8px">Pago de servicio · Folio: ${esc(payment.folio||"")}</p>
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
  
  modal.querySelector("#close-modal").onclick=()=>modal.remove();
  
  if(hasPaymentInfo){
    const receiptInput=modal.querySelector("#receipt-upload");
    const confirmBtn=modal.querySelector("#confirm-transfer");
    
    if(receiptInput){
      receiptInput.onchange=()=>{
        confirmBtn.disabled=!receiptInput.files[0];
      };
    }
    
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
          await new Promise(r=>setTimeout(r,1000));
          
          await sbUpsert("payments",{
            id:payment.id,
            estado:"liberado",
            liberado_en:new Date().toISOString(),
            total_cop:total,
            comision_cuidador_cop:commission,
            caregiver_payout_cop:payout
          },"id");
          
          alert("✓ Transferencia confirmada");
          modal.remove();
          location.reload();
        }catch(e){
          console.error(e);
          alert("Error al guardar");
          confirmBtn.disabled=false;
          confirmBtn.textContent="Confirmar transferencia";
        }
      };
    }
  }
  
  modal.onclick=e=>{if(e.target===modal)modal.remove()};
}
