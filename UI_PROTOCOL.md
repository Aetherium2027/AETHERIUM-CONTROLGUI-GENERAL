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

## UI inicial 0.1.0
- IMAGENES: pantalla de ancho y alto completos, navegación lateral, panel principal, panel de perfil, catálogos de razas/clases/habilidades, selección visual y atajo A+E.
- PACK: primitivas reutilizables para paneles y botones personalizados.
- CONTROLGUI-GENERAL: comandos y permisos iniciales; la apertura remota servidor-cliente queda pendiente de implementar con el canal de red compartido.
