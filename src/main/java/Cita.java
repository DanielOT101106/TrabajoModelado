import java.time.LocalDateTime;

enum EstadoCita {
    PROGRAMADA,
    REALIZADA,
    CANCELADA
}

public abstract class Cita {

    private Paciente paciente;
    private Sala sala;
    private LocalDateTime fechaHora;
    private int duracionMin;
    private EstadoCita estado;

    public Cita() {
        this.estado = EstadoCita.PROGRAMADA;
    }

    public Cita(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin) {
        this.paciente = paciente;
        this.sala = sala;
        this.fechaHora = fechaHora;
        this.duracionMin = duracionMin;
        this.estado = EstadoCita.PROGRAMADA;
    }

    public void cancelar() {
        this.estado = EstadoCita.CANCELADA;
    }

    public void reprogramar(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public void marcarCompletada() {
        this.estado = EstadoCita.REALIZADA;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        if (this.paciente == paciente) {
            registrarPaciente();
            return;
        }
        if (this.paciente != null) {
            this.paciente.eliminarCita(this);
        }
        this.paciente = paciente;
        registrarPaciente();
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public int getDuracionMin() {
        return duracionMin;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    protected void registrarPaciente() {
        if (paciente != null) {
            paciente.registrarCita(this);
        }
    }
}
