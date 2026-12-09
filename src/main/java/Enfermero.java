import java.util.Date;

public class Enfermero extends Empleado {

	private String unidad;

	public Enfermero(
		    String idEmpleado,
		    Date fechaAlta,
		    String dni,
		    String nombre,
		    String apellidos,
		    Date fechaNacimiento,
		    String telefono,
		    String unidad) {
		super(idEmpleado, fechaAlta, dni, nombre, apellidos, fechaNacimiento, telefono);
		this.unidad = unidad;
	}

	public String getUnidad() {
		return unidad;
	}

	private void setUnidad(String unidad) {
		this.unidad = unidad;
	}


	public void atenderCita(CitaTratamiento c) {
		c.marcarCompletada();
	}
}