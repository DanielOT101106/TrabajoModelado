import java.util.*;

public class Doctor extends Empleado {

	Collection<CitaDiagnostico> citasDiagnostico;
	private Especialidad especialidad;

	public Doctor(String idEmpleado, Date fechaAlta, String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono, Especialidad especialidad) {
		super(idEmpleado, fechaAlta, dni, nombre, apellidos, fechaNacimiento, telefono);
		this.especialidad = especialidad;
	}

	public Especialidad getEspecialidad() {
		return especialidad;
	}

	private void setEspecialidad(Especialidad esp){
		especialidad = esp;
	}

	/**
	 * 
	 * @param c
	 * @param h
	 */
	public void realizarDiagnostico(CitaDiagnostico c, HistorialClinico h, Diagnostico d) {
		c.marcarCompletada();
		h.registrarDiagnostico(d);
	}

}