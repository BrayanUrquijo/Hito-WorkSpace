import java.util.List;

public class ServicioProyectos {
    private final RepositorioJDBC repositorio;

    public ServicioProyectos(RepositorioJDBC repositorio) {
        this.repositorio = repositorio;
    }

    public List<Proyecto> listar(long usuarioId) {
        return repositorio.listarProyectos(usuarioId);
    }

    public Proyecto obtener(long usuarioId, long proyectoId) {
        return repositorio.obtenerProyecto(usuarioId, proyectoId);
    }

    public Proyecto crear(long usuarioId, String nombre, String descripcion) {
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 160) {
            throw new ReglaException("El nombre del proyecto es obligatorio y no debe superar 160 caracteres.");
        }
        if (descripcion != null && descripcion.length() > 2000) {
            throw new ReglaException("La descripción no debe superar 2000 caracteres.");
        }
        return repositorio.crearProyecto(usuarioId, nombre, descripcion);
    }

    public Proyecto agregarTarea(long usuarioId, long proyectoId, String titulo, String fechaLimite) {
        validarTituloTarea(titulo);
        return repositorio.agregarTarea(usuarioId, proyectoId, titulo, fechaLimite);
    }

    public Proyecto actualizarTarea(long usuarioId, long proyectoId, long tareaId,
                                    String titulo, String fechaLimite, EstadoTarea estado) {
        validarTituloTarea(titulo);
        return repositorio.actualizarTarea(usuarioId, proyectoId, tareaId, titulo, fechaLimite, estado);
    }

    public Proyecto eliminarTarea(long usuarioId, long proyectoId, long tareaId) {
        return repositorio.eliminarTarea(usuarioId, proyectoId, tareaId);
    }

    public Proyecto agregarAvance(long usuarioId, long proyectoId, String nota) {
        if (nota == null || nota.isBlank() || nota.trim().length() > 2000) {
            throw new ReglaException("La nota de avance es obligatoria y no debe superar 2000 caracteres.");
        }
        return repositorio.registrarAvance(usuarioId, proyectoId, nota);
    }

    public Proyecto finalizar(long usuarioId, long proyectoId) {
        return repositorio.finalizarProyecto(usuarioId, proyectoId);
    }

    public boolean verificarConexion() {
        return repositorio.verificarConexion();
    }

    private void validarTituloTarea(String titulo) {
        if (titulo == null || titulo.isBlank() || titulo.trim().length() > 300) {
            throw new ReglaException("El título de la tarea es obligatorio y no debe superar 300 caracteres.");
        }
    }
}
