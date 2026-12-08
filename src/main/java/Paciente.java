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

	public void SolicitarCitaTratamiento() {
		// TODO - implementar a futuro cuando los constructores de cada tipo de cita esten hechos
		throw new UnsupportedOperationException();
	}

	public void SolicitarCitaDiagnostico() {
		// TODO - implement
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