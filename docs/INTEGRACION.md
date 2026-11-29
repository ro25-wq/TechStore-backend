# Integración de TechStore con Spring Boot

La interfaz React consume una API REST versionada y Spring Data JPA persiste los datos en MySQL. El proyecto se divide entre controladores HTTP, servicios de negocio y repositorios. Spring Security valida JWT y reglas por rol antes de ejecutar los controladores.

```mermaid
erDiagram
  USUARIO ||--o{ ORDEN : realiza
  ORDEN ||--|{ DETALLE_ORDEN : contiene
  PRODUCTO ||--o{ DETALLE_ORDEN : referencia
  CATEGORIA ||--o{ PRODUCTO : agrupa
```

## Modelo de datos

`Usuario` usa RUN como clave y correo único. `Categoria` usa un identificador textual. `Producto` tiene identificador generado, código único, precios decimales, stock, umbral crítico y referencia a categoría. `Orden` tiene propietario, fecha, estado y total. `DetalleOrden` conserva cantidad, nombre y precio unitario del momento de compra, además de la relación al producto. Las tablas auxiliares `orden_cliente` y `orden_direccion` almacenan datos de entrega de la orden.

El modelo se corresponde con la propuesta del Anexo 1: usuario, boleta, detalle de boleta, producto y categoría. Se usan los nombres Orden y DetalleOrden para mantener el contrato de la interfaz existente. El comprobante no representa un documento tributario.

## Comunicación

`ApiGate` carga catálogo, perfil y las colecciones autorizadas antes de mostrar cada ruta. No solicita usuarios para vendedores o clientes ni órdenes globales para clientes. La capa de datos ofrece las lecturas desde esa copia en memoria. Las escrituras usan fetch, esperan la respuesta HTTP y actualizan la copia después del éxito. No se simula un éxito local cuando la API falla. Un error muestra una alerta y permite reintentar. El carrito no se vacía si la creación de la orden falla.

El registro siempre crea clientes. El login verifica BCrypt, entrega JWT y devuelve el perfil sin hash. CORS permite el origen configurado con FRONTEND_URL. El JWT se envía en Authorization; la sesión del servidor es stateless y CSRF está desactivado para esta API con token de cabecera. La navegación limita opciones según rol y la API aplica su propia autorización.

## Reglas de negocio

- El precio y el total de una compra se obtienen del catálogo persistido. El total del navegador no se acepta como autoridad.
- Las cantidades deben ser enteros positivos. Se agrupan identificadores repetidos y se bloquean filas de producto en orden de ID para descontar stock.
- Una orden se persiste junto a su detalle dentro de una transacción. Una falta de stock revierte todos los cambios.
- El precio de oferta debe ser positivo y menor que el precio normal.
- El vendedor consulta productos y órdenes; no modifica productos ni administra usuarios.
- Un cliente no puede consultar órdenes ajenas ni elegir su propio rol al registrarse.
- Las contraseñas se guardan con BCrypt y nunca se devuelven como JSON.

## Verificación

Las pruebas de Spring Boot usan MockMvc con el contexto de seguridad real y H2 en modo MySQL. Cubren permisos, JWT alterado, credenciales, registro sin escalamiento de rol, Swagger, total calculado en servidor, propiedad de órdenes, rechazo por stock, validación de cantidad y CRUD administrativo de productos. Las pruebas de React usan Chrome Headless y solicitudes fetch simuladas para login y operaciones de catálogo.

H2 no sustituye la validación final con MySQL. Para la presentación, inicia Docker y verifica: persistencia al reiniciar, compra con stock suficiente, respuesta 409 sin stock y permisos en los tres roles. Captura las solicitudes y respuestas en DevTools y Swagger y registra el resultado real.

## Evidencia de la entrega

El Anexo 2 reúne doce figuras con ejecución Docker y pruebas históricas de Swagger e integración. El Anexo 3 documenta las 17 operaciones y distingue contrato de pruebas obtenidas. El Anexo 4 contiene 27 figuras del uso del sistema. Los resultados de stock y órdenes corresponden al momento de cada captura. Los documentos se entregan junto a los ZIP.

## Mejoras de la revisión 3.3

Mis compras valida rol cliente y solicita GET /ordenes/mias. Dashboard agrupa las órdenes y productos ya consultados para crear tres gráficos con Chart.js. No se añaden endpoints ni entidades.
Checkout bloquea envíos mientras procesa y conserva formulario y carrito al fallar. Si no llega confirmación, revisar Mis compras antes de reenviar; no se implementa idempotencia de servidor.
Confirmación incorpora confeti transitorio respetando reducción de movimiento e impresión. La prueba nueva del backend valida JWT vencido y reautenticación con permisos para los tres roles. En la integración del 29/11/2026 pasaron 50 pruebas frontend y 8 backend, usando fetch simulado y H2.
