package hospital;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * [RF-06][RF-07] Crea citas de tratamiento:
 *  - sala de urgencias si la patología es grave (ALTA), sala normal en caso contrario;
 *  - personal mínimo; si la patología exige especialidad, al menos un doctor de ella;
 *    si no, enfermeros o médicos cualesquiera.
 */
public class CitaTratamientoFactory extends CitaFactory {
    private final Paciente paciente;
    private final Patologia patologia;
    private final int personalMinimo;

    public CitaTratamientoFactory(Paciente paciente, Patologia patologia, int personalMinimo) {
        this.paciente = paciente;
        this.patologia = patologia;
        this.personalMinimo = Math.max(1, personalMinimo);
    }

    @Override
    public Cita crearCita(int duracionMin) {
        depurarColas();                                              // [RF-08]
        boolean urgente = patologia.getUrgencia() == Urgencia.ALTA;  // [RF-07]
        Date t = inicioBusqueda();
        for (int i = 0; i < HORIZONTE_PASOS; i++, t = siguiente(t)) {
            if(!pacienteLibre(paciente, t, duracionMin)) continue; // Comprobamos que el paciente esté libre
            Sala sala = buscarSalaLibre(t, duracionMin, urgente);
            if (sala == null) continue;
            List<Empleado> equipo = seleccionarPersonal(GestorEmpleados.getInstancia().buscarDisponibles(t, duracionMin));
            if (equipo == null) continue;
            CitaTratamiento c = new CitaTratamiento(t, duracionMin, sala, paciente, personalMinimo, equipo);
            sala.añadirCita(c);                                      // encolar en sala y personal [RF-08]
            for (Empleado e : equipo) e.asignarCita(c);
            return c;
        }
        throw sinHueco();
    }

    /** Devuelve el equipo que cumple los requisitos o null si con los disponibles no se puede. */
    private List<Empleado> seleccionarPersonal(List<Empleado> disponibles) {
        List<Empleado> equipo = new ArrayList<>();
        Especialidad req = patologia.getEspecialidadRequerida();
        if (req != Especialidad.SIN_ESPECIALIDAD) {                  // [RF-06] doctor especialista
            Doctor esp = null;
            for (Empleado e : disponibles)
                if (!esMismoPaciente(e) && e instanceof Doctor && ((Doctor) e).getEspecialidad() == req) { esp = (Doctor) e; break; }
            if (esp == null) return null;
            equipo.add(esp);
        }
        for (Empleado e : disponibles)                               // completar: primero enfermeros...
            if (equipo.size() < personalMinimo && !equipo.contains(e) && !esMismoPaciente(e) && e instanceof Enfermero) equipo.add(e);
        for (Empleado e : disponibles)                               // ...después médicos cualesquiera
            if (equipo.size() < personalMinimo && !equipo.contains(e) && !esMismoPaciente(e) && e instanceof Doctor) equipo.add(e);
        return equipo.size() >= personalMinimo ? equipo : null;
    }

    private boolean esMismoPaciente(Empleado e) {
        return e != null && paciente != null && e.getDni() != null && e.getDni().equalsIgnoreCase(paciente.getDni());
    }
}
