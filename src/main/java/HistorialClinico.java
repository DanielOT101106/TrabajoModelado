import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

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
        } while (!usados.add(numero));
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
                .filter(d -> d.getEstado() == EstadoEnfermedad.ACTIVA
                        || d.getEstado() == EstadoEnfermedad.CRONICA)
                .map(Diagnostico::getPatologia)
                .distinct()
                .toList();
    }

	public ArrayList<Diagnostico> getDiagnosticos() {
		return new ArrayList<>(diagnosticos);
	}

	public List<Patologia> getPatologiasPasadas() {
		return diagnosticos.stream()
				.filter(d -> d.getEstado() == EstadoEnfermedad.SUPERADA
	                    && d.getFechaFin() != null)
				.map(Diagnostico::getPatologia)
                .distinct()
				.toList();
	}

	/**
	 * 
	 * @param d
	 */
    public void registrarDiagnostico(Diagnostico d) {
        validarDiagnostico(d);
        if (diagnosticos.stream().anyMatch(actual -> actual == d)) {
            return;
        }
        this.diagnosticos.add(d);
    }

    void validarDiagnostico(Diagnostico d) {
        if (d == null || d.historial != this) {
            throw new IllegalArgumentException(
                    "El diagnóstico debe pertenecer a este historial");
        }
        if (d.citadDiagnostico.getPaciente() != null
                && d.citadDiagnostico.getPaciente() != paciente) {
            throw new IllegalArgumentException(
                    "La cita y el historial deben pertenecer al mismo paciente");
        }
        if (diagnosticos.stream().anyMatch(actual -> actual == d)) {
            return;
        }
        boolean activa = d.getEstado() == EstadoEnfermedad.ACTIVA
                || d.getEstado() == EstadoEnfermedad.CRONICA;
        if (activa && diagnosticos.stream().anyMatch(actual ->
                (actual.getEstado() == EstadoEnfermedad.ACTIVA
                        || actual.getEstado() == EstadoEnfermedad.CRONICA)
                        && actual.getPatologia().equals(d.getPatologia()))) {
            throw new IllegalArgumentException(
                    "El historial ya contiene un diagnóstico activo de esa patología");
        }
        LocalDate fechaAperturaLocal = ReglasDominio.aFechaLocal(fechaApertura);
        if (fechaAperturaLocal.isBefore(
                ReglasDominio.aFechaLocal(paciente.getFechaNacimiento()))
                || fechaAperturaLocal.isAfter(ReglasDominio.aFechaLocal(d.getFecha()))) {
            throw new IllegalArgumentException(
                    "La fecha de apertura debe quedar entre el nacimiento y el diagnóstico");
        }
    }



	/**
	 * 
	 * @param p
	 */
    public boolean tieneActiva(Patologia p) {
        return getPatologiasActivas().contains(p);
    }

	@Override
    public String toString() {
        return "|| Historial Clinico de " + this.paciente.getNombre()
                + "||" + "Apertura en: " + this.fechaApertura
                + "Diagnosticos:" + this.diagnosticos;
    }

	@Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HistorialClinico hc)) {
            return false;
        }
        return Objects.equals(numeroHistoria, hc.numeroHistoria);
    }

	@Override
    public int hashCode() {
        return Objects.hash(numeroHistoria);
    }

}