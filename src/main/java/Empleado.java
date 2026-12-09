import java.util.Collection;
import java.util.Date;

public abstract class Empleado extends Persona {

    Collection<CitaTratamiento> citasTratamiento;
    private String idEmpleado;
    private Date fechaAlta;

    protected Empleado() {
        super();
    }

    public Empleado(
            String idEmpleado,
            Date fechaAlta,
            String dni,
            String nombre,
            String apellidos,
            Date fechaNacimiento,
            String telefono) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono);
        this.idEmpleado = idEmpleado;
        this.fechaAlta = fechaAlta;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    private void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getIdEmpleado() {
        return idEmpleado;
    }

    private void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
}