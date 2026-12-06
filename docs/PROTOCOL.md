# AETHERIUM UI Protocol v2

La especificación compartida y vigente está en [docs/UI-PROTOCOL.md](docs/UI-PROTOCOL.md).

Resumen de canales:
- `aetherium:ui`: Paper envía byte 1 para abrir el menú del jugador o byte 2 para el Arquitecto, después de validar `aetherium.architect`.
- `aetherium:data`: intercambio de catálogos, resultados de selección y `skillbar.cast:<1-8>`, usando Minecraft String (VarInt + UTF-8).

CONTROLGUI mantiene la autoridad del servidor. Las razas/clases se persisten mediante Core API; las habilidades se equipan y lanzan mediante el servicio/comandos validados de Skill-Forge. Consulte la especificación completa para los formatos JSON, los límites de páginas y las reglas de seguridad.
