public class Avance {
    private final long id;
    private final String fecha;
    private final String nota;

    public Avance(long id, String fecha, String nota) {
        this.id = id;
        this.fecha = fecha;
        if (nota == null || nota.isBlank()) {
            throw new ReglaException("Escribe una nota para registrar el avance.");
        }
        this.nota = nota.trim();
    }

    public long getId() {
        return id;
    }

    public String getFecha() {
        return fecha;
    }

    public String getNota() {
        return nota;
    }
}
