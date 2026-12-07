import io.javalin.Javalin;
import io.javalin.http.Handler;
import io.javalin.http.staticfiles.Location;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AplicacionWeb {
    private final ServicioProyectos proyectos;
    private final ServicioAutenticacion autenticacion;
    private final ServicioSesiones sesiones;

    private AplicacionWeb(ServicioProyectos proyectos, ServicioAutenticacion autenticacion,
                          ServicioSesiones sesiones) {
        this.proyectos = proyectos;
        this.autenticacion = autenticacion;
        this.sesiones = sesiones;
    }

    public static Javalin crear(ServicioProyectos proyectos, ServicioAutenticacion autenticacion,
                               ServicioSesiones sesiones) {
        AplicacionWeb web = new AplicacionWeb(proyectos, autenticacion, sesiones);
        return Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            config.routes.get("/", ctx -> ctx.redirect("/index.html"));

            config.routes.get("/health", web.manejar(ctx -> {
                boolean disponible = web.proyectosDisponible();
                ctx.status(disponible ? 200 : 503);
                ctx.json(Map.of(
                        "estado", disponible ? "ok" : "degradado",
                        "baseDatos", disponible ? "disponible" : "no disponible"));
            }));

            config.routes.post("/api/registro", web.manejar(ctx -> {
                SolicitudRegistro solicitud = ctx.bodyAsClass(SolicitudRegistro.class);
                Usuario usuario = web.autenticacion.registrar(
                        solicitud.nombre(), solicitud.correo(), solicitud.contrasena());
                web.iniciarCookie(ctx, usuario.getId());
                ctx.status(201).json(new RespuestaUsuario(usuario.getId(), usuario.getNombre(), usuario.getCorreo()));
            }));

            config.routes.post("/api/login", web.manejar(ctx -> {
                SolicitudLogin solicitud = ctx.bodyAsClass(SolicitudLogin.class);
                Usuario usuario = web.autenticacion.iniciarSesion(solicitud.correo(), solicitud.contrasena());
                web.iniciarCookie(ctx, usuario.getId());
                ctx.json(new RespuestaUsuario(usuario.getId(), usuario.getNombre(), usuario.getCorreo()));
            }));

            config.routes.post("/api/logout", web.manejar(ctx -> {
                web.sesiones.eliminar(ctx.cookie(ServicioSesiones.NOMBRE_COOKIE));
                web.expirarCookie(ctx);
                ctx.status(204);
            }));

            config.routes.get("/api/sesion", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                ctx.json(Map.of("id", usuarioId));
            }));

            config.routes.get("/api/proyectos", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                ctx.json(web.proyectos.listar(usuarioId).stream().map(RespuestaProyecto::desde).toList());
            }));

            config.routes.post("/api/proyectos", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                SolicitudProyecto solicitud = ctx.bodyAsClass(SolicitudProyecto.class);
                Proyecto proyecto = web.proyectos.crear(usuarioId, solicitud.nombre(), solicitud.descripcion());
                ctx.status(201).json(RespuestaProyecto.desde(proyecto));
            }));

            config.routes.get("/api/proyectos/{id}", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                Proyecto proyecto = web.proyectos.obtener(usuarioId, web.idRuta(ctx, "id"));
                ctx.json(RespuestaProyecto.desde(proyecto));
            }));

            config.routes.post("/api/proyectos/{id}/tareas", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                SolicitudTarea solicitud = ctx.bodyAsClass(SolicitudTarea.class);
                Proyecto proyecto = web.proyectos.agregarTarea(usuarioId, web.idRuta(ctx, "id"),
                        solicitud.titulo(), solicitud.fechaLimite());
                ctx.status(201).json(RespuestaProyecto.desde(proyecto));
            }));

            config.routes.put("/api/proyectos/{id}/tareas/{tareaId}", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                SolicitudTarea solicitud = ctx.bodyAsClass(SolicitudTarea.class);
                EstadoTarea estado = web.leerEstado(solicitud.estado());
                Proyecto proyecto = web.proyectos.actualizarTarea(
                        usuarioId,
                        web.idRuta(ctx, "id"),
                        web.idRuta(ctx, "tareaId"),
                        solicitud.titulo(),
                        solicitud.fechaLimite(),
                        estado);
                ctx.json(RespuestaProyecto.desde(proyecto));
            }));

            config.routes.delete("/api/proyectos/{id}/tareas/{tareaId}", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                web.proyectos.eliminarTarea(
                        usuarioId, web.idRuta(ctx, "id"), web.idRuta(ctx, "tareaId"));
                ctx.status(204);
            }));

            config.routes.post("/api/proyectos/{id}/avances", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                SolicitudAvance solicitud = ctx.bodyAsClass(SolicitudAvance.class);
                Proyecto proyecto = web.proyectos.agregarAvance(
                        usuarioId, web.idRuta(ctx, "id"), solicitud.nota());
                ctx.status(201).json(RespuestaProyecto.desde(proyecto));
            }));

            config.routes.post("/api/proyectos/{id}/finalizar", web.manejar(ctx -> {
                long usuarioId = web.usuarioAutenticado(ctx);
                Proyecto proyecto = web.proyectos.finalizar(usuarioId, web.idRuta(ctx, "id"));
                ctx.json(RespuestaProyecto.desde(proyecto));
            }));

            config.routes.get("/api/<ruta>", ctx ->
                    ctx.status(404).json(Map.of("mensaje", "No se encontró la ruta solicitada.")));
        });
    }

    private boolean proyectosDisponible() {
        return proyectos.verificarConexion();
    }

    private long usuarioAutenticado(io.javalin.http.Context ctx) {
        Long usuarioId = sesiones.buscarUsuario(ctx.cookie(ServicioSesiones.NOMBRE_COOKIE));
        if (usuarioId == null) {
            throw new NoAutorizadoException("Inicia sesión para continuar.");
        }
        return usuarioId;
    }

    private void iniciarCookie(io.javalin.http.Context ctx, long usuarioId) {
        String token = sesiones.crear(usuarioId);
        String cookie = ServicioSesiones.NOMBRE_COOKIE + "=" + token
                + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=" + ServicioSesiones.DURACION_SEGUNDOS;
        if (Boolean.parseBoolean(System.getenv().getOrDefault("COOKIE_SECURE", "false"))) {
            cookie += "; Secure";
        }
        ctx.header("Set-Cookie", cookie);
    }

    private void expirarCookie(io.javalin.http.Context ctx) {
        ctx.header("Set-Cookie",
                ServicioSesiones.NOMBRE_COOKIE + "=; Path=/; HttpOnly; SameSite=Lax; Max-Age=0");
    }

    private long idRuta(io.javalin.http.Context ctx, String nombre) {
        try {
            return Long.parseLong(ctx.pathParam(nombre));
        } catch (NumberFormatException error) {
            throw new ReglaException("El identificador solicitado no es válido.");
        }
    }

    private EstadoTarea leerEstado(String estado) {
        try {
            return EstadoTarea.valueOf(estado);
        } catch (RuntimeException error) {
            throw new ReglaException("Selecciona un estado válido para la tarea.");
        }
    }

    private Handler manejar(Handler controlador) {
        return ctx -> {
            try {
                controlador.handle(ctx);
            } catch (ReglaException error) {
                ctx.status(409).json(Map.of("mensaje", error.getMessage()));
            } catch (NoEncontradoException error) {
                ctx.status(404).json(Map.of("mensaje", error.getMessage()));
            } catch (NoAutorizadoException error) {
                ctx.status(401).json(Map.of("mensaje", error.getMessage()));
            } catch (ErrorAlmacenamientoException error) {
                ctx.status(503).json(Map.of("mensaje", "El almacenamiento no está disponible."));
            } catch (IllegalArgumentException error) {
                ctx.status(400).json(Map.of("mensaje", "Los datos enviados no son válidos."));
            }
        };
    }

    public record SolicitudRegistro(String nombre, String correo, String contrasena) {
    }

    public record SolicitudLogin(String correo, String contrasena) {
    }

    public record SolicitudProyecto(String nombre, String descripcion) {
    }

    public record SolicitudTarea(String titulo, String fechaLimite, String estado) {
    }

    public record SolicitudAvance(String nota) {
    }

    public record RespuestaUsuario(long id, String nombre, String correo) {
    }

    public record RespuestaTarea(long id, String titulo, String fechaLimite, String estado) {
        private static RespuestaTarea desde(Tarea tarea) {
            return new RespuestaTarea(
                    tarea.getId(), tarea.getTitulo(), tarea.getFechaLimite(),
                    tarea.getEstado().name());
        }
    }

    public record RespuestaAvance(long id, String fecha, String nota) {
        private static final DateTimeFormatter FORMATO_FECHA =
                DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("es"));

        private static RespuestaAvance desde(Avance avance) {
            String fecha = LocalDateTime.parse(avance.getFecha()).format(FORMATO_FECHA);
            return new RespuestaAvance(avance.getId(), fecha, avance.getNota());
        }
    }

    public record RespuestaProyecto(long id, String nombre, String descripcion, boolean finalizado,
                                    BigDecimal progreso, long completadas, int total,
                                    List<RespuestaTarea> tareas, List<RespuestaAvance> avances) {
        private static RespuestaProyecto desde(Proyecto proyecto) {
            return new RespuestaProyecto(
                    proyecto.getId(),
                    proyecto.getNombre(),
                    proyecto.getDescripcion(),
                    proyecto.isFinalizado(),
                    proyecto.calcularProgreso(),
                    proyecto.contarCompletadas(),
                    proyecto.getTareas().size(),
                    proyecto.getTareas().stream().map(RespuestaTarea::desde).toList(),
                    proyecto.getAvances().stream().map(RespuestaAvance::desde).toList());
        }
    }
}
