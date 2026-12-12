# Hito-WorkSpace

Aplicacion web para planificar proyectos, organizar tareas y registrar avances
hasta completar cada proyecto. Incluye una interfaz web, un backend Java y
persistencia local con H2.

## Funcionalidades

- Registro, inicio y cierre de sesion.
- Proyectos asociados a la cuenta autenticada.
- Creacion de tareas, fechas limite y cambios de estado.
- Registro de avances y calculo del progreso de cada proyecto.
- Finalizacion de proyectos cuando todas sus tareas estan completadas.
- Los proyectos finalizados quedan en modo de solo lectura.
- Interfaz web y API HTTP para gestionar proyectos.

## Tecnologias

- Java 21 y Maven.
- Javalin para el servidor HTTP.
- H2 para el almacenamiento local y BCrypt para proteger contrasenas.
- HTML, CSS y JavaScript para la interfaz.
- JUnit 5 para pruebas.
- Docker Compose para ejecutar la aplicacion en un contenedor local.

## Requisitos

Para ejecutar y probar el proyecto localmente:

- JDK 21.
- Maven 3.9 o posterior.

Para usar contenedores, instala Docker Desktop con Docker Compose habilitado.
Python 3 y Docker Desktop son necesarios para administrar H2 con la herramienta
incluida.

## Ejecucion local

Desde la carpeta raiz del proyecto:

```powershell
mvn test
mvn exec:java
```

La aplicacion queda disponible en <http://localhost:7070/>. Para descargar
previamente las dependencias de Maven:

```powershell
mvn dependency:go-offline
```

Por defecto, H2 guarda sus archivos en `data/hito-workspace`; la base se crea al
iniciar la aplicacion.

## Configuracion

Estas variables de entorno son opcionales:

| Variable | Valor predeterminado | Uso |
|---|---|---|
| `PORT` | `7070` | Puerto HTTP de la aplicacion |
| `DB_URL` | `jdbc:h2:file:./data/hito-workspace;DB_CLOSE_ON_EXIT=FALSE` | URL JDBC de la base |
| `COOKIE_SECURE` | `false` | Activa el atributo `Secure` de la cookie en HTTPS |

El backend actual utiliza H2. La integracion con Neon y PostgreSQL aun no esta
implementada.

## Ejecucion con Docker Compose

Desde la carpeta que contiene `compose.yaml`:

```powershell
Copy-Item .env.example .env
docker compose up -d --build
```

Abre <http://localhost:7070/>. Compose construye la imagen localmente y conserva
los datos en el volumen `datos_hito_workspace`. Para consultar los registros:

```powershell
docker compose logs -f app
```

Para detener la aplicacion sin borrar la base:

```powershell
docker compose down
```

No uses `docker compose down -v` si quieres conservar los datos; la opcion `-v`
elimina el volumen de la base.

## Administracion de H2

Con Docker Desktop abierto, ejecuta:

```powershell
python scripts\gestionar_bd.py
```

La herramienta abre H2 Shell con el volumen de Compose y reinicia la aplicacion
al salir si estaba activa. En H2 Shell, termina cada consulta SQL con `;` y
escribe `exit` para salir.

## API

