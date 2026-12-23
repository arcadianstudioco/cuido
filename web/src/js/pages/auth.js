import {store} from "../store.js";
import {zones} from "../data.js";
import {toast} from "../utils.js";
import {openCropper} from "../components/cropper.js";
import {sbAuthSignIn,sbAuthSignUp,sbSelect,sbUpsert} from "../supabase-sync.js";

export function login(el){
  el.innerHTML=`<section class="page narrow"><h1>Iniciar sesión</h1><p>Elige cómo entras:</p>
<div class="rolecards"><button data-role="cliente" class="on">Entrar como Cliente</button><button data-role="cuidador">Entrar como Cuidador</button></div>
<form id="login" class="form"><label>Correo<input name="email" type="email" required></label><label>Contraseña<input name="password" type="password" required minlength="6"></label>
<button class="btn big wide">Entrar</button></form><p>¿No tienes cuenta? <a href="#/registro">Crear cuenta</a></p></section>`;
  
  let role="cliente";
  el.querySelectorAll("[data-role]").forEach(b=>b.onclick=()=>{
    role=b.dataset.role;
    el.querySelectorAll("[data-role]").forEach(x=>x.classList.toggle("on",x===b))
  });
  
  el.querySelector("#login").onsubmit=async e=>{
    e.preventDefault();
    const d=new FormData(e.target),email=String(d.get("email")||"").trim(),pass=String(d.get("password")||"");
    const sb=await sbAuthSignIn(email,pass);
    if(sb.ok){
      const user={id:sb.userId,accessToken:sb.accessToken,email,role:role};
      store.login(user);
      await store.syncFromSupabase();
      toast("Sesión iniciada");
      location.hash="#/cuenta";
      return
    }
    toast("Correo o contraseña incorrectos");
  }
}

export function register(el){
  let role="cuidador",photo="";
  const draw=()=>{
    el.innerHTML=`<section class="page narrow"><h1>Crear cuenta</h1><div class="rolecards">
<button data-role="cuidador" class="${role==="cuidador"?"on":""}">Soy cuidador</button><button data-role="cliente" class="${role==="cliente"?"on":""}">Soy cliente</button></div>
<form id="reg" class="form"><h2>Tus datos</h2><div class="cols">
<label>Nombre completo<input name="name" required></label><label>Correo<input name="email" type="email" required></label>
<label>Contraseña<input name="password" type="password" required minlength="6"></label><label>Celular<input name="phone" required></label></div>
${role==="cuidador"?`<h2>Tu experiencia como cuidador</h2><div class="cols">
<label>Categoría<select name="category"><option>Paseos</option><option>Guardería</option><option>Alojamiento</option><option>Visitas a gatos</option><option>Baño</option><option>Adiestramiento</option></select></label>
<label>Años cuidando<input name="years" type="number" min="0" required></label>
<label>Zona<select name="zone">${zones.map(z=>`<option>${z}</option>`).join("")}</select></label></div>
<label>Experiencia<textarea name="experience" required></textarea></label>
<h2>Precios por servicio (COP)</h2><div class="cols">${["Paseos","Guardería","Alojamiento","Visitas a gatos"].map(s=>`<label>${s}<input name="price_${s}" type="number" min="0" placeholder="30000"></label>`).join("")}</div>
<h2>Tu QR para recibir pagos</h2><div class="cols"><label>QR Nequi<input type="file" accept="image/*" data-qr="nequi"></label>
<label>QR Nu<input type="file" accept="image/*" data-qr="nu"></label><label>QR Bancolombia<input type="file" accept="image/*" data-qr="bancolombia"></label></div>`
:`<h2>Tu mascota</h2><div class="cols"><label>Nombre<input name="petName" required></label>
<label>Tipo<select name="petType"><option>Perro</option><option>Gato</option><option>Otro</option></select></label>
<label>Raza<input name="petBreed"></label><label>Edad<input name="petAge"></label></div>`}
<label>Foto de perfil (recorte 1:1)<input type="file" id="photo" accept="image/*"></label><img id="prev" class="preview">
<button class="btn big wide">Crear mi cuenta</button></form></section>`;
    
    el.querySelectorAll("[data-role]").forEach(b=>b.onclick=()=>{role=b.dataset.role;draw()});
    el.querySelector("#photo").onchange=async e=>{
      photo=await openCropper(e.target.files[0])||"";
      el.querySelector("#prev").src=photo
    };
    
    el.querySelector("#reg").onsubmit=async e=>{
      e.preventDefault();
      const d=Object.fromEntries(new FormData(e.target));
      const u={...d,role,photo};
      const sb=await sbAuthSignUp(u.email,u.password,{nombre:u.name,rol:role});
      
      if(sb.ok&&sb.userId){
        u.id=sb.userId;
        u.accessToken=sb.accessToken;
        await sbUpsert("profiles",{
          id:sb.userId,
          nombre:u.name,
          correo:u.email,
          celular:u.phone,
          rol:role,
          zona:u.zone||"Medellín",
          foto_url:photo||null
        });
        
        if(role==="cuidador"){
          const prices={};
          ["Paseos","Guardería","Alojamiento","Visitas a gatos"].forEach(s=>{
            if(u["price_"+s])prices[s]=+u["price_"+s]
          });
          await sbUpsert("caregivers",{
            profile_id:sb.userId,
            nombre:u.name,
            categoria:u.category,
            anos_experiencia:+u.years||0,
            experiencia:u.experience,
            zona:u.zone,
            precios:prices,
            foto_perfil_url:photo||null,
            activo:true
          },"profile_id");
        }else{
          await sbUpsert("pets",{
            profile_id:sb.userId,
            nombre:u.petName,
            tipo:u.petType,
            raza:u.petBreed,
            edad:u.petAge
          });
        }
        
        const user={id:sb.userId,accessToken:sb.accessToken,email:u.email,role:role,photoUrl:photo||null};
        store.login(user);
        await store.syncFromSupabase();
        toast("Cuenta creada");
        location.hash="#/cuenta";
        return
      }
      
      if(!sb.ok&&sb.error&&sb.error.toLowerCase().includes("already")){
        return toast("Ese correo ya tiene cuenta. Inicia sesión.")
      }
      toast("Error al crear cuenta")
    };
  };
  draw();
}
