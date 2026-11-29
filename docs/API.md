# API de TechStore

Versión v1. Fecha de documentación: 16 de noviembre de 2026. Base local: `http://localhost:8080/api/v1`. Formato JSON, precios en CLP. Swagger está en `/swagger-ui/index.html` y el contrato generado en `/v3/api-docs`.

Para una ruta privada usa `Authorization: Bearer <token>`. El login entrega un JWT HS256 válido por una hora. Swagger permite pegar el token en Authorize. El servidor comprueba firma, vencimiento, emisor y rol; cambiar el perfil en el navegador no concede permisos en la API.

| Método | Ruta relativa | Operación | Acceso | Respuesta exitosa |
| --- | --- | --- | --- | --- |
| POST | /auth/registro | Crear una cuenta cliente | Público; el rol enviado se ignora | 201 perfil sin contraseña |
| POST | /auth/login | Validar correo y contraseña | Público | 200 token y usuario |
| GET | /auth/me | Perfil de la sesión | Autenticado | 200 perfil |
| GET | /productos | Lista del catálogo | Público | 200 arreglo |
| GET | /productos/{id} | Detalle de producto | Público | 200 producto |
| POST | /productos | Crear producto | Administrador | 201 producto |
| PUT | /productos/{id} | Actualizar producto completo | Administrador | 200 producto |
| DELETE | /productos/{id} | Eliminar producto | Administrador | 204 sin contenido |
| GET | /usuarios | Listar usuarios | Administrador | 200 arreglo sin contraseñas |
| GET | /usuarios/{run} | Consultar usuario | Administrador | 200 usuario |
| POST | /usuarios | Crear usuario y asignar rol | Administrador | 201 usuario |
| PUT | /usuarios/{run} | Actualizar datos personales | Administrador | 200 usuario |
| DELETE | /usuarios/{run} | Eliminar usuario | Administrador; no permite eliminarse a sí mismo | 204 |
| GET | /ordenes | Lista global de órdenes | Administrador o vendedor | 200 arreglo |
| GET | /ordenes/mias | Órdenes del usuario autenticado | Autenticado | 200 arreglo |
| GET | /ordenes/{id} | Detalle de orden | Administrador, vendedor o propietario | 200 orden |
| POST | /ordenes | Crear orden y descontar stock | Cliente o administrador | 201 orden |

El PUT de usuarios conserva RUN, rol, hash y fecha de nacimiento. No es una operación de cambio de contraseña ni de rol. El rol se asigna en la creación por un administrador. Las categorías se crean al guardar un producto con una categoría nueva; no se incluye un mantenedor independiente.

## Ejemplos de solicitudes

Login:

```json
{"correo":"cliente@gmail.com","password":"TechStore2026!"}
```

Registro público; también es la estructura de creación administrativa, agregando `tipoUsuario` con `cliente`, `vendedor` o `administrador`:

```json
{"run":"123456785","nombre":"Ana","apellido":"Pérez","correo":"ana@gmail.com","password":"Cliente2026!","fechaNacimiento":"2000-01-01","direccion":"Calle 123","region":"Metropolitana","comuna":"Santiago"}
```

Este RUN ya pertenece al cliente demo. Para probar un registro nuevo usa otro RUN válido y un correo no registrado. El backend valida dígito verificador, mayoría de edad, dirección, correo y longitud de contraseña. Los dominios admitidos son gmail.com, duoc.cl y profesor.duoc.cl.

Crear o editar un producto:

```json
{"codigo":"PRO009","nombre":"SSD 1 TB","descripcion":"Unidad de estado sólido","precio":65000,"stock":10,"stockCritico":3,"categoria":"computacion","imagen":"/img/logo.png","oferta":false,"precioOferta":0}
```

Crear una orden:

```json
{"cliente":{"nombre":"Ana","apellidos":"Pérez"},"direccion":{"calle":"Calle 123","region":"Metropolitana","comuna":"Santiago"},"items":[{"id":1,"cantidad":2}]}
```

El servidor toma al propietario del JWT, reemplaza el correo de la orden por el de la cuenta y consulta los precios vigentes. `total`, `precio`, `estado`, `fecha` e identificadores de orden enviados por el cliente no determinan la compra. El stock se bloquea durante la transacción. Si cualquier artículo falla, la operación se revierte.

## Errores

- 400: datos inválidos, cantidades menores que uno, oferta inválida o dirección incompleta.
- 401: credenciales incorrectas, JWT ausente, alterado o vencido.
- 403: rol sin permiso o intento de consultar una orden de otra persona.
- 404: producto, usuario u orden inexistente.
- 409: correo, RUN o código duplicado, stock insuficiente o eliminación de registros relacionados.

Los errores de negocio contienen `message`. Spring Security puede devolver un 401 o 403 sin cuerpo JSON; el frontend muestra un mensaje según el código HTTP. Un producto utilizado por una orden conserva la relación histórica y su eliminación puede devolver 409.

## Uso en la interfaz integrada 3.3

El historial del cliente usa GET /ordenes/mias y el perfil usa GET /auth/me. Los gráficos administrativos usan las colecciones existentes de productos y órdenes. El contrato mantiene 17 operaciones. El manual Swagger conserva los casos históricos y añade guías para perfil, historial, permisos y expiración; no declara nuevas escrituras manuales sobre MySQL.
