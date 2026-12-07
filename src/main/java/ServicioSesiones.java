import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

public class ServicioSesiones {
    public static final String NOMBRE_COOKIE = "hito_workspace_session";
    public static final long DURACION_SEGUNDOS = 8 * 60 * 60;

    private final SecureRandom generadorAleatorio = new SecureRandom();
    private final ConcurrentHashMap<String, Sesion> sesiones = new ConcurrentHashMap<>();

    public String crear(long usuarioId) {
        byte[] bytes = new byte[32];
        generadorAleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesiones.put(token, new Sesion(usuarioId, Instant.now().plusSeconds(DURACION_SEGUNDOS)));
        return token;
    }

    public Long buscarUsuario(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Sesion sesion = sesiones.get(token);
        if (sesion == null) {
            return null;
        }
        if (Instant.now().isAfter(sesion.expiraEn())) {
            sesiones.remove(token);
            return null;
        }
        return sesion.usuarioId();
    }

    public void eliminar(String token) {
        if (token != null) {
            sesiones.remove(token);
        }
    }

    private record Sesion(long usuarioId, Instant expiraEn) {
    }
}
