# AETHERIUM UI Protocol v2

## Responsabilidades
- CONTROLGUI-GENERAL (Paper): autoridad de permisos, catálogos y acciones de juego.
- IMAGENES (Fabric): menús de pantalla completa, fichas y arte.
- PACK (Fabric): primitivas visuales compartidas.
- GUI-MOD (Fabric): rutas de pantallas y puente de apertura Paper → cliente.

## Seguridad
El cliente nunca decide permisos, precios, niveles, estadísticas, desbloqueos ni resultados. Toda acción de juego se valida en Paper y en el módulo propietario. Los datos ausentes permanecen vacíos; no se inventan fichas.

## IDs estables
- `aetherium:player/main`
- `aetherium:player/races`
- `aetherium:player/classes`
- `aetherium:player/skills`
- `aetherium:architect/main`

## Canales
### `aetherium:ui` (Paper → Fabric)
- Un byte `1`: abrir Nexus del jugador.
- Un byte `2`: abrir Centro de Control del Arquitecto.
- Paper comprueba el permiso `aetherium.architect` antes de enviar la acción 2.

### `aetherium:data` (bidireccional)
- Texto Minecraft String: VarInt con longitud en bytes + UTF-8.
- Cliente → Paper: `catalog.request:<category>:<offset>`; categorías: `races`, `classes`, `skills`.
- Paper → cliente: JSON `catalog.page` con `category`, `offset`, `total`, `done`, `items`; máximo cuatro fichas por página.
- Cliente → Paper: `catalog.select:<category>:<id>`.
- Paper → cliente: JSON `catalog.result` con `accepted` y `message`.
- Cliente → Paper: `skillbar.cast:<slot>`; el espacio debe ser un único dígito del 1 al 8.

## Integración de progresión
- CONTROLGUI registra el provider de razas/clases y usa el servicio de personajes de Aetherium Core API para validar y persistir.
- Para habilidades, CONTROLGUI localiza el servicio público de Skill-Forge y equipa la habilidad en el primer espacio disponible.
- Para lanzar, CONTROLGUI enruta `skillbar.cast:<slot>` al comando `/skillbar cast <slot>` de Skill-Forge. Skill-Forge conserva las comprobaciones de clase, requisitos, coste, enfriamiento y ejecución.
- Si falta un plugin/servicio, el ID no existe o la operación falla, se rechaza; nunca se informa éxito anticipadamente.

## Catálogo
Paper lee `plugins/AetheriumControlGUI/catalog.yml`. Cada ficha puede incluir `name`, `description`, `lore`, `image`, `attributes`, `advantages`, `disadvantages`, `abilities`, `requirements` y `evolutions`.

## Arte
- Fondos heredados: 100% de opacidad.
- Retratos: 95–100% de opacidad; transparencia solo fuera de la silueta.
- Las imágenes son presentación, no desbloquean contenido ni alteran estadísticas.
