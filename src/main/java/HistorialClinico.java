import java.time.LocalDate;
import java.util.*;

public class HistorialClinico {

	Paciente paciente;
	Collection<Diagnostico> diagnosticos;
	private String numeroHistoria;
	private Date fechaApertura;

	private static final Set<String> usados = new HashSet<>();
	private static final Random random = new Random();

	private static String generarNumero() {
		String numero;
		do {
			numero = "HC-" + String.format("%08d", random.nextInt(100_000_000));
		} while (!usados.add(numero));   // add devuelve false si ya existía
		return numero;
	}

	public HistorialClinico(Paciente p) {
		this.paciente = p;
		this.diagnosticos = new ArrayList<>();
		this.fechaApertura = new Date();
		this.numeroHistoria = generarNumero();
	}

	public List<Patologia> getPatologiasActivas() {
		return diagnosticos.stream()
				.filter(d -> d.getFechaFin() == null
						|| !d.getFechaFin().before(new Date()))
				.map(Diagnostico::getPatologia)
				.distinct()
				.toList();
	}

	public List<Patologia> getPatologiasPasadas() {
		return diagnosticos.stream()
				.filter(d -> d.getFechaFin() != null
						&& d.getFechaFin().after(new Date()))
				.map(Diagnostico::getPatologia)
				.distinct()
				.toList();
	}

	/**
	 * 
	 * @param d
	 */
	public void registrarDiagnostico(Diagnostico d) {
		// TODO - implement HistorialClinico.registrarDiagnostico
		throw new UnsupportedOperationException();
	}



	/**
	 * 
	 * @param p
	 */
	public boolean tieneActiva(Patologia p) {
		// TODO - implement HistorialClinico.tieneActiva
		throw new UnsupportedOperationException();
	}

	@Override
	public String toString() {
		return "|| Historial Clinico de " + this.paciente.getNombre() + "||" + "Apertura en: " + this.fechaApertura + "Diagnosticos:" + this.diagnosticos;
	}

}