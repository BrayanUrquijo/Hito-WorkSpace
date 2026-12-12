import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AplicacionIntegracionTest {
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void informaDisponibilidadCuandoLaBaseDeDatosResponde() throws Exception {
        RepositorioJDBC repositorio = new RepositorioJDBC("jdbc:h2:mem:health;DB_CLOSE_DELAY=-1");
        var aplicacion = AplicacionWeb.crear(
                new ServicioProyectos(repositorio),
                new ServicioAutenticacion(repositorio),
                new ServicioSesiones());

        JavalinTest.test(aplicacion, (servidor, cliente) -> {
            var respuesta = cliente.get("/health");

            assertEquals(200, respuesta.code());
            JsonNode cuerpo = json.readTree(respuesta.body().string());
            assertEquals("ok", cuerpo.path("estado").asText());
            assertEquals("disponible", cuerpo.path("baseDatos").asText());
        });
    }

    @Test
    void registraUsuarioYCompletaElFlujoDeProyectoConLaApi() throws Exception {
        RepositorioJDBC repositorio = new RepositorioJDBC("jdbc:h2:mem:flujo;DB_CLOSE_DELAY=-1");
        var aplicacion = AplicacionWeb.crear(
                new ServicioProyectos(repositorio),
                new ServicioAutenticacion(repositorio),
                new ServicioSesiones());

        JavalinTest.test(aplicacion, (servidor, cliente) -> {
            cliente.setOrigin("http://127.0.0.1:" + servidor.port());
            var registro = cliente.post("/api/registro",
                    new AplicacionWeb.SolicitudRegistro("Ana Ejemplo", "ana@example.com", "clave-segura-123"));
            assertEquals(201, registro.code());
            String cookie = registro.headers().get("Set-Cookie").get(0).split(";", 2)[0];

            var crearProyecto = cliente.post("/api/proyectos",
                    new AplicacionWeb.SolicitudProyecto("Proyecto de prueba", ""),
                    solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(201, crearProyecto.code());
            long proyectoId = leerId(crearProyecto.body().string());

            var agregarTarea = cliente.post("/api/proyectos/" + proyectoId + "/tareas",
                    new AplicacionWeb.SolicitudTarea("Primera tarea", null, null),
                    solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(201, agregarTarea.code());
            JsonNode proyectoConTarea = json.readTree(agregarTarea.body().string());
            long tareaId = proyectoConTarea.path("tareas").get(0).path("id").asLong();

            var registrarAvance = cliente.post("/api/proyectos/" + proyectoId + "/avances",
                    new AplicacionWeb.SolicitudAvance("Se agregó la primera tarea."),
                    solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(201, registrarAvance.code());
            JsonNode proyectoConAvance = json.readTree(registrarAvance.body().string());
            assertEquals("Se agregó la primera tarea.", proyectoConAvance.path("avances").get(0).path("nota").asText());
            assertTrue(proyectoConAvance.path("avances").get(0).path("fecha").asText().length() > 0);

            var rechazo = cliente.post("/api/proyectos/" + proyectoId + "/finalizar",
                    Map.of(), solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(409, rechazo.code());
            assertTrue(rechazo.body().string().contains("faltan 1 tarea(s)"));

            var completarTarea = cliente.put(
                    "/api/proyectos/" + proyectoId + "/tareas/" + tareaId,
                    new AplicacionWeb.SolicitudTarea("Primera tarea", null, "COMPLETADA"),
                    solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(200, completarTarea.code());

            var finalizar = cliente.post("/api/proyectos/" + proyectoId + "/finalizar",
                    Map.of(), solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(200, finalizar.code());
            assertTrue(finalizar.body().string().contains("\"finalizado\":true"));

            var cerrarSesion = cliente.post("/api/logout", Map.of(),
                    solicitud -> solicitud.header("Cookie", cookie));
            assertEquals(204, cerrarSesion.code());
            assertEquals(401, cliente.get("/api/sesion").code());

            var iniciarSesion = cliente.post("/api/login",
                    new AplicacionWeb.SolicitudLogin("ana@example.com", "clave-segura-123"));
            assertEquals(200, iniciarSesion.code());
            String cookieNueva = iniciarSesion.headers().get("Set-Cookie").get(0).split(";", 2)[0];
            assertEquals(200, cliente.get("/api/sesion",
                    solicitud -> solicitud.header("Cookie", cookieNueva)).code());
        });
    }

    @Test
    void usuarioNoPuedeConsultarProyectosDeOtraCuenta() throws Exception {
        RepositorioJDBC repositorio = new RepositorioJDBC("jdbc:h2:mem:aislamiento;DB_CLOSE_DELAY=-1");
        var aplicacion = AplicacionWeb.crear(
                new ServicioProyectos(repositorio),
                new ServicioAutenticacion(repositorio),
                new ServicioSesiones());

        JavalinTest.test(aplicacion, (servidor, cliente) -> {
            cliente.setOrigin("http://127.0.0.1:" + servidor.port());
            var registroAna = cliente.post("/api/registro",
                    new AplicacionWeb.SolicitudRegistro("Ana", "ana2@example.com", "clave-segura-123"));
            String cookieAna = registroAna.headers().get("Set-Cookie").get(0).split(";", 2)[0];
            var proyecto = cliente.post("/api/proyectos",
                    new AplicacionWeb.SolicitudProyecto("Proyecto privado", ""),
                    solicitud -> solicitud.header("Cookie", cookieAna));
            long proyectoId = leerId(proyecto.body().string());

            var registroLuis = cliente.post("/api/registro",
                    new AplicacionWeb.SolicitudRegistro("Luis", "luis@example.com", "clave-segura-456"));
            String cookieLuis = registroLuis.headers().get("Set-Cookie").get(0).split(";", 2)[0];
            var respuesta = cliente.get("/api/proyectos/" + proyectoId,
                    solicitud -> solicitud.header("Cookie", cookieLuis));

            assertEquals(404, respuesta.code());
        });
    }

    private long leerId(String contenido) throws Exception {
        return json.readTree(contenido).path("id").asLong();
    }
}
