import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

public class Paciente extends Persona {

    HistorialClinico historial;
    private Collection<Cita> citas;

    public Paciente(
            String dni,
            String nombre,
            String apellidos,
            String fechaDeNacimiento,
            String telefono) {
        super(dni, nombre, apellidos, Fechas.parsear(fechaDeNacimiento), telefono);
        this.citas = new ArrayList<>();
        this.historial = new HistorialClinico(this);
    }

    void registrarCita(Cita cita) {
        if (cita != null && !citas.contains(cita)) {
            validarCita(cita);
            citas.add(cita);
        }
    }

    void validarCita(Cita cita) {
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            return;
        }
        validarDisponibilidadCita(cita.getFechaHora(), cita.getDuracionMin(), cita);
    }

    void validarDisponibilidadCita(
            LocalDateTime fechaHora,
            int duracionMin,
            Cita citaIgnorada) {
        var otrasCitas = citas.stream()
                .filter(actual -> actual != citaIgnorada)
                .toList();
        ReglasDominio.validarNoSolapamiento(
                fechaHora,
                duracionMin,
                otrasCitas,
                "El paciente ya tiene una cita en ese horario");
    }

    void eliminarCita(Cita cita) {
        citas.remove(cita);
    }

    LocalDateTime siguienteHuecoDisponible(LocalDateTime referencia, int duracionMin) {
        LocalDateTime candidato = referencia;
        while (true) {
            LocalDateTime finCandidato = candidato.plusMinutes(duracionMin);
            LocalDateTime finConflicto = null;
            for (Cita cita : citas) {
                if (cita.getEstado() != EstadoCita.PROGRAMADA
                        || cita.getFechaHora() == null
                        || cita.getDuracionMin() <= 0) {
                    continue;
                }
                LocalDateTime finCita =
                        cita.getFechaHora().plusMinutes(cita.getDuracionMin());
                if (candidato.isBefore(finCita)
                        && cita.getFechaHora().isBefore(finCandidato)
                        && (finConflicto == null || finCita.isAfter(finConflicto))) {
                    finConflicto = finCita;
                }
            }
            if (finConflicto == null) {
                return candidato;
            }
            candidato = finConflicto;
        }
    }

    public CitaTratamiento solicitarCitaTratamiento(
            int duracionMin,
            int numeroPersonalNecesario) {
        if (historial.getDiagnosticos().isEmpty()) {
            throw new IllegalStateException("El paciente no tiene un diagnóstico para tratar");
        }
        Tratamiento tratamiento = historial.getDiagnosticos().getLast().tratamiento;
        if (tratamiento == null) {
            throw new IllegalStateException("El último diagnóstico no tiene tratamiento asociado");
        }
        return CitaFactory.crearCitaTratamiento(
                this, duracionMin, tratamiento, numeroPersonalNecesario);
    }

    public CitaTratamiento SolicitarCitaTratamiento() {
        return solicitarCitaTratamiento(60, 1);
    }

    public CitaDiagnostico solicitarCitaDiagnostico(int duracionMin, Urgencia urgencia) {
        return CitaFactory.crearCitaDiagnostico(this, duracionMin, urgencia);
    }

    public CitaDiagnostico SolicitarCitaDiagnostico() {
        return solicitarCitaDiagnostico(60, Urgencia.BAJA);
    }

    public HistorialClinico getHistorial() {
        return historial;
    }

    @Override
    public String toString() {
        return "Paciente{" + super.toString() + ", citas=" + citas.size() + "}";
    }

}