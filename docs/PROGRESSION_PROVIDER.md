# Progression provider integration

CONTROLGUI-GENERAL exposes the public API:

`com.aetherium.controlgui.api.AetheriumProgressionProvider`

A progression plugin should compile against the CONTROLGUI-GENERAL JAR as a compile-only dependency and register its provider during `onEnable()`:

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
2. Re-check the player's current state, permissions, requirements, cooldowns and any exclusivity rules on the Paper server.
3. Call the real progression module's API to apply the selection.
4. Persist the result using that module's persistence layer before returning.
5. Return `SelectionResult.accepted(message)` only after the operation and persistence succeed. Return `rejected(message)` for every failure.

Example structure (the progression calls are intentionally placeholders; replace them with the owning module's real API):

```java
public final class MyProgressionProvider implements AetheriumProgressionProvider {
    private final MyProgressionService progression;

    public MyProgressionProvider(MyProgressionService progression) {
        this.progression = progression;
    }

    @Override
    public boolean supports(Category category) {
        return category == Category.RACE || category == Category.CLASS;
    }

    @Override
    public SelectionResult select(Player player, Category category, String id) {
        // Validate and persist through the real progression service.
        // Do not return accepted until the service confirms persistence.
        return progression.applyAndSave(player, category, id)
            ? SelectionResult.accepted("Elección guardada.")
            : SelectionResult.rejected("No cumples los requisitos o no se pudo guardar.");
    }
}
```

CONTROLGUI-GENERAL discovers all registered providers and routes each category to the first provider that declares support. Do not register multiple providers for the same category unless their service priorities are intentionally configured.

## Current integration status

The SPI and routing are implemented in CONTROLGUI-GENERAL 0.3.2. Concrete providers for the existing AETHERIUM race, class and Skill-Forge gameplay modules are not yet present in this repository. Until those modules register providers, selection requests are safely rejected and no false success is shown.
