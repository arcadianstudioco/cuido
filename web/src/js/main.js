import {header} from "./components/header.js";import {home} from "./pages/home.js";import {profile} from "./pages/profile.js";
import {community} from "./pages/community.js";import {chat} from "./pages/chat.js";import {login,register} from "./pages/auth.js";import {account,requests} from "./pages/account.js";
import {adminPayments} from "./pages/admin-payments.js";
import {store} from "./store.js";
function route(){const app=document.querySelector("#app"),h=location.hash.replace(/^#/,"")||"/";
app.innerHTML=header()+`<main id="view"></main><footer>Cuido · Medellín e Itagüí · Chat Cuido y pagos dentro de la plataforma</footer>`;
const v=app.querySelector("#view");
if(h==="/")home(v);else if(h.startsWith("/cuidador/"))profile(v,h.split("/")[2]);
else if(h==="/comunidad")community(v);else if(h.startsWith("/chat"))chat(v,h.split("/")[2]);
else if(h==="/entrar")login(v);else if(h==="/registro")register(v);
else if(h==="/solicitudes")requests(v);else if(h==="/admin/pagos")adminPayments(v);else account(v);}
store.startRealtime();
addEventListener("cuido:sync",()=>{const h=location.hash.replace(/^#/,"")||"/";if(["/comunidad","/solicitudes","/cuenta","/admin/pagos"].includes(h))route()});
addEventListener("hashchange",route);route();
