import java.time.LocalDateTime;

public abstract class Cita {

	Paciente paciente;
	Sala sala;
	private LocalDateTime fechaHora;
	private int duracionMin;
	private EstadoCita estado;

	public void cancelar() {
		this.estado = EstadoCita.CANCELADA;
	}

	public void reprogramar(LocalDateTime fechaHora) {
		this.fechaHora = fechaHora;
	}

	public void marcarCompletada() {
		this.estado = EstadoCita.REALIZADA;
	}

	public void marcarCompletada(LocalDateTime fechaHora) {
		marcarCompletada();
	}
}
