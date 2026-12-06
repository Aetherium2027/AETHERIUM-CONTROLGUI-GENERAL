# AETHERIUM UI Protocol v1

## Responsabilidades
- CONTROLGUI-GENERAL (Paper): autoridad del servidor. Valida permisos, desbloqueos, requisitos, datos y acciones.
- IMAGENES (Fabric client): navegación, pantallas completas, botones, fichas y presentación.
- PACK (Fabric client): primitivas de dibujo, temas, escalado y adaptadores visuales.

## Reglas obligatorias
1. El cliente nunca decide permisos, precios, niveles, estadísticas ni desbloqueos.
2. Toda acción de juego debe validarse en el servidor antes de ejecutarse.
3. Los menús son pantallas gráficas propias, no inventarios de casillas.
4. Si falta un recurso visual o falla un adaptador, la interfaz debe conservar navegación y permitir volver/cerrar.
5. Los datos de ficha que afecten al juego deben venir del servidor; el cliente solo puede mostrar contenido decorativo local.

## IDs estables
- `aetherium:player/main`
- `aetherium:player/races`
- `aetherium:player/classes`
- `aetherium:player/skills`
- `aetherium:architect/main`
- `aetherium:profile/race/elf`
- `aetherium:profile/class/swordsman`

## Mensajes lógicos previstos
- `menu.open`: abrir una pantalla por ID.
- `menu.data`: enviar título, secciones, opciones y estado visual.
- `menu.action`: solicitud de acción del cliente.
- `menu.result`: resultado validado por el servidor.
- `profile.request` / `profile.data`: solicitar y recibir ficha de raza, clase o habilidad.

## Canal Paper → Fabric implementado en 0.1.1
- Canal: `aetherium:ui`.
- Payload: un byte de acción.
- `1`: abrir `aetherium:player/main`.
- `2`: abrir `aetherium:architect/main`.
- CONTROLGUI registra el canal saliente y solo envía la acción 2 después de validar `aetherium.architect`.
- GUI-MOD registra el tipo de payload S2C y enruta la solicitud en el hilo del cliente.
- El canal solo solicita abrir una pantalla; nunca concede permisos ni ejecuta acciones de juego.

## UI inicial 0.1.0
- IMAGENES: pantalla de ancho y alto completos, navegación lateral, panel principal, panel de perfil, catálogos de razas/clases/habilidades, selección visual y atajo A+E.
- PACK: primitivas reutilizables para paneles y botones personalizados.
- CONTROLGUI-GENERAL: comandos, permisos y canal de apertura remota `aetherium:ui`.
- GUI-MOD: registro de pantallas, navegación de respaldo, atajo A+E y receptor del canal Paper → Fabric.
