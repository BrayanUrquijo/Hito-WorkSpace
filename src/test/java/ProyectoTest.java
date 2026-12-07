import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProyectoTest {
    @Test
    void progresoSinTareasEsCeroYNoDividePorCero() {
        Proyecto proyecto = crearProyecto(List.of());

        assertEquals(0, proyecto.calcularProgreso().doubleValue());
    }

    @Test
    void progresoConUnaDeTresTareasEs33Punto33PorCiento() {
        Proyecto proyecto = crearProyecto(List.of(
                tarea(1, EstadoTarea.COMPLETADA),
                tarea(2, EstadoTarea.PENDIENTE),
                tarea(3, EstadoTarea.EN_PROGRESO)));

        assertEquals(33.33, proyecto.calcularProgreso().doubleValue());
    }

    @Test
    void progresoConTodasLasTareasCompletadasEs100PorCiento() {
        Proyecto proyecto = crearProyecto(List.of(
                tarea(1, EstadoTarea.COMPLETADA),
                tarea(2, EstadoTarea.COMPLETADA),
                tarea(3, EstadoTarea.COMPLETADA)));

        assertEquals(100.0, proyecto.calcularProgreso().doubleValue());
    }

    @Test
    void noPermiteFinalizarSiQuedanTareasPendientes() {
        Proyecto proyecto = crearProyecto(List.of(
                tarea(1, EstadoTarea.COMPLETADA),
                tarea(2, EstadoTarea.PENDIENTE),
                tarea(3, EstadoTarea.PENDIENTE)));

        ReglaException error = assertThrows(ReglaException.class, proyecto::finalizar);

        assertEquals("No se puede finalizar: faltan 2 tarea(s) por completar.", error.getMessage());
        assertFalse(proyecto.isFinalizado());
    }

    @Test
    void noPermiteFinalizarUnProyectoSinTareas() {
        Proyecto proyecto = crearProyecto(List.of());

        ReglaException error = assertThrows(ReglaException.class, proyecto::finalizar);

        assertEquals("Agrega al menos una tarea antes de finalizar.", error.getMessage());
    }

    @Test
    void permiteFinalizarYDejaElProyectoEnSoloLectura() {
        Proyecto proyecto = crearProyecto(List.of(tarea(1, EstadoTarea.COMPLETADA)));

        proyecto.finalizar();

        assertTrue(proyecto.isFinalizado());
        assertThrows(ReglaException.class,
                () -> proyecto.agregarTarea(tarea(2, EstadoTarea.PENDIENTE)));
        assertThrows(ReglaException.class,
                () -> proyecto.registrarAvance(new Avance(1, "hoy", "nota")));
    }

    private Proyecto crearProyecto(List<Tarea> tareas) {
        return new Proyecto(1, 1, "Proyecto", "", false, tareas, List.of());
    }

    private Tarea tarea(long id, EstadoTarea estado) {
        return new Tarea(id, "Tarea " + id, null, estado);
    }
}
