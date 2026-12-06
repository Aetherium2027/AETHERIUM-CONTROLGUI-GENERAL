# AETHERIUM UI Protocol v1

## Principios
- El servidor es autoritativo para permisos, estadísticas, requisitos y acciones.
- El cliente solicita acciones; el servidor valida y responde.
- IDs estables: aetherium:<area>/<id>.
- Cada mensaje declara versión y tipo.
- Datos desconocidos o incompatibles se rechazan de forma segura.

## Mensajes lógicos
- menu.open: abrir pantalla identificada.
- menu.data: categorías y datos visibles.
- menu.action: solicitud de acción con ID y contexto.
- menu.result: confirmación o rechazo con motivo.
- profile.request / profile.data: fichas de razas, clases, evoluciones y habilidades.

## IDs de ejemplo
aetherium:player/main
aetherium:player/races
aetherium:player/classes
aetherium:player/skills
aetherium:architect/main
aetherium:profile/race/elf
aetherium:profile/class/swordsman

## Seguridad
Nunca aceptar del cliente permisos, precios, niveles, estadísticas finales ni que una selección está desbloqueada. Validar jugador, permiso, contexto, tamaño y frecuencia de solicitudes.

## Compatibilidad
Los adaptadores de plugins anteriores son opcionales. El núcleo funciona sin ellos. Ante incompatibilidad, fallback seguro.