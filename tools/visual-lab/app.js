/* UnifiedTV local accessibility & screenshot preview. Visual geometry adapted
   from UnifiedCatalogActivity.java / UnifiedCatalogSettingsActivity.java and StreamUi.java.
   Demo titles and installed applications are examples for visual review. */
const h=React.createElement;
const IconData=window.UNIFIEDTV_ICONS;
function Icon({name,size=20,color='currentColor'}){return h('svg',{className:'ico',width:size,height:size,viewBox:'0 0 24 24',color,'aria-hidden':true},(IconData[name]||IconData.info).map((path,i)=>h('path',{...path,key:i})));}
const NAV=[['home','Inicio','house'],['movies','Películas','film'],['series','Series','tv'],['search','Buscar','search'],['watch','Seguir viendo','layers'],['apps','Apps y fuentes','apps'],['live','Entradas de TV','input']];
const SETTINGS=[['appearance','Apariencia','palette'],['catalog','Catálogo','film'],['platforms','Plataformas','apps'],['watch','Seguir viendo','layers'],['updates','Actualizaciones','download'],['permissions','Permisos','check'],['recovery','Recuperación','house'],['about','Información','info']];
const TITLES=[
 {name:'El último horizonte',yr:'2026',kind:'Película',rating:'8,6',brand:'NETFLIX',bg:'#36252f',glow:'#8e3c45'},
 {name:'Ecos del mañana',yr:'2025',kind:'Serie',rating:'8,1',brand:'prime video',bg:'#1c3449',glow:'#3999c6'},
 {name:'Cielo de ceniza',yr:'2026',kind:'Película',rating:'7,9',brand:'Disney+',bg:'#392b38',glow:'#c87850'},
 {name:'La frontera',yr:'2024',kind:'Serie',rating:'8,7',brand:'HBO MAX',bg:'#25214a',glow:'#7554b1'},
 {name:'Ciudad sumergida',yr:'2026',kind:'Película',rating:'7,5',brand:'NETFLIX',bg:'#203742',glow:'#5a9baa'},
 {name:'Código cero',yr:'2025',kind:'Serie',rating:'8,4',brand:'Apple TV+',bg:'#2f2f38',glow:'#767e9e'},
 {name:'El silencio',yr:'2023',kind:'Película',rating:'8,0',brand:'SkyShowtime',bg:'#442b38',glow:'#ba597a'},
 {name:'La órbita',yr:'2026',kind:'Serie',rating:'7,7',brand:'ATRESplayer',bg:'#35322c',glow:'#c99a56'},
 {name:'Aguas profundas',yr:'2025',kind:'Película',rating:'7,8',brand:'Movistar+',bg:'#233e3f',glow:'#6ea58a'},
 {name:'Luz nocturna',yr:'2025',kind:'Serie',rating:'8,2',brand:'HBO MAX',bg:'#392643',glow:'#965b9c'},
 {name:'Archipiélago',yr:'2024',kind:'Película',rating:'7,9',brand:'Disney+',bg:'#283e48',glow:'#528ba2'},
 {name:'Vértigo',yr:'2026',kind:'Película',rating:'8,3',brand:'prime video',bg:'#3c292c',glow:'#b65d6a'}
];
const DEFAULT_ACCENT='#e3293f';
const APPS=[
 ['YouTube','YouTube','#ff363c'],['Netflix','NETFLIX','#ff363c'],['Prime Video','prime video','#0099ff'],
 ['Disney+','Disney+','#08cae7'],['Hulu','Hulu','#00d990'],['HBO Max','HBO MAX','#a53cff'],
 ['Apple TV+','Apple TV+','#728cff'],['Movistar Plus+','Movistar+','#00cddb'],
 ['Crunchyroll','Crunchyroll','#ff7021'],['SkyShowtime','SkyShowtime','#728cff'],
 ['ATRESplayer','ATRESplayer','#55bcf2'],['Pluto TV','Pluto TV','#55bcf2']
];
const OTHER_APPS=[['Plex','Plex','#a53cff'],['Jellyfin','Jellyfin','#b28ef7'],['Kodi','Kodi','#008fff'],
 ['Stremio','Stremio','#a53cff'],['MUBI','MUBI','#a4c6ff'],['Paramount+','Paramount+','#00a8e1'],
 ['Nuvio','Nuvio','#d5b3fa']];
