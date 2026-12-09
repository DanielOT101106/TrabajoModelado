import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CitaFactory {
    public static CitaDiagnostico crearCitaDiagnostico(
            Paciente paciente,
            int duracionMin,
            Doctor doctor,
            Urgencia urgenciaEstimada) {

        Urgencia urgencia = (urgenciaEstimada != null) ? urgenciaEstimada : Urgencia.BAJA;
        AsignacionHueco hueco = buscarMejorHueco(duracionMin, urgencia);

        CitaDiagnostico cita = new CitaDiagnostico(
                paciente,
                hueco.sala,
                hueco.fechaHora,
                duracionMin,
                doctor,
                urgencia
        );

        if (paciente != null) {
            paciente.registrarCita(cita);
        }
        hueco.sala.agregarCitaACola(cita);
        return cita;
    }

    public static CitaTratamiento crearCitaTratamiento(
            Paciente paciente,
            int duracionMin,
            Tratamiento tratamiento,
            Collection<Empleado> empleados) {

        Urgencia urgencia = obtenerUrgenciaTratamiento(tratamiento);
        AsignacionHueco hueco = buscarMejorHueco(duracionMin, urgencia);

        CitaTratamiento cita = new CitaTratamiento(
                paciente,
                hueco.sala,
                hueco.fechaHora,
                duracionMin,
                tratamiento,
                empleados
        );

        if (paciente != null) {
            paciente.registrarCita(cita);
        }
        hueco.sala.agregarCitaACola(cita);
        if (tratamiento != null) {
            tratamiento.anadirCita(cita);
        }
        return cita;
    }

    private static Urgencia obtenerUrgenciaTratamiento(Tratamiento tratamiento) {
        if (tratamiento != null
                && tratamiento.diagnostico != null
                && tratamiento.diagnostico.getPatologia() != null
                && tratamiento.diagnostico.getPatologia().getUrgencia() != null) {
            return tratamiento.diagnostico.getPatologia().getUrgencia();
        }
        return Urgencia.BAJA;
    }

    private static AsignacionHueco buscarMejorHueco(int duracionMin, Urgencia urgencia) {
        Collection<Sala> todasLasSalas = GestorSalas.getInstancia().getSalas();
        List<Sala> salasCandidatas = new ArrayList<>();

        boolean requiereUrgencias = urgencia == Urgencia.ALTA;

        for (Sala s : todasLasSalas) {
            // Al buscar hueco, se purgan de la cola las citas REALIZADA o CANCELADA
            s.limpiarCitasFinalizadas();

            if (requiereUrgencias && (s instanceof SalaUrgencias)) {
                salasCandidatas.add(s);
            } else if (!requiereUrgencias && !(s instanceof SalaUrgencias)) {
                salasCandidatas.add(s);
            }
        }

        if (salasCandidatas.isEmpty()) {
            throw new IllegalStateException("No hay salas disponibles para urgencia: " + urgencia);
        }

        Sala mejorSala = null;
        LocalDateTime horaMasTemprana = null;
        LocalDateTime ahora = LocalDateTime.now();

        for (Sala sala : salasCandidatas) {
            LocalDateTime disponibleEnSala = sala.obtenerSiguienteHuecoLibre(ahora, duracionMin, urgencia);

            if (horaMasTemprana == null || disponibleEnSala.isBefore(horaMasTemprana)) {
                horaMasTemprana = disponibleEnSala;
                mejorSala = sala;
            }
        }

        return new AsignacionHueco(mejorSala, horaMasTemprana);
    }

    private static class AsignacionHueco {
        private final Sala sala;
        private final LocalDateTime fechaHora;

        AsignacionHueco(Sala sala, LocalDateTime fechaHora) {
            this.sala = sala;
            this.fechaHora = fechaHora;
        }
    }
}
