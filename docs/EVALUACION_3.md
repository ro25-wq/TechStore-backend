# TechStore integrado revisión 3.3

Actualización: 29 de noviembre de 2026.
Equipo: Rosa Medina, Luna Bustamante, Andrea Huenumilla y Thiara Rojas.

## Mejoras integradas

- Historial de compras del cliente en /mis-compras, con detalle y suma de unidades.
- Gráficos Chart.js en Dashboard: ventas por mes, órdenes por estado y stock por producto.
- Confirmación con confeti transitorio y mensaje de demostración sin cobro.
- Checkout bloqueado durante envío, recuperación de formulario y carrito al fallar y consulta de Mis compras antes de reenviar.
- Pruebas de JWT vencido y reautenticación para los tres roles. No hay renovación automática ni refresh token.

## Verificación de esta integración

- npm run lint y npm run build: correctos.
- npm test: 50 de 50 pruebas en Chrome Headless.
- Backend mvn test: 8 pruebas; 0 fallos, 0 errores y 0 omitidas, con H2 y MockMvc.
- Cobertura global: statements 71,50 % (635/888), branches 75,78 % (432/570), functions 70,90 % (195/275), lines 72,00 % (553/768).
- Aviso de build: paquete JavaScript principal de unos 597 kB. No impide compilar; queda como mejora opcional dividir la carga.
- Se conservaron .env local y el volumen MySQL. No se hicieron compras nuevas para integrar.

## Documentación de la misma versión

ERS 3.3 con 43 requisitos; Anexo 2 con 12 figuras; Anexo 3 Excel con 17 operaciones; Anexo 4 con 27 figuras; manual de ejecución, manual Swagger con 17 casos y reporte de pruebas.
Las capturas nuevas fueron aportadas por el equipo en la revisión del 28/11/2026. Las capturas antiguas siguen como evidencia histórica, sin atribuir sus valores a la base actual. Los casos Swagger adicionales son guías, no nuevas ejecuciones manuales afirmadas.

## GitHub

- Frontend: https://github.com/ro25-wq/TechStore-frontend
- Backend: https://github.com/ro25-wq/TechStore-backend

Ambos repositorios fueron publicados previamente. Esta revisión local 3.3 todavía debe sincronizarse con GitHub; no se publicaron cambios automáticamente. Conservar contribuciones y commits reales del equipo.

## Pendientes externos

Subir esta revisión de código y documentos a ambos repositorios. Preparar y ensayar la presentación de 15 minutos y las preguntas individuales. Comprobar la instalación en los computadores del equipo con una base de demostración propia.
