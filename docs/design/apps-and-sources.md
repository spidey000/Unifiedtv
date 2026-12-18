# Apps y fuentes — diseño Android TV

![Apps y fuentes con el foco en la sexta tarjeta](apps-y-fuentes.png)

Captura de la interfaz nativa en un emulador Android TV a 1280 × 720.
Para comprobar las dos filas se simuló la lista de doce aplicaciones en una
compilación de prueba. La APK publicada consulta las aplicaciones instaladas
en el televisor. Las [marcas](provider-wordmarks.md) proceden de la biblioteca
incluida en UnifiedTV y los [iconos de navegación](../../launcher/ICON-LICENSE.txt)
usan los recursos del proyecto.

## Tarjetas y mando

Cada fila tiene seis tarjetas **16:9**. Las películas y las series conservan
su póster **2:3**. La cuadrícula muestra las apps que Android permite abrir,
ordenadas por nombre y sin repetir paquetes. Los recursos de marca locales
no añaden apps a esta lista.

- Cada tarjeta lleva una base de vidrio oscuro, un reflejo curvo y la marca
  centrada sobre el nombre. El lector de pantalla recibe la etiqueta completa
  aunque el texto visible termine en puntos suspensivos.
- Se usa la [marca incluida](provider-wordmarks.md) o el logo de Android. En
  su ausencia se muestra el icono y, si la aplicación carece de icono propio,
  se intenta cargar su banner. Todos conservan su proporción original.
- → desde la barra lateral entra en la primera app, incluso si Android aún
  está preparando la lista. ← desde la primera columna vuelve a la barra.
  ↑ y ↓ recorren las filas y desplazan la vista verticalmente. OK abre la app.
- Al bajar desde la última fila se llega a **Gestionar fuentes de streaming**.
  ↑ devuelve el foco a la tarjeta de origen. Si no hay apps, la barra da
  acceso directo a esta acción, que abre **Ajustes → Plataformas**.

## Apariencia

**Ajustes → Apariencia** permite elegir un color o introducir seis dígitos
hexadecimales, con o sin `#`. Puedes ver el color junto al código antes de guardarlo.
El fondo azul noche, la barra lateral, el halo y las superficies del
catálogo, los ajustes y la vinculación con el móvil comparten `AmbientPalette`.
El borde blanco indica el foco del mando incluso con un acento muy oscuro.
Las marcas conservan sus colores y las estrellas de TMDB siguen en dorado.

`AmbientScreen` dibuja la luz de la pantalla y un único halo que sigue al
control enfocado al desplazar la lista. La ampliación de las apps llega al
4,5 % en 180 ms. Si Android desactiva las animaciones, se mantiene el borde
y la luz cambia de posición de inmediato, sin ampliar la tarjeta. Los recursos
visibles y cercanos se cargan fuera del hilo principal.

## Carga de cuadrículas

Apps y fuentes y Seguir viendo crean cuatro filas (hasta 24 tarjetas) al
entrar. Los bloques siguientes se montan al acercarse con el mando o el
desplazamiento táctil. Las filas visitadas se conservan hasta salir de la
pantalla para poder volver al mismo control. En Apps y fuentes, la gestión
de fuentes aparece tras el último bloque. El patrón de carga por bloques
sigue el ejemplo de la [cuadrícula de Jellyfin](https://github.com/jellyfin/jellyfin-androidtv/pull/903).

El archivo `launcher/app/src/main/baseline-prof.txt` recoge rutas de arranque,
entrada a la biblioteca, foco y dibujo. R8 adapta las reglas a la APK de
lanzamiento. AndroidX ProfileInstaller instala el perfil tras el primer
inicio, también en instalaciones desde la APK. ART decide cuándo compilar
los métodos perfilados.

## Validación

`UnifiedCatalogLayoutTest` comprueba las proporciones y el espacio para el
foco. `AmbientPaletteTest` verifica el formato del acento y el contraste.
`tools/validation/capture_android_tv.py` comprueba la navegación con mando
y el cambio de color en un emulador Android TV. El laboratorio web permite
revisar también listas largas y movimiento reducido con datos de ejemplo.

## Referencias consultadas

- [Android TV — banner de aplicación 16:9](https://developer.android.com/design/ui/tv/guides/system/tv-app-icon-guidelines): proporciones de la tarjeta y el recurso de la aplicación.
- [Android TV — focus system](https://developer.android.com/design/ui/tv/guides/styles/focus-system): distinguir con claridad estado normal y enfocado, conservar targets predecibles.
- [Android TV — navegación](https://developer.android.com/training/tv/get-started/navigation): desplazamiento DPAD y orden de foco bidimensional.
- [Norigin Spatial Navigation](https://github.com/NoriginMedia/Norigin-Spatial-Navigation): referencia open source establecida para navegación espacial en HTML/React Smart TV; adaptar su enfoque de cuadrículas navegables, sin importar React a la app nativa.
- [NOIR TV UI](https://github.com/zhengge6/noir-tv-ui): ejemplos web/HTML de UI cinematográfica, vidrio oscuro y foco; tomar la jerarquía y el control del foco como inspiración, no copiar assets.
- [tv-ui](https://github.com/jposn3r/tv-ui): ejemplo web de diseño para mando y pantallas de TV con TMDB; útil para comprobar el tratamiento de distintas relaciones de aspecto.
