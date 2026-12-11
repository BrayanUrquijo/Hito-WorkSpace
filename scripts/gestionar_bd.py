import subprocess
import sys
from pathlib import Path


CARPETA_PROYECTO = Path(__file__).resolve().parent.parent


def gestionar_base_datos():
    try:
        estado = subprocess.run(
            ["docker", "compose", "ps", "-q", "app"],
            cwd=CARPETA_PROYECTO,
            check=True,
            capture_output=True,
            text=True,
        )
        aplicacion_activa = bool(estado.stdout.strip())

        if aplicacion_activa:
            print("Deteniendo la aplicación para liberar la base de datos...")
            subprocess.run(
                ["docker", "compose", "stop", "app"],
                cwd=CARPETA_PROYECTO,
                check=True,
            )

        print("H2 Shell está listo. Escribe consultas SQL terminadas en ;")
        print("Al escribir exit, la aplicación se reiniciará si estaba activa.")

        try:
            resultado = subprocess.run(
                [
                    "docker",
                    "compose",
                    "run",
                    "--rm",
                    "--no-deps",
                    "--entrypoint",
                    "java",
                    "app",
                    "-cp",
                    "/app/dependency/h2-2.5.252.jar",
                    "org.h2.tools.Shell",
                    "-url",
                    "jdbc:h2:file:/app/data/hito-workspace;DB_CLOSE_ON_EXIT=FALSE",
                ],
                cwd=CARPETA_PROYECTO,
                check=False,
            )
        finally:
            if aplicacion_activa:
                print("Reiniciando la aplicación...")
                subprocess.run(
                    ["docker", "compose", "start", "app"],
                    cwd=CARPETA_PROYECTO,
                    check=True,
                )

        return resultado.returncode
    except FileNotFoundError:
        print(
            "No se encontró Docker. Abre Docker Desktop e inténtalo de nuevo.",
            file=sys.stderr,
        )
        return 1
    except subprocess.CalledProcessError as error:
        if error.stderr:
            print(error.stderr.strip(), file=sys.stderr)
        else:
            print(f"Falló el comando de Docker: {error.cmd}", file=sys.stderr)
        return error.returncode or 1


if __name__ == "__main__":
    sys.exit(gestionar_base_datos())
