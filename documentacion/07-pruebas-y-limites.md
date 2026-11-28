# Pruebas, evidencia y límites actuales

[Índice](README.md)

## Ejecutar pruebas

Desde la raíz, con Java 21 y las dependencias accesibles:

```powershell
.\mvnw.cmd -B --no-transfer-progress verify
```

En Linux:

```bash
./mvnw -B --no-transfer-progress verify
```

El reactor resuelve los módulos compartidos antes de las aplicaciones. Las pruebas que dependen de infraestructura real requieren el entorno que indique cada test/script; un build sin esas variables no debe presentarse como evidencia de todas las integraciones.

Para la navegación y seguridad del portal:

```powershell
.\mvnw.cmd -pl frontend-service -am -Dtest=SecurityConfigTest -Dsurefire.failIfNoSpecifiedTests=false test
```

Esta suite verifica anónimos, roles, CSRF, sesión, redirecciones y ocultamiento de páginas administrativas con 404.

## Verificaciones de observabilidad

| Script | Qué verifica / efecto |
|---|---|
| `scripts/verificar-observabilidad.ps1` | Fuentes, dashboards, señales y consultas contra el stack levantado. |
| El anterior con `-RequireDockerMetrics` | Exige además fuentes y métricas del overlay Docker. |
| `scripts/probar-trazas.ps1` | Propagación RabbitMQ con cola temporal exclusiva y consulta JDBC de prueba. |
| `scripts/probar-rabbit-integracion.ps1` | Integración RabbitMQ aislada mediante recursos temporales. |
| `scripts/probar-cola-observabilidad.ps1` | Recuperación del Collector desde almacenamiento persistente en un entorno temporal. |
| `scripts/probar-discord.ps1` | Envía un mensaje real al canal configurado; usar solo como prueba deliberada. |

El proxy Docker tiene seis pruebas Python que no necesitan acceso al daemon:

```bash
python -m unittest discover -s infra/observabilidad/docker-state -p test_exporter.py
```

Las integraciones Mongo de observabilidad aceptan `TEST_MONGO_URI` y usan una base temporal. No reutilizar una base productiva para preparar datos de test. Los logs temporales de ejecución no forman parte de los entregables ni deben usarse para distribuir credenciales.

## Evidencia disponible y alcance

La ejecución completa de observabilidad realizada antes de esta documentación informó 407 pruebas Maven aprobadas, seis pruebas del proxy y comprobaciones de consultas/dashboards. Es evidencia de esa ejecución y de sus condiciones, no una certificación permanente del VPS. La suite de seguridad del cambio 404 aprobó 16 pruebas.

El [benchmark de importación](../benchmarks/importacion-10000.json) registra 10.000 filas en 162,723 segundos, 10.000 cuentas nuevas, cero errores y un login verificado. Se ejecutó con 16 CPU Docker, ocho trabajadores de hash, BCrypt costo 10 y MySQL real. Otros servicios de negocio estaban detenidos y no se esperó al procesamiento de todos los eventos. No demuestra el mismo rendimiento bajo carga concurrente ni una prueba completa de recepción de correos.

## Ensayo de demostración

Preparar datos independientes para que un caso fallido no bloquee los siguientes. Se requieren cuentas válidas de los roles que se mostrarán; conservar solo el admin no prepara por sí solo una demo de donante/entidad.

1. Importar más de 10.000 registros, comprobar creación/actualización, entrega de credenciales y primer acceso.
2. Registrar necesidades extraordinarias y recurrentes y verificar su renovación.
3. Recibir bienes variados y comprobar sus segmentos y fotos.
4. Calcular ranking, elegir necesidad y observar avisos de asignación.
5. Solicitar planificación externa y verificar su resultado, camión y entregas.
6. Iniciar recorrido, seguir ubicación y confirmar recepción con evidencia.
7. Verificar cobertura parcial/completa, progreso de misiones, insignias y ranking.
8. Probar permisos insuficientes, CSRF/datos inválidos y entregas fallidas.
9. Detener de forma controlada un consumidor, ejecutar una operación, recuperarlo y comprobar pendientes/ausencia de duplicación de efectos.
10. Mostrar la URL pública, sus señales en Grafana y explicar al menos dos comunicaciones asincrónicas.

Los casos anteriores incluyen funciones que necesitan completar los puntos de la tabla siguiente; no se afirma que todo el ensayo esté aprobado.

## Faltantes y límites conocidos

| Punto | Estado observado |
|---|---|
| Panel propio de chofer | Hay CRUD y operación administrativa de rutas; no se encontró un portal de chofer equivalente. |
| Publicación automática del logro | Incentivos encola la publicación al otorgar una insignia. Si Discord acepta el mensaje y se pierde la confirmación, un reintento puede duplicarlo. |
| Imagen de insignia en publicación social | El workflow actual prepara texto; falta completar/verificar la imagen requerida por ese flujo. |
| Importación de más de 10.000 | La evidencia guardada es de exactamente 10.000 y no cubre todo el sistema activo. |
| Rate limiting general | El control existente limita autenticación, no todo el tráfico de entrada. |
| Recuperación por `unhealthy` | Hay healthchecks y reinicio al terminar procesos; falta un mecanismo que actúe por salud si se requiere esa política. |
| Alertas hacia personas | Hay reglas evaluadas; falta configurar y probar el canal externo si se quiere recibir avisos. |
| Service Registry/API Gateway | No implementados; no atribuir esas funciones a Compose. |
| Escalado del frontend | La sesión y la importación están en memoria de la instancia. |
| Migraciones de esquema | JPA utiliza `ddl-auto: update`; no hay un plan de migración versionada equivalente a Flyway/Liquibase en estos archivos. |
| SQL/Mongo/colas en nube | Validar permisos, backups, conectividad y restauración del entorno real. |
| Despliegue público | El repo y los comandos no prueban por sí solos que DNS/TLS/firewall/callback estén funcionando. |

## Cómo mantener la guía

Cuando cambie un flujo, actualizar su sección, los diagramas que lo representan y los límites. Al cambiar un contrato, revisar productor, consumidor y pruebas. Al cambiar los puertos o variables, actualizar también despliegue e inicio rápido. Mantener separados los resultados históricos de pruebas y los verificados en una ejecución nueva.
