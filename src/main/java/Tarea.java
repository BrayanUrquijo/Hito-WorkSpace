import java.time.LocalDate;

public class Tarea {
    private final long id;
    private String titulo;
    private String fechaLimite;
    private EstadoTarea estado;

    public Tarea(long id, String titulo, String fechaLimite, EstadoTarea estado) {
        this.id = id;
        this.titulo = validarTexto(titulo, "El título de la tarea es obligatorio.");
        this.fechaLimite = validarFecha(fechaLimite);
        this.estado = estado == null ? EstadoTarea.PENDIENTE : estado;
    }

    public void actualizar(String nuevoTitulo, String nuevaFechaLimite, EstadoTarea nuevoEstado) {
        titulo = validarTexto(nuevoTitulo, "El título de la tarea es obligatorio.");
        fechaLimite = validarFecha(nuevaFechaLimite);
        if (nuevoEstado == null) {
            throw new ReglaException("Selecciona un estado válido para la tarea.");
        }
        estado = nuevoEstado;
    }

    private static String validarTexto(String texto, String mensaje) {
        if (texto == null || texto.isBlank()) {
            throw new ReglaException(mensaje);
        }
        return texto.trim();
    }

    private static String validarFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(fecha).toString();
        } catch (RuntimeException error) {
            throw new ReglaException("La fecha límite debe tener el formato AAAA-MM-DD.");
        }
    }

    public long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getFechaLimite() {
        return fechaLimite;
    }

    public EstadoTarea getEstado() {
        return estado;
    }
}
