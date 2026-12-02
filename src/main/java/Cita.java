import java.time.LocalDateTime;

public enum EstadoCita {
	PROGRAMADA,
	REALIZADA,
	CANCELADA
}

public abstract class Cita {

	Paciente paciente;
	Sala sala;
	private LocalDateTime fechaHora;
	private int duracionMin;
	private EstadoCita estado;

	public void cancelar() {
		this.EstadoCita = CANCELADA;
	}

	public void reprogramar(LocalDateTime fechaHora) {
		this.fechaHora = fechaHora;
	}

	public void marcarCompletada(LocalDateTime fechaHora) {
		this.EstadoCita = REALIZADA;
	}
}
