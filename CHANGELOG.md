## 0.3.6
- Accepts the client message `skillbar.cast:<1-8>` and dispatches the player's matching Skill-Forge slot command.
- Restricts the message to a single slot digit and only routes it while Skill-Forge is enabled.

## 0.3.5
- Routes the skills catalog selection to Skill-Forge's public loadout service.
- Successful selections are persisted in the first free one of eight slots; full, duplicate, incompatible, or failed writes are rejected.
- Keeps race/class selections connected to Core API.

## 0.3.4
- Requires Core API 1.2.1+ before accepting race/class selections, ensuring disk-persistence failure cannot be reported as success.
- Keeps selection fail-closed when Core API is missing, too old, or its service cannot be resolved.

## 0.3.3
- Registers a built-in provider that saves race and class choices through the Aetherium Core API character service.
- Enforces first-choice/reselection permission checks on the server and reports success only after Core API confirms persistence.
- Keeps skill selection safely rejected until Skill-Forge exposes a real server-side selection and persistence API.
- Adds AetheriumCoreAPI as an optional soft dependency; CONTROLGUI remains loadable without it.

## 0.3.2
- Added the public `AetheriumProgressionProvider` service interface for race, class and skill systems.
- Selection requests now call the registered server-side provider and return accepted only when that provider confirms success.
- Missing providers, invalid IDs and provider errors are rejected without claiming that gameplay progress changed.

# Changelog

## 0.3.1
- Envía fichas de razas, clases y habilidades en páginas de cuatro registros.
- Añade respuesta de validación para solicitudes de selección sin ejecutar todavía cambios de progresión.
- Enmarca las cadenas de datos con el formato Minecraft String para interoperar con Fabric.

# Changelog

## 0.1.0
- Base inicial del plugin Paper 1.21.4.
- Comandos /aetherium y /arquitecto.
- Permiso aetherium.architect.
- Workflow de compilación Java 21.
- Protocolo de UI documentado; integración de red pendiente.

## 0.1.1
- Added the server-to-client menu-open plugin message channel.
- `/aetherium` and permission-checked `/arquitecto` send distinct open requests.

## 0.2.0
- Added the bidirectional `aetherium:data` plugin-message channel.
- Added server-owned YAML catalog loading for races, classes and skills.
- Added bounded UTF-8 JSON catalog responses; empty catalogs remain empty instead of fabricating data.
- Documented profile fields and server-authoritative data rules.
