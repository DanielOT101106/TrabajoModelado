import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CitaDiagnostico extends Cita {

    private Doctor doctor;
    private Collection<Diagnostico> diagnosticos;
    private Urgencia urgencia;

    public CitaDiagnostico() {
        super();
        this.diagnosticos = new ArrayList<>();
    }

    public CitaDiagnostico(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin,
            Doctor doctor) {
        this(paciente, sala, fechaHora, duracionMin, doctor, Urgencia.BAJA);
    }

    public CitaDiagnostico(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin,
            Doctor doctor,
            Urgencia urgencia) {
        super(paciente, sala, fechaHora, duracionMin);
        if (doctor != null && paciente != null && doctor.getDni().equals(paciente.getDni())) {
            throw new IllegalArgumentException("El doctor no puede ser el propio paciente");
        }
        this.doctor = doctor;
        this.diagnosticos = new ArrayList<>();
        this.urgencia = urgencia != null ? urgencia : Urgencia.BAJA;
        if (doctor != null) {
            doctor.validarDisponibilidadCita(fechaHora, duracionMin, this);
        }
        if (getPaciente() != null) {
            getPaciente().validarCita(this);
            registrarPaciente();
        }
        if (getSala() != null) {
            getSala().validarDisponibilidadCita(fechaHora, duracionMin, this);
            getSala().agregarCitaACola(this);
        }
        if (doctor != null) {
            doctor.asignarCita(this);
        }
    }

    public void registrarDiagnostico(Diagnostico d) {
        if (d != null) {
            if (d.citadDiagnostico != this) {
                throw new IllegalArgumentException(
                        "El diagnóstico debe pertenecer a esta cita");
            }
            if (d.historial != null) {
                d.historial.validarDiagnostico(d);
            }
            if (diagnosticos.stream().noneMatch(actual -> actual == d)) {
                this.diagnosticos.add(d);
            }
            marcarCompletada();
        }
    }

    public List<Patologia> obtenerPatologias() {
        List<Patologia> patologias = new ArrayList<>();
        for (Diagnostico d : diagnosticos) {
            if (d != null
                    && d.getPatologia() != null
                    && !patologias.contains(d.getPatologia())) {
                patologias.add(d.getPatologia());
            }
        }
        return patologias;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        if (doctor != null && getPaciente() != null
                && doctor.getDni().equals(getPaciente().getDni())) {
            throw new IllegalArgumentException("El doctor no puede ser el propio paciente");
        }
        if (this.doctor == doctor) {
            return;
        }
        if (doctor != null) {
            doctor.validarDisponibilidadCita(getFechaHora(), getDuracionMin(), this);
        }
        Doctor doctorAnterior = this.doctor;
        this.doctor = doctor;
        if (doctorAnterior != null) {
            doctorAnterior.eliminarCita(this);
            doctorAnterior.eliminarCitaDiagnostico(this);
        }
        if (doctor != null) {
            doctor.asignarCita(this);
        }
    }

    public Collection<Diagnostico> getDiagnosticos() {
        return List.copyOf(diagnosticos);
    }

    public Urgencia getUrgencia() {
        return urgencia;
    }
}
