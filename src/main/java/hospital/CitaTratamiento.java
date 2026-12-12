package hospital;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Cita de tratamiento con un mínimo de personal. [RF-06]
 * El personal es una lista (ver nota de diseño: personalNecesario puede ser > 1).
 */
public class CitaTratamiento extends Cita {
    private final int personalNecesario;
    private final List<Empleado> empleados;

    CitaTratamiento(Date fechaHora, int duracionMin, Sala sala, Paciente paciente,
                    int personalNecesario, List<Empleado> empleados) {
        super(fechaHora, duracionMin, sala, paciente);
        this.personalNecesario = personalNecesario;
        this.empleados = new ArrayList<>(empleados);

        for (Empleado e : this.empleados) {
            // empleadoNoEsElPropioPaciente: ningún empleado comparte dni con el paciente de la cita
            assert !e.getDni().equals(getPaciente().getDni())
                    : "empleadoNoEsElPropioPaciente: " + e + " es el propio paciente";

            // empleadoSinCitasTratamientoSolapadas: el empleado no tiene otro tratamiento no cancelado a la misma fechaHora
            for (Cita c : e.getCitas())
                assert c == this || !(c instanceof CitaTratamiento) || c.getEstado() == EstadoCita.CANCELADA
                        || c.getFechaHora().getTime() != getFechaHora().getTime()
                        : "empleadoSinCitasTratamientoSolapadas: " + e + " ya tiene un tratamiento a las " + getFechaHora();
        }
    }
    public int getPersonalNecesario() { return personalNecesario; }
    public List<Empleado> getEmpleados() { return Collections.unmodifiableList(empleados); }

    @Override public String toString() { return "CitaTratamiento " + super.toString() + ", personal " + empleados; }
}
