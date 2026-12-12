package hospital;

import java.util.Date;

/** [RF-02][RF-03] Crea citas de diagnóstico: sala normal + un doctor disponible. */
public class CitaDiagnosticoFactory extends CitaFactory {
    private final Paciente paciente;

    public CitaDiagnosticoFactory(Paciente paciente) { this.paciente = paciente; }

    @Override
    public Cita crearCita(int duracionMin) {
        depurarColas();                                              // [RF-08]
        Date t = inicioBusqueda();
        for (int i = 0; i < HORIZONTE_PASOS; i++, t = siguiente(t)) {
            if(!pacienteLibre(paciente, t, duracionMin)) continue; // Comprobamos que el paciente esté libre
            Sala sala = buscarSalaLibre(t, duracionMin, false);      // diagnóstico en sala normal
            if (sala == null) continue;
            for (Empleado e : GestorEmpleados.getInstancia().buscarDisponibles(t, duracionMin)) {
                if (e instanceof Doctor && !e.getDni().equals(paciente.getDni())) {                           // [RF-03] solo un doctor
                    CitaDiagnostico c = new CitaDiagnostico(t, duracionMin, sala, paciente, (Doctor) e);
                    sala.añadirCita(c);                              // encolar en sala y doctor [RF-08]
                    e.asignarCita(c);
                    return c;
                }
            }
        }
        throw sinHueco();
    }
}
