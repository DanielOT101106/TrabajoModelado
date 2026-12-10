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
        ReglasDominio.validarDuracion(duracionMin);
        validarFechaHora(fechaHora);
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
        reprogramar(fechaHora, true);
    }

    void reprogramarPorSala(LocalDateTime fechaHora) {
        reprogramar(fechaHora, false);
    }

    private void reprogramar(LocalDateTime fechaHora, boolean validarSala) {
        validarFechaHora(fechaHora);
        if (estado == EstadoCita.PROGRAMADA) {
            if (paciente != null) {
                paciente.validarDisponibilidadCita(fechaHora, duracionMin, this);
            }
            if (validarSala && sala != null) {
                sala.validarDisponibilidadCita(fechaHora, duracionMin, this);
            }
            if (this instanceof CitaDiagnostico citaDiagnostico
                    && citaDiagnostico.getDoctor() != null) {
                citaDiagnostico.getDoctor()
                        .validarDisponibilidadCita(fechaHora, duracionMin, this);
            }
            if (this instanceof CitaTratamiento citaTratamiento) {
                for (Empleado empleado : citaTratamiento.getEmpleados()) {
                    empleado.validarDisponibilidadCita(fechaHora, duracionMin, this);
                }
            }
        }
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
        validarPersonalPaciente(paciente);
        if (estado == EstadoCita.PROGRAMADA && paciente != null) {
            paciente.validarCita(this);
        }
        if (this.paciente != null) {
            this.paciente.eliminarCita(this);
        }
        this.paciente = paciente;
        registrarPaciente();
    }

    private void validarPersonalPaciente(Paciente paciente) {
        if (paciente == null) {
            return;
        }
        if (this instanceof CitaDiagnostico citaDiagnostico
                && citaDiagnostico.getDoctor() != null
                && citaDiagnostico.getDoctor().getDni().equals(paciente.getDni())) {
            throw new IllegalArgumentException("El doctor no puede ser el propio paciente");
        }
        if (this instanceof CitaTratamiento citaTratamiento
                && citaTratamiento.getEmpleados().stream()
                        .anyMatch(empleado -> empleado.getDni().equals(paciente.getDni()))) {
            throw new IllegalArgumentException("El empleado no puede ser el propio paciente");
        }
    }

    private static void validarFechaHora(LocalDateTime fechaHora) {
        if (fechaHora == null || fechaHora.getYear() < 1) {
            throw new IllegalArgumentException(
                    "La fecha y hora de la cita deben ser válidas y obligatorias");
        }
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        if (this.sala == sala) {
            return;
        }
        if (estado == EstadoCita.PROGRAMADA
                && sala != null && fechaHora != null && duracionMin > 0) {
            sala.validarDisponibilidadCita(fechaHora, duracionMin, this);
        }
        if (this.sala != null) {
            this.sala.eliminarCita(this);
        }
        this.sala = sala;
        if (estado == EstadoCita.PROGRAMADA
                && sala != null && fechaHora != null && duracionMin > 0) {
            sala.agregarCitaACola(this);
        }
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
