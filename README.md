# Turbo Taxi - Turbo Engine Ecatepec

Backend para registrar viajes de taxi. Cada cuenta configura su tarifa base y
precio por kilómetro; el servidor calcula el importe y guarda los viajes
asociados a esa cuenta.

## Seguridad y datos

- PostgreSQL almacena cuentas, tarifas, códigos de verificación y viajes.
- Flyway aplica las migraciones al iniciar; Hibernate valida el esquema.
- Las contraseñas y códigos SMS se almacenan con BCrypt. Las API privadas usan JWT Bearer.
- Los códigos numéricos de seis dígitos vencen en 10 minutos, se consumen una sola vez
  y se limitan a cinco intentos, cinco envíos por hora y diez al día por teléfono.
- El acceso público debe servirse por HTTPS; la API no habilita CORS para
  orígenes arbitrarios.

## Configuración

La aplicación requiere estas variables de entorno:

| Variable | Descripción |
| --- | --- |
| `DATABASE_URL` | JDBC de PostgreSQL, por ejemplo `jdbc:postgresql://servidor:5432/taxi?sslmode=require` |
| `DATABASE_USERNAME` | Usuario de la base |
| `DATABASE_PASSWORD` | Contraseña de la base |
| `JWT_SECRET` | Clave aleatoria en Base64 que represente al menos 32 bytes |
| `AZURE_COMMUNICATION_CONNECTION_STRING` | Cadena de conexión del recurso Azure Communication Services |
| `AZURE_COMMUNICATION_FROM_PHONE_NUMBER` | Número emisor habilitado para SMS en formato internacional |

Guarda estos valores como secretos de GitHub Actions con los mismos nombres.
No guardes contraseñas ni claves dentro del código. Genera `JWT_SECRET`
localmente con `openssl rand -base64 32`. No despliegues hasta configurar la
base de datos, JWT y Azure Communication Services; el registro no estará
disponible sin el servicio de SMS.

## API principal

- `POST /api/auth/register`: crea una cuenta con teléfono y envía el código SMS.
- `POST /api/auth/verify`: activa la cuenta con el teléfono y su código de seis dígitos.
- `POST /api/auth/resend-code`: solicita un nuevo código, sujeto a límites de envío.
- `POST /api/auth/login`: inicia sesión con teléfono y contraseña; devuelve un JWT de 12 horas.
- `GET` y `PUT /api/tarifa`: consultan y actualizan la tarifa de la cuenta.
- `GET` y `POST /api/cobros`: consultan y registran viajes propios. El servidor
  calcula el importe como tarifa base más kilómetros por precio por kilómetro.

## Pruebas

```sh
mvn test
```

Las pruebas usan H2 en modo compatible con PostgreSQL. La migración de
producción está en `src/main/resources/db/migration`.
