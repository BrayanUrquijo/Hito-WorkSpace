import org.mindrot.jbcrypt.BCrypt;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class ServicioAutenticacion {
    private static final Pattern FORMATO_CORREO =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final RepositorioJDBC repositorio;

    public ServicioAutenticacion(RepositorioJDBC repositorio) {
        this.repositorio = repositorio;
    }

    public Usuario registrar(String nombre, String correo, String contrasena) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaException("Escribe tu nombre completo.");
        }
        if (nombre.trim().length() > 120) {
            throw new ReglaException("El nombre no debe superar 120 caracteres.");
        }
        String correoNormalizado = normalizarCorreo(correo);
        validarContrasena(contrasena);
        String hash = BCrypt.hashpw(contrasena, BCrypt.gensalt(12));
        return repositorio.registrarUsuario(nombre.trim(), correoNormalizado, hash);
    }

    public Usuario iniciarSesion(String correo, String contrasena) {
        String correoNormalizado = normalizarCorreo(correo);
        if (contrasena == null || contrasena.isBlank()) {
            throw new ReglaException("Escribe tu contraseña.");
        }
        Usuario usuario = repositorio.buscarUsuarioPorCorreo(correoNormalizado)
                .orElseThrow(() -> new NoAutorizadoException("Correo o contraseña incorrectos."));
        if (!BCrypt.checkpw(contrasena, usuario.getHashContrasena())) {
            throw new NoAutorizadoException("Correo o contraseña incorrectos.");
        }
        return usuario;
    }

    private String normalizarCorreo(String correo) {
        if (correo == null || !FORMATO_CORREO.matcher(correo.trim()).matches()) {
            throw new ReglaException("Escribe un correo electrónico válido.");
        }
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < 8) {
            throw new ReglaException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ReglaException("La contraseña no debe superar 72 bytes UTF-8.");
        }
    }
}
