## Novedades de Paper Boat V1.2

Pulsa **Play** para elegir entre el juego original y cuatro campañas experimentales. El APK incluye los parches. Necesitas tu propia ROM de Paper Mario para Nintendo 64, versión USA. Importa la ROM una vez y elige una campaña. La primera vez, la aplicación prepara los datos en el dispositivo.

![Play — Campaigns](images/android-campaigns.png)

| Campaña / Campaign | Versión / Version | Parche / Patch |
| --- | --- | --- |
| Paper Mario 64 | USA | Original |
| [Master Quest](https://github.com/Brotenko/PMMasterQuest) | 1.5.1.1 | Star Rod .mod |
| [Master Quest Jr.](https://github.com/Brotenko/PMMasterQuest) | 1.5.1.2 | Star Rod .mod |
| [Dark Star Edition](https://starhaven.dev/starhaven.dev/paper-mario-dark-star-edition/versions) | 1.5.3h5 | BPS |
| [Pro Mode](https://starhaven.dev/starhaven.dev/paper-mario-pro-mode/versions) | 0.1.6 | BPS |

### Menú y partidas
- El nuevo selector usa el escenario de Options, botones de papel, iconos, sonidos y el cursor de mano. La marca verde indica la campaña seleccionada. La franja inferior muestra la versión de cada parche.
- Toca una campaña o usa la cruceta y A para elegir. Pulsa B para volver. También puedes seleccionar campañas en **Options → System → Mods → Campaigns**.
- Cada campaña usa su propia carpeta de partidas. El juego original conserva su ubicación habitual. El gestor de partidas usa la carpeta de la campaña seleccionada.
- Si vuelves al menú desde una sesión de VR pausada, puedes reanudarla. Para cambiar de campaña, guarda primero y vuelve al menú principal desde la pausa.

### Mods y herramientas
- Importación de archivos Star Rod `.mod` desde Mods y conversión local a `.o2r`. Se mantienen los mods en carpetas, ZIP y O2R.
- El lector BPS verifica el parche, la ROM de origen y el resultado para Dark Star Edition y Pro Mode. La importación manual de archivos BPS externos no está habilitada.
- El conversor del dispositivo procesa los datos compatibles de enemigos, objetos, movimientos, mensajes, fondos, colisiones, sprites y pantalla de título.
- El motor añade manifiestos `mod.json`, registros de mapas y batallas, eventos EVT y scripts Lua 5.4. El código fuente incluye el conversor de PC `sr2paperboat`, con interfaz gráfica, línea de comandos y herramientas de análisis.
- Se conserva el soporte OpenXR de V1.1, junto con los controles, las opciones gráficas, las traducciones y las texturas HD del APK anterior.

**Compatibilidad y pruebas.** Android ARM64. El paquete y la firma coinciden con V1.1. Haz una copia de tus partidas antes de actualizar. En Android se probaron el selector, la navegación y el acceso al importador de ROM. La conversión es parcial y no se han verificado partidas completas. Algunos mapas, combates, eventos y mecánicas pueden faltar o funcionar de otra forma. La opción de estadísticas MQ Jr. de V1.1 sigue siendo independiente de la campaña.

---

## What's new in Paper Boat V1.2

Choose **Play** to start the original game or one of the four experimental campaigns listed above. The APK includes the patches. Supply your own USA Paper Mario 64 ROM once. The app prepares each campaign on your device the first time you select it.

### Menu and saves
- The campaign screen uses the Options stage, paper buttons, icons, menu sounds and hand cursor. A green check marks your current choice. The footer displays the patch version.
- Tap a row or use the D-pad and A to select. Press B to go back. **Options → System → Mods → Campaigns** remains available.
- Each campaign gets its own save folder. The original game keeps its existing saves. The save manager follows the selected campaign.
- A paused VR session can resume from the launcher. To switch campaigns, save first and return through the pause menu.

### Mods and tools
- Import Star Rod `.mod` files through Mods and convert them to `.o2r` on the device. Folder, ZIP and O2R support remains available.
- The BPS reader checks the patch, source ROM and output checksums for the two bundled BPS campaigns. Manual import of external BPS files is unavailable.
- On-device conversion covers supported enemy, item and move data, messages, backgrounds, collisions, sprites and title assets.
- The engine adds `mod.json` manifests, map and battle registries, EVT events and Lua 5.4 scripts. The source includes the `sr2paperboat` PC converter with a GUI, command line and audit tools.
- V1.1 OpenXR support, controls, graphics settings, translations and HD packs remain in the APK.

**Compatibility and testing.** Android ARM64. The package and signing certificate match V1.1. Back up saves before updating. The picker, navigation and ROM picker handoff were tested on Android. Conversion is partial. Full playthroughs have not been verified. Maps, battles, events and mechanics may be missing or behave differently. The V1.1 MQ Jr. stats toggle remains separate from the campaign.

### Credits / Créditos
Thanks to Harbour Masters, the PaperBoat Android and mod platform contributors, u/Sea_Attention8964 for OpenXR, the Master Quest and Master Quest Jr. team, ShadeBlade for Dark Star Edition, z64a (Clover) for Pro Mode, and the authors of the optional packs.
