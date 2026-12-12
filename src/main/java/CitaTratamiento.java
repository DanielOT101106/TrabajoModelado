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
    }
    public int getPersonalNecesario() { return personalNecesario; }
    public List<Empleado> getEmpleados() { return Collections.unmodifiableList(empleados); }

    @Override public String toString() { return "CitaTratamiento " + super.toString() + ", personal " + empleados; }
}
