import java.time.LocalDateTime;

public abstract class Cita {

	Paciente paciente;
	Sala sala;
	private LocalDateTime fechaHora;
	private int duracionMin;
	private EstadoCita estado;

	public void cancelar() {
		// TODO - implement Cita.cancelar
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param fechaHora
	 */
	public void reprogramar(LocalDateTime fechaHora) {
		// TODO - implement Cita.reprogramar
		throw new UnsupportedOperationException();
	}

}
