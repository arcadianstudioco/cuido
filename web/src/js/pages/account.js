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
  
  // Si es admin, redirigir a la página de pagos
  if(isAdmin){
    location.hash="#/admin/pagos";
    return
  }
  
  el.innerHTML=`<section class="page">
<h1>${u.role==="cuidador"?"Panel del cuidador":"Panel del cliente"}</h1>
<div class="box">
${(u.photoUrl||u.photo)?`<img src="${esc(u.photoUrl||u.photo)}" alt="${esc(u.name)}" class="avatar" style="width:64px;height:64px;border-radius:50%;object-fit:cover;margin-bottom:12px">`:`<div class="avatar-placeholder" style="width:64px;height:64px;border-radius:50%;background:#FF6B4A;color:white;display:flex;align-items:center;justify-content:center;font-size:24px;font-weight:bold;margin-bottom:12px">${(u.name||"U")[0].toUpperCase()}</div>`}
<b>${esc(u.name)}</b>
<p>${esc(u.email)} · ${u.role}</p>
${loading?`<p style="color:#999">Cargando perfil...</p>`:""}
${u.petName?`<p>Mascota: ${esc(u.petName)} (${esc(u.petType||"")})</p>`:""}
${u.category?`<p>${esc(u.category)} · ${esc(u.zone||"")} · ${esc(u.years||"")} años</p>`:""}
<button class="btn ghost" id="out">Cerrar sesión</button>
</div>
<h2>Solicitudes</h2>
<div id="requests-list">
${store.state.requests.length?store.state.requests.map((r,i)=>`<div class="box row spread">
<span>${esc(r.service)} con ${esc(r.caregiver)} · ${esc(r.date)}</span>
<b>${r.status} · ${cop(r.amount)}</b>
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
  
  const refresh=()=>account(el);
  addEventListener("cuido:profile-loaded",refresh,{once:true});
  addEventListener("cuido:sync",refresh,{once:true});
}

export function requests(el){account(el)}
