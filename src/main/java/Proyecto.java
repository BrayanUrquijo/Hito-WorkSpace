import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Proyecto {
    private final long id;
    private final long usuarioId;
    private final String nombre;
    private final String descripcion;
    private boolean finalizado;
    private final List<Tarea> tareas;
    private final List<Avance> avances;

    public Proyecto(long id, long usuarioId, String nombre, String descripcion,
                    boolean finalizado, List<Tarea> tareas, List<Avance> avances) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaException("El nombre del proyecto es obligatorio.");
        }
        this.id = id;
        this.usuarioId = usuarioId;
        this.nombre = nombre.trim();
        this.descripcion = descripcion == null ? "" : descripcion.trim();
        this.finalizado = finalizado;
        this.tareas = new ArrayList<>(tareas);
        this.avances = new ArrayList<>(avances);
    }

    public BigDecimal calcularProgreso() {
        if (tareas.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }
        long completadas = contarCompletadas();
        return BigDecimal.valueOf(completadas * 100.0 / tareas.size())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public long contarCompletadas() {
        return tareas.stream()
                .filter(tarea -> tarea.getEstado() == EstadoTarea.COMPLETADA)
                .count();
    }

    public void comprobarAbierto() {
        if (finalizado) {
            throw new ReglaException("El proyecto finalizado está en modo de solo lectura.");
        }
    }

    public void agregarTarea(Tarea tarea) {
        comprobarAbierto();
        tareas.add(tarea);
    }

    public Tarea buscarTarea(long tareaId) {
        return tareas.stream()
                .filter(tarea -> tarea.getId() == tareaId)
                .findFirst()
                .orElseThrow(() -> new NoEncontradoException("No se encontró la tarea."));
    }

    public void eliminarTarea(long tareaId) {
        comprobarAbierto();
        if (!tareas.removeIf(tarea -> tarea.getId() == tareaId)) {
            throw new NoEncontradoException("No se encontró la tarea.");
        }
    }

    public void registrarAvance(Avance avance) {
        comprobarAbierto();
        avances.add(0, avance);
    }

    public void finalizar() {
        comprobarAbierto();
        if (tareas.isEmpty()) {
            throw new ReglaException("Agrega al menos una tarea antes de finalizar.");
        }
        long pendientes = tareas.size() - contarCompletadas();
        if (pendientes > 0) {
            throw new ReglaException(
                    "No se puede finalizar: faltan " + pendientes + " tarea(s) por completar.");
        }
        finalizado = true;
    }

    public long getId() {
        return id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isFinalizado() {
        return finalizado;
    }

    public List<Tarea> getTareas() {
        return List.copyOf(tareas);
    }

    public List<Avance> getAvances() {
        return List.copyOf(avances);
    }
}
