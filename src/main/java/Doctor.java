import java.util.Collection;
import java.util.Date;

public class Doctor extends Empleado {

    Collection<CitaDiagnostico> citasDiagnostico;
    private Especialidad especialidad;

    protected Doctor() {
        super();
    }

    public Doctor(
            String idEmpleado,
            Date fechaAlta,
            String dni,
            String nombre,
            String apellidos,
            Date fechaNacimiento,
            String telefono,
            Especialidad especialidad) {
        super(idEmpleado, fechaAlta, dni, nombre, apellidos, fechaNacimiento, telefono);
        this.especialidad = especialidad;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    private void setEspecialidad(Especialidad esp) {
        especialidad = esp;
    }

    public void realizarDiagnostico(CitaDiagnostico c, HistorialClinico h, Diagnostico d) {
        c.marcarCompletada();
        h.registrarDiagnostico(d);
    }

}