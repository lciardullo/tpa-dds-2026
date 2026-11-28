# Documento histórico

Este documento corresponde a una versión anterior. Para la arquitectura actual,
incluidos MongoDB, autenticación, RabbitMQ y observabilidad, consultar la
[guía de arquitectura](../documentacion/01-arquitectura.md) y los
[diagramas actualizados](../documentacion/diagramas/README.md).

# Diagrama de arquitectura

Este diagrama describe una arquitectura separa en microservicios.

## Vista general

El usuario accede al sistema desde una computadora personal usando un navegador web. El navegador se comunica por HTTPS con una aplicacion frontend. Desde ahi, el frontend consume distintos servicios backend mediante APIs REST.

Los distintos servicios del dominio son:

- Gestion de donantes, donaciones y entidades beneficiarias.
- Logistica y gestion de camiones y entregas.
- Incentivos a donantes y misiones.
- Notificaciones.

Todos estos servicios se conectan a una base de datos MySQL mediante TCP/IP.

## Componentes

### Cliente

El cliente esta representado por una computadora personal con un navegador web. Es el punto desde donde el usuario interactua con el sistema.

La comunicacion entre el navegador y el frontend se realiza usando HTTPS.

### Frontend

El servidor de frontend se encargar de mostrar al usuario la interfaz grafica con las distintas funcionalidades del sistema, en este lugar el usuario interactuara con el sistema pero el servidos
no sera el que tenga las reglas de negocios.

### Autenticacion

El servidor de autenticacion contiene el servicio responsable de validar la identidad de los usuarios.

Este servicio va a ser el encargado de validar el inicio de sesion, registro del usuario.
### Dominio

La capa de dominio agrupa los servicios principales del sistema. Cada servidor representa un area funcional distinta.
