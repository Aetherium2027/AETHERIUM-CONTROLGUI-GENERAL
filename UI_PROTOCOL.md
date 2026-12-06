# AETHERIUM UI Protocol v2

## Roles
- CONTROLGUI-GENERAL (Paper): server authority for catalogue data, permissions and validated game actions.
- IMAGENES (Fabric client): full-screen navigation, interactive cards and profile presentation.
- PACK (Fabric client): reusable visual primitives and themes.
- GUI-MOD (Fabric client): screen routing and the Paper-to-client open-menu bridge.

## Security
1. The client never decides permissions, prices, levels, stats or unlock state.
2. A client request is only a request. Paper validates every game-changing action.
3. Missing catalog data stays empty; the client does not invent sample races, classes, skills or statistics.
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
### `aetherium:ui` (Paper → Fabric)
- one byte: `1` opens player main; `2` opens Architect main.
- Paper checks `aetherium.architect` before sending action 2.

### `aetherium:data` (catalogue request/response)
- Both directions use Minecraft String framing: VarInt byte length followed by UTF-8.
- Client → Paper: `catalog.request:<category>:<offset>`; valid categories are `races`, `classes`, `skills`.
- Paper → client: JSON `catalog.page` with `category`, `offset`, `total`, `done`, and `items`.
- Paper sends at most four entries per page to stay below the custom-payload size limit.
- Client requests the next page until `done=true`.
- Client → Paper: `catalog.select:<category>:<id>`.
- Paper → client: JSON `catalog.result` with the provider's `accepted` value and a user-facing message.
- CONTROLGUI looks up registered Bukkit services implementing `com.aetherium.controlgui.api.AetheriumProgressionProvider`.
- Providers declare the categories they own and must validate requirements and persist the selection before returning `SelectionResult.accepted(...)`.
- Missing providers, unknown catalogue IDs and provider exceptions are rejected. CONTROLGUI never reports success merely because an ID exists in YAML.
- Progression plugins compile against the CONTROLGUI plugin API and register their provider through Bukkit's ServicesManager. Providers should use `ServicePriority` deliberately if multiple implementations support the same category.
- The provider SPI is the integration contract; the existing Core API / Skill-Forge modules still need concrete provider implementations before gameplay selections can be applied.

## Catalogue data
- Paper reads `plugins/AetheriumControlGUI/catalog.yml`.
- Fields: `name`, `description`, `lore`, `image`, `attributes`, `advantages`, `disadvantages`, `abilities`, `requirements`, `evolutions`.
- The current YAML is a server-side snapshot seeded from the existing Aetherium Core API and Skill-Forge definitions. It is not yet a live provider connection to those plugins.
- Use `catalog.races.<id>`, `catalog.classes.<id>`, and `catalog.skills.<id>`.

## Art visibility
- Six interface backgrounds are reused from the previous IMAGENES project; they are not individual race/class/skill portraits.
- Legacy backgrounds render at 100% opacity.
- Profile art renders at alpha 0xF2–0xFF (95–100%). Transparent pixels are allowed only outside the subject silhouette.