Las operaciones de escritura requieren una sesion autenticada, excepto el
registro y el inicio de sesion.

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/health` | Estado del servidor y almacenamiento |
| `POST` | `/api/registro` | Crear una cuenta |
| `POST` | `/api/login` | Iniciar sesion |
| `POST` | `/api/logout` | Cerrar sesion |
| `GET` | `/api/sesion` | Consultar la sesion actual |
| `GET`, `POST` | `/api/proyectos` | Listar y crear proyectos |
| `GET` | `/api/proyectos/{id}` | Consultar un proyecto propio |
| `POST` | `/api/proyectos/{id}/tareas` | Agregar una tarea |
| `PUT`, `DELETE` | `/api/proyectos/{id}/tareas/{tareaId}` | Actualizar o eliminar una tarea |
| `POST` | `/api/proyectos/{id}/avances` | Registrar un avance |
| `POST` | `/api/proyectos/{id}/finalizar` | Finalizar un proyecto |

## Arquitectura y archivos

El navegador usa la interfaz estatica servida por Javalin. Las rutas HTTP
delegan las reglas de negocio a los servicios, y estos usan el repositorio JDBC
para guardar y consultar informacion en H2.

### Interfaz web

Los recursos del navegador estan en `src/main/resources/public/`.

| Archivo | Responsabilidad |
|---|---|
| `index.html` | Pagina de inicio |
| `registro/index.html` | Formulario de registro |
| `iniciar-sesion/index.html` | Formulario de acceso |
| `panel/index.html` | Vista de proyectos, tareas y avances |
| `assets/js/api.js` | Solicitudes HTTP y manejo de respuestas |
| `assets/js/inicio.js` | Interacciones de la pagina de inicio |
| `assets/js/registro.js` | Envio del formulario de registro |
| `assets/js/iniciar-sesion.js` | Envio del formulario de acceso |
| `assets/js/panel.js` | Lectura, filtros y acciones del panel |
| `assets/css/` | Estilos de cada vista |

### Backend

Los archivos Java estan en `src/main/java/`.

| Archivo | Responsabilidad |
|---|---|
| `HitoWorkSpace.java` | Inicio, configuracion y conexion de dependencias |
| `AplicacionWeb.java` | Rutas HTTP, cookies, errores y recursos estaticos |
| `ServicioAutenticacion.java` | Registro, acceso, validaciones y BCrypt |
| `ServicioSesiones.java` | Creacion, consulta y expiracion de sesiones |
| `ServicioProyectos.java` | Reglas de proyectos, tareas, avances y finalizacion |
| `RepositorioJDBC.java` | Esquema H2 y operaciones JDBC |
| `Usuario.java`, `Proyecto.java`, `Tarea.java`, `Avance.java` | Modelos del dominio |
| `EstadoTarea.java` | Estados permitidos para las tareas |
| `*Exception.java` | Errores de reglas, autorizacion, almacenamiento y busqueda |

### Pruebas y configuracion

| Archivo o carpeta | Responsabilidad |
|---|---|
| `src/test/java/ProyectoTest.java` | Pruebas de las reglas del dominio |
| `src/test/java/AplicacionIntegracionTest.java` | Pruebas HTTP de integracion |
| `pom.xml` | Java, dependencias, compilacion y pruebas |
| `Dockerfile` | Construccion local de la imagen |
| `compose.yaml` | Servicio, puerto, variables y volumen persistente |
| `.env.example` | Plantilla segura de configuracion |
| `scripts/gestionar_bd.py` | Administracion de H2 desde Docker |

## Seguridad y datos

- Las contrasenas se almacenan con BCrypt.
- Las sesiones usan una cookie `HttpOnly`, vencen despues de ocho horas y se
  guardan en memoria; se invalidan al reiniciar el servidor.
- `.env.example` contiene valores de ejemplo. No agregues archivos `.env`
  reales, claves, contrasenas ni datos personales al repositorio.
- Neon y PostgreSQL no estan configurados en esta version.

## Integracion continua

El flujo [.github/workflows/ci.yml](.github/workflows/ci.yml) se ejecuta ante
push, Pull Request y ejecucion manual. Prepara Java 21, ejecuta
`mvn --batch-mode --no-transfer-progress verify`, publica los resultados JUnit,
construye la imagen Docker y arranca un contenedor temporal para comprobar
`GET /health`.

Una prueba, el paquete Maven o el contenedor deben pasar para que el flujo
siga adelante. `dorny/test-reporter` publica los XML JUnit; el resumen tambien
indica pruebas ejecutadas, fallos, errores y casos omitidos. Los informes quedan
como artefactos aunque fallen las comprobaciones.

El flujo publica dos artefactos identificables por SHA:

| Artefacto | Contenido |
|---|---|
| `hito-workspace-<sha>` | JAR construido por Maven |
| `imagen-docker-<sha>` | Imagen Docker exportada con `docker save` |

Una ejecucion satisfactoria identifica el codigo mediante el nombre del
artefacto y el SHA de Git. Para un artefacto recibido, verificar:

```powershell
git rev-parse HEAD
docker load -i hito-workspace-<sha>.tar
docker run --rm -p 7070:7070 hito-workspace:<sha>
```

## Entrega manual

El flujo [.github/workflows/cd.yml](.github/workflows/cd.yml) es una puerta de
entrega manual. Solicita una etiqueta de version y requiere una aprobacion del
ambiente `entrega` si este ambiente se configura con revisores en GitHub.

Solo empaqueta y publica una imagen cuando:

1. Todas las pruebas Maven pasan.
2. Docker puede construir la imagen.
3. El contenedor inicia.
4. `/health` responde correctamente.

Actualmente no se publica a un proveedor externo: no se requieren pagos ni
credenciales. La persona responsable descarga el artefacto `entrega-<version>-<sha>`
y decide cuándo cargar o desplegar la imagen en el entorno acordado.

## Riesgos y decisiones de arquitectura

### Riesgos identificados

1. **Almacenamiento no disponible:** una falla de H2 impediría operaciones de
   usuarios y proyectos.
2. **Divergencia entre backend y interfaz:** cambios incompatibles podrían
   romper el recorrido principal aunque Java compile.

### Riesgo prioritario y decision

Se priorizó el almacenamiento. El proyecto separa las operaciones persistentes
en `RepositorioJDBC` y expone `/health` para comprobar una consulta `SELECT 1`.
Las pruebas de integración usan una base H2 en memoria y no dependen de archivos
del usuario.

**Beneficio:** permite detectar pérdida de disponibilidad sin conocer detalles
internos y ayuda a investigar el contenedor.

**Costo o limitación:** `/health` comprueba solo el almacenamiento configurado;
no ofrece un despliegue distribuido ni garantiza la disponibilidad de servicios
externos. H2 sigue siendo adecuado para este alcance, no para replicacion o
particionamiento entre varias instancias.

Las responsabilidades se separan en interfaz HTTP, autenticacion/sesiones,
servicios de dominio y repositorio JDBC. Esto limita el codigo repetido y permite
probar las reglas sin iniciar el servidor, aunque agrega clases y conversiones
que un programa mucho más pequeño no necesitaría.

## Pruebas y control de calidad

Las pruebas cubren entradas validas, rechazos y casos limite:

| Grupo | Ejemplos cubiertos | Riesgo protegido |
|---|---|---|
| Proyecto | Progreso sin tareas, 33.33 %, 100 % | Cálculos incorrectos |
| Finalización | Sin tareas, tareas pendientes, proyecto completado | Cambio de estado inválido |
| Integración HTTP | Registro y recorrido completo con API | Fallos entre componentes |
| Aislamiento | Usuario consulta proyecto ajeno | Acceso a datos privados |
| Observabilidad | `/health` con H2 disponible | Falta de información ante una degradación |

Ante una prueba fallida, GitHub marca el job como fallido y impide avanzar a los
artefactos obligatorios. Ante un error de salud, el contenedor temporal se
termina y el paso imprime `docker logs hito-ci` o `docker logs hito-entrega`.
No se deshabilitan pruebas para ocultar fallos.

## Trabajo con Pull Requests

Los cambios relevantes deben llegar mediante una rama y Pull Request. La plantilla
[.github/pull_request_template.md](.github/pull_request_template.md) exige explicar
el problema, cambios, comprobación, resultado esperado y aspectos técnicos.

Todo PR debe incluir una observación técnica de otra persona del equipo y una
respuesta o ajuste antes de combinarlo. Las ramas locales o cambios directos sin
revisión no demuestran la colaboración requerida.

