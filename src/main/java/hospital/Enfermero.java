package hospital;

import java.util.Date;

/** Apoyo en tratamientos; puede dirigirlos si la patología no requiere especialista. [RF-06] */
public class Enfermero extends Empleado {
    public Enfermero(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono,
                     String idEmpleado, Date fechaAlta) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono, idEmpleado, fechaAlta);
    }
}
