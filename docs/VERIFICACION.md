# Verificación de la Evaluación 3

Fecha: 24 de noviembre de 2026.

| Comprobación | Resultado |
| --- | --- |
| npm run build | Correcto |
| npm run lint | Correcto |
| npm test | 16 de 16 pruebas correctas en Chrome Headless |
| mvn test | 7 pruebas de integración; 0 fallos, 0 errores, 0 omitidas |
| MySQL y Swagger | Evidencia histórica de Docker y consultas 200, 401, 403, 404 y 409 en Anexo 2 |
| Repositorios públicos | Publicados el 28/11/2026: [frontend](https://github.com/ro25-wq/TechStore-frontend) y [backend](https://github.com/ro25-wq/TechStore-backend) |

Cobertura frontend: instrucciones 60,75 %, ramas 43,57 %, funciones 75,25 % y líneas 64,83 % del código instrumentado. No se declara cobertura total del sistema.

El backend se prueba con H2 en modo MySQL y MockMvc; no modifica la base MySQL de demostración. Las pruebas frontend simulan solicitudes fetch. Las pruebas no sustituyen las capturas manuales del Anexo 2. Los datos de stock y número de órdenes de esas capturas corresponden al momento de cada prueba; hubo compras posteriores.

El ERS consolidado de la Evaluación 3 y los Anexos 2, 3 y 4 están en la carpeta de entrega. Los antiguos ERS y reportes de cobertura de la segunda entrega no describen la versión actual.
