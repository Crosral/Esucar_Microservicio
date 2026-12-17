# usuarios-service (ESUCAR Aula Móvil)

Microservicio Spring Boot (Kotlin) que gestiona usuarios: registro, login y CRUD.
Base de datos: PostgreSQL en la nube (Neon). Puerto: **8081**.

## Base de datos (Neon) - IMPORTANTE
La contraseña NO está en el código (el repo es público). Se pasa por variables de entorno:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://ep-cool-surf-b6usovfj-pooler.c-2.sa-east-1.aws.neon.tech/neondb?sslmode=require` |
| `DB_USER` | `neondb_owner` |
| `DB_PASSWORD` | tu contraseña de Neon (la que empieza con `npg_`) |

En IntelliJ: Run > Edit Configurations > `UsuariosApplicationKt` > Modify options > Environment variables, y pegar:
`DB_URL=jdbc:postgresql://ep-cool-surf-b6usovfj-pooler.c-2.sa-east-1.aws.neon.tech/neondb?sslmode=require;DB_USER=neondb_owner;DB_PASSWORD=TU_CLAVE`

(`DB_URL` y `DB_USER` ya traen ese valor por defecto, así que lo único obligatorio es `DB_PASSWORD`.)
Las tablas se crean solas la primera vez que arranca.

## Cómo ejecutarlo

1. Tener **JDK 17 o 21** instalado.
2. Abrir esta carpeta (`usuarios-service`) en IntelliJ IDEA (File > Open) y esperar a que Gradle termine de importar.
3. Ejecutar `UsuariosApplication.kt` (botón verde junto a `fun main`).
   Alternativa en terminal: `./gradlew bootRun` (Windows: `gradlew.bat bootRun`).
4. Si ves `Started UsuariosApplicationKt` en la consola, está funcionando.

## Pruebas unitarias
`./gradlew test` (Windows: `gradlew.bat test`) o clic derecho sobre `UsuarioServiceTest` > Run.

## Endpoints
| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/api/usuarios/registro` | Crear usuario | 201, 400, 409 |
| POST | `/api/usuarios/login` | Iniciar sesión | 200, 401 |
| GET | `/api/usuarios?role=DOCENTE` | Listar (filtro opcional) | 200 |
| GET | `/api/usuarios/{id}` | Obtener uno | 200, 404 |
| PUT | `/api/usuarios/{id}` | Actualizar nombre y/o contraseña | 200, 400, 404 |
| DELETE | `/api/usuarios/{id}` | Eliminar | 204, 404 |

Ejemplo de cuerpo para registro:
```json
{ "username": "jeral", "password": "secreto1", "fullName": "Jeral Melillanca", "role": "ESTUDIANTE" }
```

## Probar con curl (Windows: usar Postman si curl da problemas con las comillas)
```
curl -X POST http://localhost:8081/api/usuarios/registro -H "Content-Type: application/json" -d "{\"username\":\"jeral\",\"password\":\"secreto1\",\"fullName\":\"Jeral Melillanca\",\"role\":\"ESTUDIANTE\"}"
curl -X POST http://localhost:8081/api/usuarios/login -H "Content-Type: application/json" -d "{\"username\":\"jeral\",\"password\":\"secreto1\"}"
curl http://localhost:8081/api/usuarios
```

## Conectar la app Android (Retrofit)
- Emulador: `http://10.0.2.2:8081/`
- Celular físico: `http://IP_DE_TU_PC:8081/` (mismo WiFi; permitir el puerto 8081 en el firewall de Windows).
- Como es `http` y no `https`, el manifest necesita `android:usesCleartextTraffic="true"`.
