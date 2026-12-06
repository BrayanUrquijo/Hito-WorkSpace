public class Usuario {
    private final long id;
    private final String nombre;
    private final String correo;
    private final String hashContrasena;

    public Usuario(long id, String nombre, String correo, String hashContrasena) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.hashContrasena = hashContrasena;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getHashContrasena() {
        return hashContrasena;
    }
}
