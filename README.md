# Hito-WorkSpace

Aplicacion web para planificar proyectos, organizar tareas y registrar avances.

## Proposito

El proyecto ofrece una interfaz para presentar la aplicacion y organizar la experiencia de trabajo. La implementacion se completa progresivamente con autenticacion, gestion de proyectos, persistencia y ejecucion local.

## Pagina de inicio

La interfaz comienza con la pagina de inicio y su base visual.

- `src/main/resources/public/index.html`: contenido de la pagina.
- `src/main/resources/public/assets/css/inicio.css`: estilos de la pagina.
- `src/main/resources/public/assets/js/inicio.js`: interacciones iniciales.

## Acceso de usuarios

Se agregan las pantallas de registro e inicio de sesion, con sus estilos y scripts separados. En este punto los formularios forman parte de la interfaz; el servidor y la autenticacion se implementan despues.

- `registro/index.html` y `assets/js/registro.js`: formulario de registro.
- `iniciar-sesion/index.html` y `assets/js/iniciar-sesion.js`: formulario de acceso.
- `assets/css/registro.css` y `assets/css/iniciar-sesion.css`: estilos correspondientes.

## Panel de proyectos

El panel incorpora la vista de proyectos, tareas y avances. La interfaz queda organizada en paginas HTML con recursos CSS y JavaScript separados.

- `panel/index.html`: estructura del panel.
- `assets/css/panel.css`: estilos del panel.
- `assets/js/panel.js`: interacciones de la vista.

## Interfaz integrada

La interfaz incluye inicio, registro, inicio de sesion y panel. `assets/js/api.js` centraliza las solicitudes HTTP que conectaran las pantallas con el backend. Las paginas y recursos estaticos se agrupan bajo `src/main/resources/public/`.

## Base del backend

Se incorpora Maven y Java 21 para el servidor. La organizacion del backend se establece alrededor de un punto de entrada, rutas web, servicios, modelos y persistencia:

- `HitoWorkSpace.java`: inicio y conexion de los componentes.
- `AplicacionWeb.java`: rutas HTTP y entrega de recursos estaticos.
- `ServicioAutenticacion.java` y `ServicioSesiones.java`: identidad y sesiones.
- `ServicioProyectos.java`: operaciones y reglas de proyectos.
- `RepositorioJDBC.java`: persistencia relacional.
- `Usuario.java`, `Proyecto.java`, `Tarea.java` y `Avance.java`: modelos del dominio.

Esta estructura permite ubicar cada responsabilidad mientras se desarrolla el servidor.

## Dominio

Se definen las entidades y reglas de negocio para usuarios, proyectos, tareas y avances. `EstadoTarea.java` concentra los estados validos; las excepciones del dominio representan errores de reglas, autorizacion, almacenamiento y busqueda.

## Persistencia

`RepositorioJDBC.java` crea el esquema y realiza operaciones JDBC sobre H2. La aplicacion usa una base local en archivos, configurable mediante `DB_URL`; por defecto los datos se guardan bajo `data/hito-workspace`.

## Servicios y API

`ServicioAutenticacion.java` gestiona registro y acceso, `ServicioSesiones.java` administra sesiones en memoria y `ServicioProyectos.java` aplica las reglas de proyectos, tareas y avances. `AplicacionWeb.java` conecta esos servicios con la API HTTP.

Las rutas principales incluyen `/api/registro`, `/api/login`, `/api/sesion`, `/api/proyectos` y las operaciones de tareas, avances y finalizacion.

## Pruebas

Las pruebas cubren reglas del dominio en `src/test/java/ProyectoTest.java` y operaciones HTTP en `src/test/java/AplicacionIntegracionTest.java`. Ejecuta `mvn test` desde la carpeta del proyecto.

## Backend integrado

El backend conecta la interfaz, las rutas HTTP, los servicios, las reglas del dominio y H2. Las contrasenas se protegen con BCrypt; las sesiones usan una cookie `HttpOnly` y vencen despues de ocho horas.

## Ejecucion con contenedores

`Dockerfile` construye la aplicacion y `compose.yaml` la ejecuta localmente en el puerto 7070, con almacenamiento persistente para H2. Usa `docker compose up -d --build` para construir e iniciar, y `docker compose down` para detener sin borrar la base.

## Configuracion local

`.env.example` documenta valores de configuracion de ejemplo. Los archivos `.env` reales y los datos locales no deben compartirse ni agregarse al repositorio; `.gitignore` y `.dockerignore` ayudan a excluirlos.

## Administracion de H2

`scripts/gestionar_bd.py` permite abrir H2 Shell con el volumen usado por Docker Compose. Requiere Python 3 y Docker Desktop. En H2 Shell, termina las consultas con `;` y escribe `exit` para salir.

## Uso y API

Para desarrollo local, ejecuta `mvn test` y `mvn exec:java`; la aplicacion se sirve en `http://localhost:7070/`. Con Docker Compose, crea `.env` desde `.env.example` y ejecuta `docker compose up -d --build`.

La API ofrece autenticacion, consulta de sesion y operaciones de proyectos, tareas, avances y finalizacion. Los datos se almacenan localmente con H2. Neon y PostgreSQL aun no estan integrados.

Las contrasenas se almacenan con BCrypt. Las sesiones viven en memoria y se invalidan al reiniciar el servidor. No incluyas credenciales, claves ni datos personales en archivos compartidos.
