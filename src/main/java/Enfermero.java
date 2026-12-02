import java.util.Date;

public class Enfermero extends Empleado {

	private String unidad;

	public Enfermero(String idEmpleado, Date fechaAlta, String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono, String unidad) {
		super(idEmpleado, fechaAlta, dni, nombre, apellidos, fechaNacimiento, telefono);
		this.unidad = unidad;
	}

	public String getUnidad() {
		return unidad;
	}

	private void setUnidad(String unidad) {
		this.unidad = unidad;
	}


	/**
	 * 
	 * @param c
	 */
	public void atenderCita(CitaTratamiento c) {
		// TODO - implement Enfermero.atenderCita
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param t
	 */
	public void administrarMedicacion(Tratamiento t) {
		// TODO - implement Enfermero.administrarMedicacion
		throw new UnsupportedOperationException();
	}

}