import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

public class Doctor extends Empleado {

    private final Collection<CitaDiagnostico> citasDiagnostico;
    private Especialidad especialidad;

    protected Doctor() {
        super();
        this.citasDiagnostico = new ArrayList<>();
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
        this.citasDiagnostico = new ArrayList<>();
        this.especialidad = especialidad;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    private void setEspecialidad(Especialidad esp) {
        especialidad = esp;
    }

    void registrarCitaDiagnostico(CitaDiagnostico cita) {
        citasDiagnostico.add(cita);
    }

    public Collection<CitaDiagnostico> getCitasDiagnostico() {
        return List.copyOf(citasDiagnostico);
    }

    public void realizarDiagnostico(CitaDiagnostico c, HistorialClinico h, Diagnostico d) {
        c.marcarCompletada();
        h.registrarDiagnostico(d);
    }

}