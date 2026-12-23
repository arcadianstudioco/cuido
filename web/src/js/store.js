import {seedPosts,reviews} from "./data.js";
import {sbSelect,sbInsert,sbUpsert,setSbToken,subscribeRealtime} from "./supabase-sync.js";
const K="cuido-v1";
// Estado inicial sin localStorage, todo desde Supabase
let s={user:null,accounts:[],favorites:[],requests:[],posts:seedPosts,conversations:[],payments:[],reviews,caregivers:[],profile:null};
// Cargar solo sesión (no datos)
try{const cached=JSON.parse(localStorage.getItem(K));if(cached?.user?.accessToken){s.user=cached.user;setSbToken(cached.user.accessToken)}}catch{}

export const store={get state(){return s},
// Solo guardar sesión en localStorage, no datos
save(){try{localStorage.setItem(K,JSON.stringify({user:s.user}))}catch{}},
async login(u){s.user=u;if(u?.accessToken)setSbToken(u.accessToken);this.save();await this.loadUserProfile()},
logout(){setSbToken("");s.user=null;s.profile=null;this.save()},
toggleFav(id){s.favorites=s.favorites.includes(id)?s.favorites.filter(x=>x!==id):[...s.favorites,id]},
// Nueva función: cargar perfil completo del usuario
async loadUserProfile(){
  if(!s.user?.id)return;
  const prof=await sbSelect("profiles",`select=*&id=eq.${s.user.id}`);
  if(prof?.[0]){
    s.profile=prof[0];
    s.user.name=prof[0].nombre||s.user.name;
    s.user.photo=prof[0].foto_url||"";
    s.user.photoUrl=prof[0].foto_url||"";
    s.user.zone=prof[0].zona||"Medellín";
    s.user.role=prof[0].rol||s.user.role;
    this.save();
    dispatchEvent(new CustomEvent("cuido:profile-loaded"));
  }
  // Cargar mascota si es cliente
  const pet=await sbSelect("pets",`select=*&profile_id=eq.${s.user.id}&limit=1`);
  if(pet?.[0]){
    s.user.petName=pet[0].nombre||"";
    s.user.petType=pet[0].tipo||"perro";
    s.user.petBreed=pet[0].raza||"";
    s.user.petAge=pet[0].edad||"";
  }
  // Cargar ID de cuidador si es cuidador
  const cg=await sbSelect("caregivers",`select=id&profile_id=eq.${s.user.id}&limit=1`);
  if(cg?.[0])s.user.caregiverId=cg[0].id;
},
async syncFromSupabase(){
  if(!s.user?.id)return;
  try{
    const [posts,reqs,pays]=await Promise.all([
      sbSelect("community_posts","select=*&oculto=eq.false&order=creado_en.desc&limit=50"),
      sbSelect("service_requests",`select=*&or=(cliente_id.eq.${s.user.id},cuidador_id.in.(select id from caregivers where profile_id.eq.${s.user.id}))&order=creado_en.desc`),
      sbSelect("payments",`select=*&or=(cliente_id.eq.${s.user.id},cuidador_id.in.(select id from caregivers where profile_id.eq.${s.user.id}))&order=creado_en.desc`)
    ]);
    // Actualizar posts
    if(Array.isArray(posts)){
      s.posts=posts.map(p=>({
        id:p.id,
        author:p.autor_id?.slice(0,8)||"Cuido",
        role:"Usuario",
        zone:p.zona||"Medellín",
        topic:p.tema||"Cómo nos va cuidando",
        text:p.texto,
        photo:p.foto_url||"",
        likes:0,
        comments:[],
        caregiverId:null
      }));
    }
    // Actualizar requests
    if(Array.isArray(reqs)){
      s.requests=reqs.map(r=>({
        id:r.id,
        caregiverId:r.cuidador_id,
        caregiver:r.cuidador_id||"Cuidador",
        service:r.servicio||"Servicio",
        pet:r.mascota?.nombre||r.mascota?.resumen||"Mascota",
        date:r.fecha||"",
        status:r.estado||"pendiente",
        amount:r.precio_cop||0
      }));
    }
    // Actualizar payments
    if(Array.isArray(pays)){
      s.payments=pays.map(p=>({
        folio:p.folio,
        client:p.cliente_id||"Cliente",
        caregiver:p.cuidador_id||"Cuidador",
        service:"Servicio Cuido",
        date:p.creado_en?.slice(0,10)||"",
        pet:"Mascota",
        method:p.metodo||"nequi",
        status:p.estado||"pendiente_verificacion",
        amount:p.monto_cop||p.total_cop||0,
        fee:p.tarifa_cliente_cop||0
      }));
    }
    dispatchEvent(new CustomEvent("cuido:sync"));
  }catch(e){console.error("Error sync:",e)}
},
startRealtime(){
  this.syncFromSupabase();
  return subscribeRealtime(()=>this.syncFromSupabase());
},
async pushRequest(req,pay){
  await sbInsert("service_requests",{cliente_id:s.user?.id||null,cuidador_id:null,servicio:req.service,mascota:{nombre:req.pet},fecha:req.date||null,mensaje:req.message||"",estado:"pendiente"});
  await sbInsert("payments",{cliente_id:s.user?.id||null,metodo:pay.method,monto_cop:pay.amount,tarifa_cliente_cop:pay.fee,comision_cuidador_cop:Math.round(pay.amount*0.12),folio:pay.folio,estado:"pendiente_verificacion"});
},
async pushPost(post){
  if(s.user?.id)await sbInsert("community_posts",{autor_id:s.user.id,tema:post.topic,texto:post.text,foto_url:post.photo,zona:post.zone});
},
sbUpsert};
