package hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;

/**
 * Empleado con especialidad. Además de su cola de tratamientos (heredada) tiene una
 * cola de citas de diagnóstico, pues solo un doctor dirige un diagnóstico. [RF-03]
 */
public class Doctor extends Empleado {
    private Especialidad especialidad;
    private final List<CitaDiagnostico> citasDiagnostico = new ArrayList<>();

    public Doctor(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono,
                  String idEmpleado, Date fechaAlta, Especialidad especialidad) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono, idEmpleado, fechaAlta);
        this.especialidad = especialidad;
    }

    public Especialidad getEspecialidad() { return especialidad; }

    @Override
    public void asignarCita(Cita c) {
        if (c instanceof CitaDiagnostico) citasDiagnostico.add((CitaDiagnostico) c);
        else super.asignarCita(c);
    }

    /** Tratamientos + diagnósticos: la disponibilidad (en Empleado) considera ambas. */
    @Override
    public List<Cita> getCitas() {
        List<Cita> todas = super.getCitas();
        todas.addAll(citasDiagnostico);
        return todas;
    }

    @Override
    public void depurarCitas() {
        super.depurarCitas();
        citasDiagnostico.removeIf(c -> !c.estaActiva());
    }
}
