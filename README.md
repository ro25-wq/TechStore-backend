# TechStore backend

API Spring Boot 3.5.7 con Java 17, Maven, MySQL, JWT y Swagger para DSY1104 Evaluación Parcial 3. Integrantes: Rosa Medina, Luna Bustamante, Andrea Huenumilla y Thiara Rojas.

## Ejecutar con Docker Desktop

1. Extrae el ZIP y abre PowerShell dentro de TechStore-backend, donde está compose.yaml.
2. Inicia Docker Desktop y espera a que el motor esté disponible.
3. Ejecuta `Copy-Item .env.example .env` y edita .env con tus claves locales. JWT_SECRET debe tener al menos 32 bytes; DEMO_PASSWORD, un mínimo de ocho caracteres y un máximo de 72 bytes.
4. Ejecuta `docker compose up -d --build`. La primera ejecución compila y ejecuta las pruebas del backend.
5. Comprueba `docker compose ps`. Swagger está en http://localhost:8080/swagger-ui/index.html y el catálogo en http://localhost:8080/api/v1/productos.
6. Inicia el frontend del ZIP TechStore-frontend en http://localhost:5173.

El puerto 8080 debe estar disponible. Si otro proyecto lo ocupa, detén ese servicio antes de iniciar este backend. Este Compose usa su propio volumen para MySQL. El paquete no incluye ni importa los datos de una ejecución anterior; una instalación nueva con SEED_DATA=true crea ocho productos y tres cuentas demo.

Cuentas: admin@duoc.cl, vendedor@duoc.cl y cliente@gmail.com. La contraseña inicial es DEMO_PASSWORD. Cambiar esa variable después de crear las cuentas no modifica sus contraseñas existentes.

Detener conservando datos: `docker compose down`. No añadas -v si necesitas conservar la base.

## Ejecutar sin Docker

Instala JDK 17, Maven 3.9 y MySQL. Configura DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET y, si corresponde, SEED_DATA y DEMO_PASSWORD como variables de entorno. Ejecuta `mvn spring-boot:run`. Maven no carga .env automáticamente. FRONTEND_URL es http://localhost:5173 por defecto.

Pruebas: `mvn test`. Los ocho casos de integración usan H2 en memoria y no modifican MySQL. El 29/11/2026 finalizaron sin fallos ni errores.

## Publicar el código

Sube el contenido de esta carpeta a tu repositorio backend, con pom.xml, src, Dockerfile, compose.yaml y .env.example. No publiques .env, claves locales ni target. El JWT dura una hora; para renovar el acceso se inicia sesión nuevamente.

El frontend es independiente. Las órdenes son Pendiente y no representan pagos cobrados. Consulta docs/API.md y docs/INTEGRACION.md para el contrato y las reglas de negocio.

## Repositorios públicos

- Frontend: https://github.com/ro25-wq/TechStore-frontend
- Backend: https://github.com/ro25-wq/TechStore-backend

Código 3.3 publicado y verificado en GitHub el 29/11/2026. El paquete final incluye el cierre documental de esa fecha.

## Revisión integrada 3.3

Mis compras está disponible para clientes. Dashboard incluye gráficos Chart.js para administradores. La compra tiene confirmación con confeti y recuperación del formulario ante fallo; revisar historial antes de reenviar.
Pruebas del 29/11/2026: 50 frontend y 8 backend correctas. El código de esta revisión está publicado y verificado en GitHub. El contrato REST mantiene 17 operaciones.


## Backend organizado por capas

El código Java está separado en controllers, services, repositories y entities; config, exceptions y bootstrap agrupan configuración, errores y datos demo. TechStoreApplication permanece en cl.techstore. Consulta docs/ORGANIZACION_BACKEND.md.
