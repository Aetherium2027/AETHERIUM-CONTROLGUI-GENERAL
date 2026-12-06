# AETHERIUM UI Protocol v2

## Roles
- CONTROLGUI-GENERAL (Paper): authoritative catalog, permissions, unlocks, requirements and game actions.
- IMAGENES (Fabric client): full-screen navigation, interactive catalog cards and profile presentation.
- PACK (Fabric client): reusable visual primitives and themes.
- GUI-MOD (Fabric client): screen routing and the Paper-to-client open-menu bridge.

## Security
1. Client never decides permissions, prices, levels, stats or unlock state.
2. A client request is only a request. The Paper plugin must validate every game-changing action.
3. Missing catalog data stays empty; the client must not invent sample races, classes, skills or statistics.
4. UI artwork is presentation only and never grants an ability or unlock.
5. Menus remain custom graphical screens, not vanilla inventory-slot menus.

## Stable screen IDs
- `aetherium:player/main`
- `aetherium:player/races`
- `aetherium:player/classes`
- `aetherium:player/skills`
- `aetherium:profile/race/<id>`
- `aetherium:profile/class/<id>`
- `aetherium:profile/skill/<id>`
- `aetherium:architect/main`

## Channels
### `aetherium:ui` (Paper → Fabric, implemented)
- one byte: `1` opens player main; `2` opens Architect main.
- The server checks `aetherium.architect` before sending action 2.

### `aetherium:data` (catalog request/response)
- Client → Paper UTF-8 message: `catalog.request`.
- Paper → Client UTF-8 JSON: `{"type":"catalog.data","version":1,"categories":{"races":[],"classes":[],"skills":[]}}`.
- Profile fields: `id`, `name`, `description`, `lore`, `image`, `attributes`, `advantages`, `disadvantages`, `abilities`, `requirements`, `evolutions`.
- Paper loads data from `plugins/AetheriumControlGUI/catalog.yml`.
- Empty categories are intentional until actual race/class/skill systems register or configure their data.
- The server is the source of truth. A client selection does not unlock or equip anything.

## Catalog YAML
Use `catalog.races.<id>`, `catalog.classes.<id>`, and `catalog.skills.<id>`. Each entry can provide display fields and lists. The `image` value is a resource identifier such as `aetherium:profiles/races/elf.png`; only use a path that exists in the installed client assets.

## Art visibility
- Legacy menu backgrounds imported from the previous IMAGENES project retain their source dimensions and style manifests.
- The existing style manifests specify opacity 255/255 (100%).
- Profile art must render at alpha 0xF2–0xFF (95–100%); do not fade the character artwork. Transparent pixels are allowed only outside the subject silhouette.
