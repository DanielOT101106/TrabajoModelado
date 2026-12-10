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
                .toList();
    }

	public ArrayList<Diagnostico> getDiagnosticos() {
		return (ArrayList<Diagnostico>) diagnosticos;
	}

	public List<Patologia> getPatologiasPasadas() {
        Date ahora = new Date();
		return diagnosticos.stream()
				.filter(d -> d.getEstado() == EstadoEnfermedad.SUPERADA
                        && d.getFechaFin() != null
                        && !d.getFechaFin().after(ahora))
				.map(Diagnostico::getPatologia)
				.toList();
	}

	/**
	 * 
	 * @param d
	 */
    public void registrarDiagnostico(Diagnostico d) {
        this.diagnosticos.add(d);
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