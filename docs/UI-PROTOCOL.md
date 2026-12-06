# AETHERIUM UI Protocol v1

IDs estables iniciales:
- `aetherium:player/home`
- `aetherium:architect/home`
- `aetherium:player/races`
- `aetherium:player/classes`
- `aetherium:player/skills`

Flujo: inicio → categoría → subcategoría → ficha → acción. El servidor es autoritativo; permisos, requisitos y selecciones se validan en cada solicitud. Los IDs desconocidos se rechazan de forma segura. Los mods opcionales no deben impedir el acceso al servidor.

Las fichas incluyen ID, nombre, descripción, lore, requisitos, estadísticas autorizadas, rutas de icono/retrato, evoluciones y acciones disponibles. El panel del Arquitecto requiere permiso comprobado por el servidor.
