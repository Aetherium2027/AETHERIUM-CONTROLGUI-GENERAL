 # Changelog

## 0.3.9
- Asigna rutas de retrato a las 8 razas y 40 clases recuperadas del paquete visual 0.4.7.
- Los recursos se cargan desde el mod cliente complementario Aetherium Visual Assets 0.1.0.


## 0.3.8
- Devuelve errores de enrutamiento de habilidades al cliente si el espacio es inválido, Skill-Forge falta o el comando no pudo despacharse.
- No confirma éxitos: Skill-Forge sigue siendo responsable de los mensajes y validaciones del lanzamiento.

## 0.3.7
- Sincroniza la versión del plugin con la integración de cast de Skill-Forge.
- Documenta el mensaje `skillbar.cast:<1-8>` y mantiene el comando original de Skill-Forge como ruta de validación.
- Conserva el rechazo seguro si Skill-Forge no está instalado o no está habilitado.

## 0.3.6
- Acepta `skillbar.cast:<1-8>` y enruta el espacio solicitado al comando de Skill-Forge.
- Limita el mensaje a un solo dígito y solo lo procesa si Skill-Forge está habilitado.

## 0.3.5
- Conecta la selección de habilidades con el servicio público de loadouts de Skill-Forge.
- Guarda selecciones válidas en el primer espacio libre y rechaza duplicados, incompatibilidades o fallos.
- Mantiene razas y clases conectadas con Core API.

## 0.3.4
- Exige Core API 1.2.1+ para confirmar selecciones persistidas.
- Rechaza de forma segura si falta el servicio o falla la persistencia.

## 0.3.3
- Registra el provider de progresión para razas y clases mediante Core API.
- Valida permisos de reselección en el servidor.

## 0.3.2
- Añade la interfaz pública `AetheriumProgressionProvider` y respuestas autoritativas.

## 0.3.1
- Envía fichas en páginas de cuatro registros y usa Minecraft String para interoperar con Fabric.

## 0.1.0
- Base inicial Paper 1.21.4, comandos de jugador/Arquitecto y permiso `aetherium.architect`.
