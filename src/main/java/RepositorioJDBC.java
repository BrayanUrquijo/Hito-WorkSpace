import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RepositorioJDBC {
    private static final Logger REGISTRO = Logger.getLogger(RepositorioJDBC.class.getName());
    private final String urlBaseDatos;

    public RepositorioJDBC(String urlBaseDatos) {
        this.urlBaseDatos = urlBaseDatos;
        crearTablas();
    }

    public boolean verificarConexion() {
        try (Connection conexion = DriverManager.getConnection(urlBaseDatos);
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("SELECT 1");
            return true;
        } catch (SQLException error) {
            REGISTRO.log(Level.WARNING, "No se pudo verificar la conexión a la base de datos.", error);
            return false;
        }
    }

    public Usuario registrarUsuario(String nombre, String correo, String hashContrasena) {
        return ejecutar(conexion -> {
            String sql = "INSERT INTO usuarios (nombre, correo, hash_contrasena) VALUES (?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                sentencia.setString(1, nombre);
                sentencia.setString(2, correo);
                sentencia.setString(3, hashContrasena);
                sentencia.executeUpdate();
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    claves.next();
                    return new Usuario(claves.getLong(1), nombre, correo, hashContrasena);
                }
            } catch (SQLException error) {
                if ("23505".equals(error.getSQLState())) {
                    throw new ReglaException("Ya existe una cuenta con ese correo electrónico.");
                }
                throw error;
            }
        });
    }

    public Optional<Usuario> buscarUsuarioPorCorreo(String correo) {
        return ejecutar(conexion -> {
            String sql = "SELECT id, nombre, correo, hash_contrasena FROM usuarios WHERE correo = ?";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, correo);
                try (ResultSet resultado = sentencia.executeQuery()) {
                    if (!resultado.next()) {
                        return Optional.empty();
                    }
                    return Optional.of(new Usuario(
                            resultado.getLong("id"),
                            resultado.getString("nombre"),
                            resultado.getString("correo"),
                            resultado.getString("hash_contrasena")));
                }
            }
        });
    }

    public Proyecto crearProyecto(long usuarioId, String nombre, String descripcion) {
        return ejecutar(conexion -> {
            String sql = "INSERT INTO proyectos (usuario_id, nombre, descripcion) VALUES (?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                sentencia.setLong(1, usuarioId);
                sentencia.setString(2, nombre);
                sentencia.setString(3, descripcion);
                sentencia.executeUpdate();
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    claves.next();
                    return leerProyecto(conexion, usuarioId, claves.getLong(1));
                }
            }
        });
    }

    public List<Proyecto> listarProyectos(long usuarioId) {
        return ejecutar(conexion -> {
            List<Long> ids = new ArrayList<>();
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "SELECT id FROM proyectos WHERE usuario_id = ? ORDER BY id DESC")) {
                sentencia.setLong(1, usuarioId);
                try (ResultSet resultado = sentencia.executeQuery()) {
                    while (resultado.next()) {
                        ids.add(resultado.getLong(1));
                    }
                }
            }
            List<Proyecto> proyectos = new ArrayList<>();
            for (long id : ids) {
                proyectos.add(leerProyecto(conexion, usuarioId, id));
            }
            return proyectos;
        });
    }

    public Proyecto obtenerProyecto(long usuarioId, long proyectoId) {
        return ejecutar(conexion -> leerProyecto(conexion, usuarioId, proyectoId));
    }

    public Proyecto agregarTarea(long usuarioId, long proyectoId, String titulo, String fechaLimite) {
        return ejecutar(conexion -> {
            Proyecto proyecto = leerProyecto(conexion, usuarioId, proyectoId);
            proyecto.agregarTarea(new Tarea(0, titulo, fechaLimite, EstadoTarea.PENDIENTE));
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO tareas (proyecto_id, titulo, fecha_limite, estado) VALUES (?, ?, ?, ?)")) {
                sentencia.setLong(1, proyectoId);
                sentencia.setString(2, titulo.trim());
                sentencia.setString(3, fechaLimite);
                sentencia.setString(4, EstadoTarea.PENDIENTE.name());
                sentencia.executeUpdate();
            }
            return leerProyecto(conexion, usuarioId, proyectoId);
        });
    }

    public Proyecto actualizarTarea(long usuarioId, long proyectoId, long tareaId,
                                    String titulo, String fechaLimite, EstadoTarea estado) {
        return ejecutar(conexion -> {
            Proyecto proyecto = leerProyecto(conexion, usuarioId, proyectoId);
            proyecto.comprobarAbierto();
            Tarea tarea = proyecto.buscarTarea(tareaId);
            tarea.actualizar(titulo, fechaLimite, estado);
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "UPDATE tareas SET titulo = ?, fecha_limite = ?, estado = ? " +
                            "WHERE id = ? AND proyecto_id = ?")) {
                sentencia.setString(1, tarea.getTitulo());
                sentencia.setString(2, tarea.getFechaLimite());
                sentencia.setString(3, tarea.getEstado().name());
                sentencia.setLong(4, tareaId);
                sentencia.setLong(5, proyectoId);
                sentencia.executeUpdate();
            }
            return leerProyecto(conexion, usuarioId, proyectoId);
        });
    }

    public Proyecto eliminarTarea(long usuarioId, long proyectoId, long tareaId) {
        return ejecutar(conexion -> {
            Proyecto proyecto = leerProyecto(conexion, usuarioId, proyectoId);
            proyecto.eliminarTarea(tareaId);
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "DELETE FROM tareas WHERE id = ? AND proyecto_id = ?")) {
                sentencia.setLong(1, tareaId);
                sentencia.setLong(2, proyectoId);
                sentencia.executeUpdate();
            }
            return leerProyecto(conexion, usuarioId, proyectoId);
        });
    }

    public Proyecto registrarAvance(long usuarioId, long proyectoId, String nota) {
        return ejecutar(conexion -> {
            Proyecto proyecto = leerProyecto(conexion, usuarioId, proyectoId);
            proyecto.registrarAvance(new Avance(0, "", nota));
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO avances (proyecto_id, nota, creado_en) VALUES (?, ?, ?)")) {
                sentencia.setLong(1, proyectoId);
                sentencia.setString(2, nota.trim());
                sentencia.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                sentencia.executeUpdate();
            }
            return leerProyecto(conexion, usuarioId, proyectoId);
        });
    }

    public Proyecto finalizarProyecto(long usuarioId, long proyectoId) {
        return ejecutar(conexion -> {
            Proyecto proyecto = leerProyecto(conexion, usuarioId, proyectoId);
            proyecto.finalizar();
            String sql = "UPDATE proyectos SET finalizado = TRUE WHERE id = ? AND usuario_id = ? " +
                    "AND finalizado = FALSE " +
                    "AND EXISTS (SELECT 1 FROM tareas WHERE proyecto_id = ?) " +
                    "AND NOT EXISTS (SELECT 1 FROM tareas WHERE proyecto_id = ? AND estado <> 'COMPLETADA')";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setLong(1, proyectoId);
                sentencia.setLong(2, usuarioId);
                sentencia.setLong(3, proyectoId);
                sentencia.setLong(4, proyectoId);
                if (sentencia.executeUpdate() != 1) {
                    throw new ReglaException("No se pudo finalizar el proyecto con el estado actual de sus tareas.");
                }
            }
            return leerProyecto(conexion, usuarioId, proyectoId);
        });
    }

    private Proyecto leerProyecto(Connection conexion, long usuarioId, long proyectoId) throws SQLException {
        String nombre;
        String descripcion;
        boolean finalizado;
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT nombre, descripcion, finalizado FROM proyectos WHERE id = ? AND usuario_id = ?")) {
            sentencia.setLong(1, proyectoId);
            sentencia.setLong(2, usuarioId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new NoEncontradoException("No se encontró el proyecto.");
                }
                nombre = resultado.getString("nombre");
                descripcion = resultado.getString("descripcion");
                finalizado = resultado.getBoolean("finalizado");
            }
        }

        List<Tarea> tareas = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT id, titulo, fecha_limite, estado FROM tareas WHERE proyecto_id = ? ORDER BY id")) {
            sentencia.setLong(1, proyectoId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    tareas.add(new Tarea(
                            resultado.getLong("id"),
                            resultado.getString("titulo"),
                            resultado.getString("fecha_limite"),
                            EstadoTarea.valueOf(resultado.getString("estado"))));
                }
            }
        }

        List<Avance> avances = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT id, nota, creado_en FROM avances WHERE proyecto_id = ? ORDER BY creado_en DESC, id DESC")) {
            sentencia.setLong(1, proyectoId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    avances.add(new Avance(
                            resultado.getLong("id"),
                            resultado.getTimestamp("creado_en").toLocalDateTime().toString(),
                            resultado.getString("nota")));
                }
            }
        }
        return new Proyecto(proyectoId, usuarioId, nombre, descripcion, finalizado, tareas, avances);
    }

    private void crearTablas() {
        ejecutar(conexion -> {
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute("""
                        CREATE TABLE IF NOT EXISTS usuarios (
                            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                            nombre VARCHAR(120) NOT NULL,
                            correo VARCHAR(254) NOT NULL UNIQUE,
                            hash_contrasena VARCHAR(100) NOT NULL
                        )
                        """);
                sentencia.execute("""
                        CREATE TABLE IF NOT EXISTS proyectos (
                            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                            usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
                            nombre VARCHAR(160) NOT NULL,
                            descripcion VARCHAR(2000) NOT NULL DEFAULT '',
                            finalizado BOOLEAN NOT NULL DEFAULT FALSE
                        )
                        """);
                sentencia.execute("""
                        CREATE TABLE IF NOT EXISTS tareas (
                            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                            proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
                            titulo VARCHAR(300) NOT NULL,
                            fecha_limite DATE,
                            estado VARCHAR(20) NOT NULL
                        )
                        """);
                sentencia.execute("""
                        CREATE TABLE IF NOT EXISTS avances (
                            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                            proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
                            nota VARCHAR(2000) NOT NULL,
                            creado_en TIMESTAMP NOT NULL
                        )
                        """);
            }
            return null;
        });
    }

    private <T> T ejecutar(Operacion<T> operacion) {
        try (Connection conexion = DriverManager.getConnection(urlBaseDatos)) {
            return operacion.ejecutar(conexion);
        } catch (SQLException error) {
            REGISTRO.log(Level.SEVERE, "Error de acceso al almacenamiento.", error);
            throw new ErrorAlmacenamientoException("No se pudo acceder al almacenamiento.", error);
        }
    }

    @FunctionalInterface
    private interface Operacion<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }
}
