import java.time.LocalDateTime;

public abstract class Cita {

	private LocalDateTime fechaHora;
	private int duracionMin;
	private EstadoCita estado;

	public void cancelar() {
		// TODO - implement Cita.cancelar
		throw new UnsupportedOperationException();
	}

	public void reprogramar() {
		// TODO - implement Cita.reprogramar
		throw new UnsupportedOperationException();
	}

}
