import java.text.ParseException;
import java.util.*;

public class Paciente extends Persona {

	HistorialClinico historial;
	Collection<Cita> citas;

	public Paciente(String dni, String nombre, String apellidos, String fechaDeNacimiento, String telefono) {
		super(dni, nombre, apellidos, Fechas.parsear(fechaDeNacimiento), telefono);
		this.historial = new HistorialClinico(this);
		this.citas = new ArrayList<>();
	}

	public void SolicitarCita() {
		// TODO - implement Paciente.SolicitarCita
		throw new UnsupportedOperationException();
	}

	public HistorialClinico getHistorial() {
		return historial;
	}

	@Override
	public String toString() {
		return "Paciente{" + super.toString() + ", citas=" + citas.size() + "}";
	}

}