# AETHERIUM Control GUI General

Plugin Paper 1.21.4 / Java 21. Autoridad de comandos, permisos, catálogos y acciones de AETHERIUM UI 2.0.

Versión actual: `0.3.9`.

- Catálogo visual actualizado con retratos individuales para las 8 razas y 40 clases. Las imágenes se suministran mediante el mod cliente complementario `Aetherium-Visual-Assets-0.1.0.jar`.

- `/aetherium`: abre el Nexus del jugador.
- `/arquitecto`: abre el Centro de Control; requiere `aetherium.architect`.
- Publica `aetherium:ui` para abrir las rutas del cliente y `aetherium:data` para catálogos, selecciones y habilidades.
- Razas y clases se guardan a través de Core API; habilidades se equipan mediante el servicio de Skill-Forge.
- `skillbar.cast:<1-8>` enruta al comando `/skillbar cast <slot>`; Skill-Forge conserva la validación de clase, requisitos, coste, enfriamiento y ejecución. Si falta el módulo o el espacio es inválido, CONTROLGUI devuelve un error visible al cliente.
- El servidor es la autoridad: el cliente no puede confirmar selecciones ni enviar estadísticas, permisos o IDs de habilidades para saltarse validaciones.

Protocolo técnico: `docs/UI-PROTOCOL.md` y `docs/PROTOCOL.md`.
