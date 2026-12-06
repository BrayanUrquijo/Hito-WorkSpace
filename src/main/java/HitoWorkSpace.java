import java.nio.file.Files;
import java.nio.file.Path;

public class HitoWorkSpace {
    public static void main(String[] args) throws Exception {
        String urlBaseDatos = System.getenv().getOrDefault(
                "DB_URL",
                "jdbc:h2:file:./data/hito-workspace;DB_CLOSE_ON_EXIT=FALSE");
        if (urlBaseDatos.startsWith("jdbc:h2:file:")) {
            Files.createDirectories(Path.of("data"));
        }

        RepositorioJDBC repositorio = new RepositorioJDBC(urlBaseDatos);
        ServicioProyectos servicioProyectos = new ServicioProyectos(repositorio);
        ServicioAutenticacion servicioAutenticacion = new ServicioAutenticacion(repositorio);
        ServicioSesiones servicioSesiones = new ServicioSesiones();
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "7070"));

        AplicacionWeb.crear(servicioProyectos, servicioAutenticacion, servicioSesiones)
                .start(puerto);
        System.out.println("Hito-WorkSpace disponible en http://localhost:" + puerto);
    }
}
