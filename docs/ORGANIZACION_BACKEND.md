# Organización del backend por capas

Actualización estructural del 2 de diciembre de 2026, sobre TechStore 3.3.

src/main/java/cl/techstore/
  TechStoreApplication.java
  controllers/   AuthController, OrdenController, ProductoController, UsuarioController
  services/      OrdenService, ProductoService, UsuarioService
  repositories/  CategoriaRepository, OrdenRepository, ProductoRepository, UsuarioRepository
  entities/      Categoria, DetalleOrden, Orden, Producto, Usuario
  config/        OpenApiConfig, SecurityConfig
  exceptions/    Errores
  bootstrap/     DatosDemo

Los paquetes Java coinciden con las carpetas y los imports entre capas están actualizados. La aplicación principal permanece en cl.techstore para detectar automáticamente componentes, repositorios y entidades en sus subpaquetes.

Las rutas REST, los permisos, la estructura de las tablas y las reglas del negocio se conservan. Los DTO internos Login, Item y Pedido conservan sus nombres y su ubicación dentro de sus clases. Las pruebas de integración permanecen en src/test/java/cl/techstore y usan imports de los nuevos paquetes.

En IntelliJ, abre la carpeta backend (o TechStore-backend en la entrega), importa pom.xml como proyecto Maven y despliega src/main/java/cl/techstore para ver las carpetas.

Esta actualización local no publica cambios en GitHub automáticamente.

Verificación del 02/12/2026: Maven package con Java 17 correcto; 8 pruebas, 0 fallos, 0 errores y 0 omitidas (H2).
