import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class GestorEmpleados {

    private static GestorEmpleados instancia;
    private final Collection<Empleado> empleados;

    private GestorEmpleados() {
        this.empleados = new ArrayList<>();
    }

    public static GestorEmpleados getInstancia() {
        if (instancia == null) {
            instancia = new GestorEmpleados();
        }
        return instancia;
    }

    public void anadirEmpleado(Empleado empleado) {
        if (empleado == null) {
            throw new IllegalArgumentException("El empleado no puede ser nulo");
        }
        if (empleado.getIdEmpleado() == null || empleado.getIdEmpleado().isBlank()) {
            throw new IllegalArgumentException("El empleado debe tener un identificador");
        }
        boolean idExistente = empleados.stream()
                .anyMatch(actual -> Objects.equals(
                        actual.getIdEmpleado(), empleado.getIdEmpleado()));
        if (idExistente) {
            throw new IllegalArgumentException("Ya existe un empleado con ese identificador");
        }
        empleados.add(empleado);
    }

    public List<Empleado> buscarDisponibles(LocalDateTime fechaHora, int duracionMin) {
        return empleados.stream()
                .filter(empleado -> empleado.estaDisponible(fechaHora, duracionMin))
                .toList();
    }

    public List<Doctor> buscarDoctoresDisponibles(LocalDateTime fechaHora, int duracionMin) {
        return empleados.stream()
                .filter(Doctor.class::isInstance)
                .map(Doctor.class::cast)
                .filter(doctor -> doctor.estaDisponible(fechaHora, duracionMin))
                .toList();
    }

    public List<Empleado> getEmpleados() {
        return new ArrayList<>(empleados);
    }
}
