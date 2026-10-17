# Ubicación de las entregas en el mapa público

El mapa de la página de inicio usa la dirección registrada de la entidad beneficiaria
(calle, número, ciudad y provincia). No utiliza las coordenadas de prueba de Logística
ni la ubicación del chofer. Nominatim convierte esa dirección en coordenadas dentro
de Argentina; la precisión depende de la dirección y de su cobertura en OpenStreetMap.
El domicilio se busca por el identificador de la entidad en Donantes. Si ese servicio
no responde o no devuelve la entidad, se utiliza el domicilio incluido en la entrega.

Si la dirección está incompleta, no tiene resultados o falla el proveedor, la entrega
conserva su lugar en las estadísticas y tarjetas, pero no genera un marcador. La página
avisa cuando hay entregas sin ubicación entre los filtros seleccionados.

La integración usa por defecto `https://nominatim.openstreetmap.org`. Se puede cambiar
con `GEOCODIFICACION_URL` (servidor compatible con `/search`). Las consultas se realizan
desde el servidor con identificación de la aplicación, tiempos de espera y un máximo
de una consulta cada 1,1 segundos. Una caché en memoria guarda hasta 1000 direcciones:
24 horas para resultados y 5 minutos para búsquedas sin coordenadas o fallidas.
Al reiniciar el frontend se pierde la caché. La primera carga de direcciones nuevas
puede demorar por las consultas al proveedor.

La dirección se envía al proveedor de geocodificación. Para despliegues con varias
instancias se debe utilizar un proveedor o instancia propia con el límite de consultas
apropiado al despliegue; el límite y la caché actuales se aplican por proceso.

El servicio público de Nominatim está pensado para uso moderado: el máximo de una
consulta por segundo se aplica al conjunto de la aplicación. No debe usarse para
geocodificación masiva recurrente ni para enviar datos personales o confidenciales.
Conservar la atribución a OpenStreetMap del mapa y revisar la política de uso antes
de desplegarlo. Para cargas grandes o varias instancias, configurar un proveedor
apropiado o una instancia propia con `GEOCODIFICACION_URL`.

Referencias: [API de búsqueda](https://nominatim.org/release-docs/latest/api/Search/)
y [política de uso de Nominatim](https://operations.osmfoundation.org/policies/nominatim/).
