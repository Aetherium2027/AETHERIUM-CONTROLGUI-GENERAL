# Progression provider integration

CONTROLGUI-GENERAL exposes the public API:

`com.aetherium.controlgui.api.AetheriumProgressionProvider`

A progression plugin may compile against the CONTROLGUI-GENERAL JAR as a compile-only dependency and register its provider during `onEnable()`:

```java
getServer().getServicesManager().register(
    AetheriumProgressionProvider.class,
    new MyProgressionProvider(/* your progression service */),
    this,
    ServicePriority.Normal
);
```

The provider implementation must:

1. Return `true` from `supports(category)` only for categories it owns.
2. Re-check the player's current state, permissions, requirements, cooldowns and exclusivity rules on the Paper server.
3. Call the real progression module's API to apply the selection.
4. Persist the result using that module's persistence layer before returning.
5. Return `SelectionResult.accepted(message)` only after the operation and persistence succeed. Return `rejected(message)` for every failure.

## Built-in Core API provider (0.3.4)

CONTROLGUI registers `CoreCharacterProgressionProvider` as a Bukkit service. It connects:

- `races` → Core API character field `race`
- `classes` → Core API character field `class`

The provider requires Core API 1.2.1 or newer, locates the `AetheriumApi` service exposed by `AetheriumCoreAPI` and calls `characterField(UUID, field)` and `setCharacterField(UUID, field, value)`. This is intentionally reflective so CONTROLGUI can still load when Core API is not installed. `AetheriumCoreAPI` is declared as a soft dependency.

The first choice is accepted only when Core API 1.2.1+ confirms the field was saved through its atomic file-write path. Changing an existing choice requires `aetherium.character.reselect`. Core API itself validates the allowed race/class IDs and persists the character record.

## Skill selection

Skill selection remains safely unavailable. Skill-Forge currently exposes skill/ability catalogs and execution systems, but its inspected public API does not expose a method to assign and persist a player's selected skill. CONTROLGUI must not report a skill as selected until Skill-Forge adds that server-side contract.

## Custom providers

The provider implementation must:
1. Return `true` from `supports(category)` only for categories it owns.
2. Re-check player state, permissions, requirements and exclusivity on the server.
3. Persist through the owning module's real API before returning success.

CONTROLGUI discovers registered providers and routes each category to a provider that declares support. Avoid registering multiple providers for the same category unless service priorities are intentionally configured.

## Current integration status

- Race: connected to Core API persistence.
- Class: connected to Core API persistence.
- Skill: pending a public Skill-Forge selection/persistence API.
- A successful GitHub Actions build confirms compilation and artifact packaging, not an in-game server test.


## Skill-Forge loadout provider (0.3.5)

The built-in provider also supports `SKILL`. It resolves the public `AetheriumSkillLoadoutApi` service from `AetheriumSkillForge` and calls `equipFirstAvailable(player, entryId)`. Skill-Forge validates the active catalog, class/evolution access and persistent write, then equips the selection in the first free slot (1–8). A duplicate, incompatible skill, full bar, missing service or failed save returns a rejected `catalog.result`. CONTROLGUI never treats a request as successful before Skill-Forge confirms persistence.


## Client skill hotkeys (0.3.6)

The client may send `skillbar.cast:<slot>` over the existing `aetherium:data` channel, where slot is exactly one digit from 1 to 8. CONTROLGUI routes it to `/skillbar cast <slot>` only while Skill-Forge is enabled. Skill-Forge then revalidates the saved slot and executes the original server-side command; client messages cannot supply a skill ID or bypass costs, cooldowns, class checks or target protections.
