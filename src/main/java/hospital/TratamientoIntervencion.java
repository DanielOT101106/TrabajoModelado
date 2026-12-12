package hospital;

import java.util.List;

/**
 * [RF-06] Estrategia 2: pide una cita de tratamiento acorde a la patología
 * (mínimo de personal, especialista si procede, sala de urgencias si es grave).
 *
 * NOTA DE DISEÑO: para decidir sala y especialidad hace falta conocer la patología.
 * Se añade un segundo constructor que la recibe (propuesto en el enunciado). El
 * constructor del diagrama se mantiene: en ese caso se usa la patología del último
 * diagnóstico activo del paciente.
 */
public class TratamientoIntervencion implements InterfazTratamiento {
    public static final int DURACION_MIN = 60;   // duración no especificada: se fija 60 min
    private final int minimoPersonal;
    private final Patologia patologia;           // puede ser null (constructor del diagrama)

    public TratamientoIntervencion(int minimoPersonal) { this(minimoPersonal, null); }

    public TratamientoIntervencion(int minimoPersonal, Patologia patologia) {
        this.minimoPersonal = minimoPersonal;
        this.patologia = patologia;
    }

    @Override
    public void aplicar(Paciente p) {
        Patologia pat = patologia;
        if (pat == null) {
            List<Diagnostico> act = p.getHistorial().getDiagnosticosActivos();
            if (act.isEmpty()) throw new IllegalStateException("El paciente no tiene diagnósticos activos");
            pat = act.get(act.size() - 1).getPatologia();
        }
        Cita c = new CitaTratamientoFactory(p, pat, minimoPersonal).crearCita(DURACION_MIN);   // [RF-09]
        p.añadirCita(c);
    }
}