const params=new URLSearchParams(window.__PREVIEW_PARAMS||window.location.search);
function Apps({setPage,setModal}){
 const apps=params.get('list')==='long' ? APPS.concat(OTHER_APPS) : APPS;
 function navigate(e){
  const cards=Array.from(e.currentTarget.querySelectorAll('.app-card'));
  const action=e.currentTarget.querySelector('.link-row');
  const index=cards.indexOf(e.target);
  if(index===-1 && e.target!==action)return;
  const rail=document.querySelector('.nav-entry.active');
  let target;
  if(e.key==='ArrowLeft')target=index>0 && index%6 ? cards[index-1] : rail;
  else if(e.key==='ArrowRight')target=index>=0 && index%6<5 && cards[index+1];
  else if(e.key==='ArrowUp')target=e.target===action ? cards[Number(action.dataset.from)] : cards[index-6];
  else if(e.key==='ArrowDown' && index>=0){
   const nextRow=(Math.floor(index/6)+1)*6;
   target=nextRow<cards.length ? cards[Math.min(index+6,cards.length-1)] : action;
   if(target===action)action.dataset.from=index;
  }else return;
  e.preventDefault();
  if(target)target.focus();
 }
 return h('div',{className:'apps',onKeyDown:navigate},
  h('h1',{className:'page-title'},'Apps y fuentes'),
  h('div',{className:'grid-six'},apps.map(([name,key,color])=>{
   const src=window.UNIFIEDTV_WORDMARKS[key];
   const mark=src ? h('span',{className:'app-mark','data-brand':key,style:{maskImage:'url('+src+')'}}) : key;
   return h('button',{className:'app-card',key:name,title:name,onClick:()=>setModal('app:'+name)},
    h('div',{className:'app-logo',style:{'--app-color':color}},mark,h('span',{className:'app-label'},name)));
  })),
  h('button',{className:'link-row',onClick:()=>setPage('settings','platforms')},
    h(Icon,{name:'settings',size:38}),'Gestionar fuentes de streaming'));
}
function palette(accent){
 if(!accent || accent===DEFAULT_ACCENT)return {};
 const channel=i=>parseInt(accent.slice(i,i+2),16)/255;
 const linear=c=>c<=.04045 ? c/12.92 : ((c+.055)/1.055)**2.4;
 const luma=.2126*linear(channel(1))+.7152*linear(channel(3))+.0722*linear(channel(5));
 return {'--accent':luma<.15?'color-mix(in srgb,'+accent+' 52%,white)':accent,
         '--on-marker':luma>.27?'#060b22':'white',
         '--glow':'color-mix(in srgb,var(--accent) 79%,white)',
         '--edge':'color-mix(in srgb,var(--accent) 58%,#7555fc)',
         '--ambient':'color-mix(in srgb,var(--glow) 75%,var(--edge))',
         '--bg':'color-mix(in srgb,#05091a 95.2%,'+accent+')',
         '--sel':'color-mix(in srgb,#202047 82%,var(--accent))'};
}
function Poster({item,index=0,watch=false,onDetails}){return h('button',{className:'poster',type:'button',title:item.name,onClick:()=>onDetails(item),onContextMenu:e=>{e.preventDefault();onDetails(item)},onKeyDown:e=>{if(e.key==='i'||e.key==='I'){e.preventDefault();onDetails(item)}}},
 h('div',{className:'poster-visual'},h('div',{className:'poster-art',style:{'--art1':item.bg,'--art2':item.glow}},h('div',{className:'poster-text'},item.name)),h('div',{className:'poster-rating'},'★ ',item.rating),watch?h('div',{className:'watch-progress'},h('i',{style:{width:(27+index*8%61)+'%'}})):null,h('div',{className:'poster-caption'},h('div',{className:'poster-name'},item.name),h('div',{className:'poster-provider'},item.brand),!watch&&h('div',{className:'poster-facts'},item.kind,' · ',item.yr))));}
