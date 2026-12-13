package hospital;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** [RF-11] SINGLETON: gestor de empleados del hospital. */
public class GestorEmpleados {
    private static GestorEmpleados instancia;
    private final List<Empleado> empleados = new ArrayList<>();

    private GestorEmpleados() { }

    public static GestorEmpleados getInstancia() {
        if (instancia == null) instancia = new GestorEmpleados();
        return instancia;
    }
    public Empleado buscarEmpleado(String dni) {
        for (Empleado e : empleados) if (e.getDni().equals(dni)) return e;
        return null;
    }
    public void añadirEmpleado(Empleado e) {
        if (!empleados.contains(e)) {
            // idEmpleadoUnico: ningún otro empleado tiene el mismo idEmpleado
            // (se comprueba antes de añadir para no dejar un duplicado en la lista)
            for (Empleado otro : empleados)
                assert otro.getIdEmpleado() == null || !otro.getIdEmpleado().equals(e.getIdEmpleado())
                        : "idEmpleadoUnico: idEmpleado repetido (" + e.getIdEmpleado() + ") entre " + otro + " y " + e;
            empleados.add(e);
        }
    }

    /** Empleados sin citas programadas que solapen con [fechaInicio, fechaInicio+minutos). */
    public List<Empleado> buscarDisponibles(Date fechaInicio, int minutos) {
        List<Empleado> res = new ArrayList<>();
        for (Empleado e : empleados) if (e.estaDisponible(fechaInicio, minutos)) res.add(e);
        return res;
    }
    /** Auxiliar para depurar colas. */
    public List<Empleado> getEmpleados() { return new ArrayList<>(empleados); }
}
