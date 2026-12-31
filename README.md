# turbo-enginEcatepec

Panel web instalable para registrar cobros y probar recorridos de taxi desde un dispositivo móvil.

## Registro de viajes

- El conductor inicia el viaje y permite el acceso a la ubicación del dispositivo.
- Al terminar, vuelve al panel y guarda el punto GPS de destino.
- El panel muestra el tiempo transcurrido, las coordenadas y la precisión reportada por el GPS para origen y destino.
- La ubicación se consulta solo al iniciar y terminar; no se registra la ruta durante el viaje.
- Los enlaces de mapa se abren cuando el usuario los toca.

La geolocalización del navegador requiere HTTPS y permiso de ubicación. Si el conductor cierra la pestaña, la sesión del viaje en curso se conserva en el almacenamiento de sesión del navegador.

## Almacenamiento

Por ahora, tanto los cobros como los viajes se mantienen en memoria del servidor. Se pierden si la aplicación se reinicia o se despliega una nueva versión. Antes del uso operativo, se deben conectar a una base de datos persistente.