function Shelf({name,offset=0,onDetails}){return h('section',{className:'shelf'},h('h2',{className:'shelf-header'},name),h('div',{className:'cards'},Array.from({length:6},(_,i)=>h(Poster,{key:i,item:TITLES[(i+offset)%TITLES.length],index:i,onDetails}))));}
class Hero extends React.Component {
 constructor(props){super(props);this.state={index:0};}
 render(){
 const {page,onDetails}=this.props;
 const {index}=this.state;
 const setIndex=index=>this.setState({index});
 const titles=TITLES.filter(t=>t.kind===(page==='series'?'Serie':'Película')).slice(0,4);
 const item=titles[index];
 function navigate(e){
  const [watch,info]=e.currentTarget.querySelectorAll('button');
  if(e.key==='ArrowRight'){
   if(e.target===watch)info.focus();
   else {setIndex((index+1)%titles.length);watch.focus();}
  }else if(e.key==='ArrowLeft'){
   if(e.target===info)watch.focus();
   else if(index){setIndex(index-1);info.focus();}
   else document.querySelector('.nav-entry.active').focus();
  }else if(e.key==='ArrowDown')document.querySelector('.poster').focus();
  else return;
  e.preventDefault();
 }
 return h('div',{className:'hero'},
  h('div',{className:'hero-art'},h('div',{className:'hero-orbit'})),
  h('div',{className:'hero-copy'},
   h('div',{className:'hero-kicker'},'DESTACADO'),
   h('div',{className:'hero-title'},item.name),
   h('div',{className:'hero-meta'},h('span',{className:'hero-rating'},'★ '+item.rating),h('span',null,item.yr),h('span',null,item.kind)),
   h('div',{className:'hero-desc'},'Una aventura que cambia las reglas del universo conocido. Descubre la historia en tus plataformas de streaming.'),
   h('div',{className:'hero-actions',onKeyDown:navigate},
    h('button',{className:'hero-button primary',onClick:()=>onDetails(item)},'Ver ahora'),
    h('button',{className:'hero-button',onClick:()=>onDetails(item)},'Más información'))),
  h('div',{className:'hero-dots'},titles.map((_,i)=>h('i',{key:i,className:i===index?'current':''}))));
 }
}
function CatPage({page,mode,onDetails}){const cats=['Destacados','Más vistos','Novedades','Populares','Mejor valorados'];return h('div',{className:'frag'},h(Hero,{key:page,page,onDetails}),page==='home'?h('div',{className:'shelves'},h(Shelf,{name:'Seguir viendo',offset:6,onDetails})):null,mode==='columns'?h('div',{className:'columns-catalog'},cats.map((name,i)=>h('div',{className:'category-column',key:name},h('h2',{className:'shelf-header'},name),h('div',{className:'cards'},Array.from({length:4},(_,j)=>h(Poster,{item:TITLES[(i*2+j)%TITLES.length],key:j,onDetails})))))):h('div',{className:'shelves'},cats.map((name,i)=>h(Shelf,{name,key:name,offset:i*2,onDetails}))))}
function PageHeader({title,subtitle}){return h('header',{className:'page-head'},h('div',{className:'page-subtitle'},subtitle),h('h1',{className:'page-title'},title));}
function MainContent({page,mode,setPage,setModal}){const details=item=>setModal('details:'+item.name);switch(page){
case'home':case'movies':case'series':return h(CatPage,{page,mode,onDetails:details});
case'watch':return h('div',{className:'frag'},h(PageHeader,{title:'Seguir viendo',subtitle:'Todos los títulos compartidos con Android TV'}),h('div',{className:'page-content watch-grid'},h('div',{className:'grid-six'},TITLES.concat(TITLES.slice(0,6)).map((item,i)=>h(Poster,{key:i,item,index:i,watch:true,onDetails:details})))));
case'search':return h('div',{className:'frag'},h(PageHeader,{title:'Buscar',subtitle:'Películas y series'}),h('div',{className:'page-content'},h('div',{className:'search-form'},h('input',{type:'search',className:'search-input',placeholder:'Escribe un título','aria-label':'Escribe un título',id:'search-text'}),h('button',{className:'search-btn',onClick:()=>{let txt=document.querySelector('#search-text').value.trim();document.getElementById('search-result').textContent=txt?'Resultados de demostración para «'+txt+'»':'Introduce un título para buscar';}},'Buscar')),h('p',{id:'search-result',className:'info-muted'},'Prueba la búsqueda con el mando del televisor.'),h(Shelf,{name:'Películas sugeridas',offset:0,onDetails:details}),h(Shelf,{name:'Series sugeridas',offset:3,onDetails:details})));
case'apps':return h(Apps,{setPage,setModal});
case'live':return h('div',{className:'frag'},h(PageHeader,{title:'Entradas de TV',subtitle:'Sintonizador y entradas de la TV'}),h('div',{className:'page-content'},h('div',{className:'simple-empty'},h(Icon,{name:'tv',size:47,color:'#888892'}),h('div',{className:'no-title'},'Entradas de TV'),h('p',{className:'no-explain'},'El acceso a canales y fuentes se realiza a través de las entradas del televisor.'),h('button',{className:'link-row',onClick:()=>setModal('inputs')},h(Icon,{name:'tv',size:18}),'　 Ver entradas disponibles'))));
default:return null;
}}
function SetRow({name,value,checked,onClick,detail,status}){return h('div',{className:'frag'},h('button',{type:'button',className:'setting-row',onClick:onClick||(()=>{})},h('span',null,name),h('span',{className:'spacer'}),checked!==undefined?h('span',{className:'toggle-pill'+(checked?' on':'')},null):h('span',{className:status?'status'+(status==='Pendiente'?' warn':''):'subvalue'},value||'›')),detail?h('div',{className:'setting-detail'},detail):null);}
function SettingsContent({section,setModal,flags,setFlags}){
const toggle=(name,initial=true,detail)=>h(SetRow,{name,checked:flags[name]??initial,detail,onClick:()=>setFlags(p=>({...p,[name]:!(p[name]??initial)}))});
const action=(name,value,modal,detail)=>h(SetRow,{name,value,detail,onClick:()=>modal&&setModal(modal)});
const desc=t=>h('div',{className:'settings-description'},t);
const group=t=>h('h3',{className:'settings-group'},t);
let blocks=[];
switch(section){
case'appearance':{
 const current=flags.accent||DEFAULT_ACCENT;
 const setAccent=accent=>setFlags(previous=>({...previous,accent}));
 const colors=[['Rojo',DEFAULT_ACCENT],['Ámbar','#ff9b45'],['Verde','#26bc91'],['Azul','#468dff'],['Violeta','#b472f1']];
 blocks=[desc('Color de acento'),h('div',{className:'swatches'},colors.map(([name,color])=>
  h('button',{className:'swatch'+(current===color?' selected':''),key:name,onClick:()=>setAccent(color)},
    h('i',{className:'disc',style:{background:color}}),name))),
  h('label',{className:'setting-row'},'Color personalizado',h('span',{className:'spacer'}),current.toUpperCase(),
    h('input',{type:'color',value:current,onChange:e=>setAccent(e.target.value)})),
  h(SetRow,{name:'Restablecer el color',onClick:()=>setAccent(DEFAULT_ACCENT)}),
  group('CARÁTULAS'),toggle('Mostrar plataforma bajo el título del catálogo',true),toggle('Mostrar puntuación TMDB (★)',true)];
 break;
}
case'catalog':blocks=[desc('Elige qué se muestra al abrir UnifiedTV y conecta el catálogo de películas y series.'),action('Configurar TMDB desde el móvil','','qr'),action('Introducir clave de TMDB con el mando','','key'),action('Región de disponibilidad','España','region'),group('DISTRIBUCIÓN'),desc('Filas horizontales (predeterminado) o secciones en columnas, cada categoría con dos subcolumnas de pósteres 2:3.'),toggle('Categorías en columnas · 2 pósteres por fila',false),toggle('Incluir servicios gratuitos y con anuncios',true),desc('La clave personal v3 de TMDB se guarda únicamente en esta TV.')];break;
case'platforms':blocks=[desc('Servicios disponibles según TMDB en tu región. Solo aparecen al abrir un título cuando existe disponibilidad confirmada.'),action('Permitir enlaces de fichas de Android TV','','permission'),group('PLATAFORMAS DISPONIBLES'),...['Netflix','Prime Video','Disney+','HBO Max','Apple TV+','SkyShowtime','Movistar Plus+','Atresplayer'].map(name=>toggle(name+' · Instalada',true)),group('REPRODUCTORES'),desc('Nuvio y Stremio pueden abrir fichas. Otras aplicaciones pueden requerir buscar manualmente.'),...['Nuvio','Stremio','Kodi','Plex','Jellyfin','Emby'].map(name=>toggle(name+' · Instalada',true)),action('Elegir otras apps instaladas para reproducir','','otherapps')];break;
case'watch':blocks=[desc('Solo se muestran los títulos que las aplicaciones comparten con Android TV Watch Next.'),toggle('Activar Seguir viendo unificado',true),toggle('Mostrar Seguir viendo en Inicio',true),action('Progreso mínimo','5 % o 5 min','minimum'),toggle('Incluir siguiente episodio',true),toggle('Consultar canales de progreso (Stremio y Nuvio)',true),toggle('Ocultar títulos completados (95 % o más)',true),toggle('Incluir otras apps que compartan Watch Next',false),action('Antigüedad máxima','90 días','age'),group('FUENTES DE SEGUIR VIENDO'),...['Netflix','Prime Video','Disney+','HBO Max','Stremio','Nuvio'].map(name=>toggle(name+' · Instalada',true))];break;
case'updates':blocks=[desc('Las actualizaciones se obtienen de GitHub y se comprueban antes de instalarse. Nunca se descargan ni instalan sin tu confirmación.'),toggle('Comprobar nuevas versiones automáticamente',true),action('Buscar actualización ahora','','checkupdate'),action('Permitir instalar APK desde UnifiedTV','','apk'),desc('Instalación desde UnifiedTV: requiere autorización de Android TV.')];break;
case'permissions':blocks=[desc('Configura lo que necesita UnifiedTV y comprueba qué funciones están listas. Android TV decide qué permisos están disponibles; ninguna autorización se concede automáticamente.'),group('CATÁLOGO Y REPRODUCCIÓN'),action('Clave de TMDB','Pendiente','qr','Necesaria para descubrir películas, series y puntuaciones. Se puede introducir por QR.'),action('Conexión a Internet','Red detectada','network','Necesaria para TMDB y actualizaciones.'),action('Leer canales de Android TV / Seguir viendo','Sin autorizar','permission','No permite leer el historial privado de Netflix u otras apps.'),action('Instalar actualizaciones APK','Sin autorizar','apk','Necesario solo para instalar una actualización tras confirmarla.'),group('INICIO Y MANDO (OPCIONAL)'),action('UnifiedTV como pantalla de inicio','Seleccionado','recover'),action('Accesibilidad · teclas Home especiales','Desactivado','access'),action('Accesibilidad · botón Entradas/HDMI','Desactivado','access'),group('COMPATIBILIDAD AVANZADA (OPCIONAL)'),action('Reactivación tras cierres del fabricante','Desactivada','access'),action('Ajustes seguros de Android (ADB)','No concedido','access'),group('SOLUCIÓN DE PROBLEMAS'),action('Permisos e información de UnifiedTV en Android','','permission'),action('Actualizar diagnóstico','','refresh')];break;
case'recovery':blocks=[desc('Permite volver a la pantalla de inicio original del televisor. Selecciona su launcher en los ajustes de Android TV.'),action('Recuperar launcher original / Cambiar Home','','recover'),desc('Si Android TV no ofrece el selector de Home, se mostrarán las preferencias de aplicaciones predeterminadas o ajustes del sistema.')];break;
case'about':blocks=[desc('UnifiedTV combina resultados de TMDB con la disponibilidad de JustWatch. No puede comprobar suscripciones, ni garantiza que una plataforma abra la ficha exacta.'),desc('No accede al historial privado de tus aplicaciones.'),group('APLICACIÓN'),action('Versión','Previsualización local'),action('Licencias y código fuente','','about')];break;
}
return h('div',{className:'frag'},h('h1',{className:'settings-h1'},SETTINGS.find(x=>x[0]===section)?.[1]||'Ajustes'),...blocks.map((n,i)=>React.isValidElement(n)?React.cloneElement(n,{key:i}):n));}
function Settings({section,setSection,setPage,setModal,flags,setFlags}){return h('div',{className:'settings-shell'},h('aside',{className:'settings-sidebar'},h('h1',{className:'settings-title'},'Ajustes'),...SETTINGS.map(([id,label,ico])=>h('button',{className:'settings-nav-row'+(section===id?' selected':''),key:id,onClick:()=>setSection(id)},h(Icon,{name:ico,size:20}),label)),h('button',{className:'settings-nav-row',onClick:()=>setPage('home')},h(Icon,{name:'back',size:20}),'Volver')),h('main',{className:'settings-content',key:section},h(SettingsContent,{section,setModal,flags,setFlags})),h('div',{className:'audit-note'},'SIMULACIÓN DE REVISIÓN • NO ES UNA APK'))}
function Modal({kind,close}){if(!kind)return null;let title='Confirmación',desc='Este control abre una acción del sistema Android TV, no disponible en la previsualización del navegador.';if(kind==='qr'){title='Conectar TMDB con el móvil';desc='Escanea el código QR desde tu móvil, introduce tu clave de TMDB y confirma en el televisor.'}if(kind==='recover'){title='Recuperar inicio original';desc='Se abriría el selector de aplicación Home de Android TV. UnifiedTV permanecería instalada.'}if(kind.startsWith('details:')){title=kind.slice(8);desc='Ficha completa del título con sinopsis, reparto, géneros, temporadas y disponibilidad por plataforma.'}if(kind.startsWith('app:')){title=kind.slice(4);desc='El botón abriría esta aplicación instalada en Android TV.'}
return h('div',{className:'dialog-backdrop',onClick:close},h('div',{className:'dialog',role:'dialog','aria-modal':true,'aria-label':title,onClick:e=>e.stopPropagation()},h('div',{className:'dialog-title'},title),h('p',{className:'dialog-desc'},desc),kind==='qr'?h('div',{className:'qr-demo'},'QR DEMO'):null,h('div',{className:'dialog-actions'},h('button',{onClick:close},'Cancelar'),h('button',{className:'primary',onClick:close},'Aceptar'))));}
class App extends React.Component {
 constructor(props){super(props);const q=params;this.state={page:q.get('page')||'home',section:q.get('section')||'appearance',mode:q.get('mode')||'rows',modal:q.get('dialog')||null,flags:{accent:/^#[a-f0-9]{6}$/i.test(q.get('accent'))?q.get('accent').toLowerCase():DEFAULT_ACCENT},expanded:q.get('nav')==='expanded'};this.onKey=this.onKey.bind(this);}
 componentDidMount(){window.addEventListener('keydown',this.onKey);}
 componentWillUnmount(){window.removeEventListener('keydown',this.onKey);}
 onKey(e){
  if(!this.state.modal && e.key==='ArrowRight' && e.target.matches('.nav-entry.active')){
   const entry=document.querySelector('.hero-button,.app-card');
   if(entry){e.preventDefault();entry.focus();}
  }
  if(e.key==='Escape'||e.key==='Backspace'){this.setState(s=>({modal:null,page:s.modal?s.page:s.page==='settings'?'home':'home'}));}if(e.key==='F2')this.setState(s=>({expanded:!s.expanded}));}
 render(){const {page,section,mode,modal,flags,expanded}=this.state;
  const setPage=(page,section='appearance')=>this.setState({page,section});
  const setSection=s=>this.setState({section:s});
  const setModal=m=>this.setState({modal:m});
  const setFlags=fn=>this.setState(s=>({flags:typeof fn==='function'?fn(s.flags):fn}));
  const style=palette(flags.accent);
  if(page==='settings')return h('div',{className:'frag',style},h(Settings,{section,setSection,setPage,setModal,flags,setFlags}),h(Modal,{kind:modal,close:()=>setModal(null)}));
  return h('div',{className:'frag',style},h('div',{className:'main-shell'},h('nav',{className:'main-nav'+(expanded?' expanded':''),'aria-label':'Navegación'},h('div',{className:'nav-brand'},h('span',{className:'brand-icon'},h(Icon,{name:'play',size:38})),h('span',{className:'brand-word'},'UnifiedTV')),...NAV.map(([id,label,icon])=>h('button',{key:id,className:'nav-entry'+(page===id?' active':''),title:label,'aria-label':label,onClick:()=>{setPage(id);this.setState({expanded:false})}},h(Icon,{name:icon,size:32}),h('span',{className:'nav-name'},label))),h('button',{className:'nav-entry nav-footer',title:'Ajustes','aria-label':'Ajustes',onClick:()=>setPage('settings')},h(Icon,{name:'settings',size:32}),h('span',{className:'nav-name'},'Ajustes'))),h('main',{className:'main-viewport',key:page},h(MainContent,{page,mode,setPage,setModal}))),h('div',{className:'audit-note'},'SIMULACIÓN DE REVISIÓN • NO ES UNA APK'),h(Modal,{kind:modal,close:()=>setModal(null)}));
 }
}
ReactDOM.render(h(App),document.getElementById('root'));

// The web laboratory models Android dp density; it is never shipped in the APK.
function resizePreviewStage(){
 const scale=window.innerWidth/1920;
 document.documentElement.style.setProperty('--preview-scale',scale);
 document.getElementById('root').style.height=(window.innerHeight/scale)+'px';
}
resizePreviewStage();
window.addEventListener('resize',resizePreviewStage);
