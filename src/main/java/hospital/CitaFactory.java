package hospital;

import java.util.Calendar;
import java.util.Date;

/**
 * [RF-09][RF-11] FACTORY METHOD. Cada subclase crea un tipo de cita ejecutando un
 * algoritmo que: (1) depura las colas de salas y empleados, (2) busca el primer hueco
 * en que haya sala adecuada y personal adecuado, (3) crea la cita y la encola.
 * Esta clase aporta los pasos comunes.
 */
public abstract class CitaFactory {
    /** Granularidad de huecos y horizonte máximo de búsqueda. */
    protected static final int PASO_MIN = 30;
    protected static final int HORIZONTE_PASOS = 48 * 60;   // 60 días en pasos de 30 min

    public abstract Cita crearCita(int duracionMin);

    /** [RF-08] Elimina de todas las colas las citas realizadas o canceladas. */
    protected void depurarColas() {
        for (Sala s : GestorSalas.getInstancia().getSalas()) s.depurarCitas();
        for (Empleado e : GestorEmpleados.getInstancia().getEmpleados()) e.depurarCitas();
    }

    /** Próxima media hora a partir de ahora. */
    protected Date inicioBusqueda() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.MINUTE, PASO_MIN - (c.get(Calendar.MINUTE) % PASO_MIN));
        return c.getTime();
    }

    protected Date siguiente(Date d) { return new Date(d.getTime() + PASO_MIN * 60000L); }

    /**
     * Primera sala libre del tipo pedido. [RF-07] urgencias=true → solo SalaUrgencias;
     * urgencias=false → solo salas normales.
     */
    protected Sala buscarSalaLibre(Date inicio, int minutos, boolean urgencias) {
        for (Sala s : GestorSalas.getInstancia().getSalas()) {
            if ((s instanceof SalaUrgencias) == urgencias && s.estaLibre(inicio, minutos)) return s;
        }
        return null;
    }

    /** Comprobamos que el paciente esté libre*/
    protected boolean pacienteLibre(Paciente paciente, Date inicio, int minutos) {
        long ini = inicio.getTime();
        if(minutos == 0) throw new IllegalArgumentException("La duracion de la cita debe ser mayor que cero");
        long fin = ini + minutos * 60000L;
        for (Cita c : paciente.getCitas()) {
            if (c.getEstado() == EstadoCita.CANCELADA) continue;   // las canceladas no cuentan
            long iniOtra = c.getFechaHora().getTime();
            long finOtra = iniOtra + c.getDuracionMin() * 60000L;
            if (ini < finOtra && fin > iniOtra) return false;
        }
        return true;
    }

    protected IllegalStateException sinHueco() {
        return new IllegalStateException("No se encontró hueco con sala y personal adecuados");
    }
}
