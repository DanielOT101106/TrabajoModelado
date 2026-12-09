import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

public class CitaTratamiento extends Cita {

    private Tratamiento tratamiento;
    private Collection<Empleado> empleados;

    public CitaTratamiento() {
        super();
        this.empleados = new ArrayList<>();
    }

    public CitaTratamiento(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin,
            Tratamiento tratamiento,
            Collection<Empleado> empleados) {
        super(paciente, sala, fechaHora, duracionMin);
        this.tratamiento = tratamiento;
        this.empleados = empleados != null
                ? new ArrayList<>(empleados)
                : new ArrayList<>();
    }

    public void asignarEmpleado(Empleado empleado) {
        if (empleado != null) {
            this.empleados.add(empleado);
        }
    }

    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(Tratamiento tratamiento) {
        this.tratamiento = tratamiento;
    }

    public Collection<Empleado> getEmpleados() {
        return empleados;
    }

    public void finalizarTratamiento() {
        this.marcarCompletada();
    }
}
