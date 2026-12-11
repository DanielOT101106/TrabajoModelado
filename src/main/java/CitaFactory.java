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
        validarDuracion(duracionMin);
        Urgencia urgencia = urgenciaEstimada != null ? urgenciaEstimada : Urgencia.BAJA;
        AsignacionHueco hueco = buscarMejorHueco(paciente, duracionMin, urgencia);
        Doctor doctorAsignado = doctor != null
                ? doctor
                : buscarDoctorDisponible(hueco.fechaHora, duracionMin);
        if (doctorAsignado == null || !doctorAsignado.estaDisponible(hueco.fechaHora, duracionMin)) {
            throw new IllegalStateException("No hay doctores disponibles para el diagnóstico");
        }
        reservarHueco(hueco, duracionMin, urgencia);

        CitaDiagnostico cita = new CitaDiagnostico(
                paciente, hueco.sala, hueco.fechaHora, duracionMin, doctorAsignado, urgencia);
        doctorAsignado.asignarCita(cita);
        registrarCitaEnSalaYPaciente(cita, paciente, hueco.sala);
        return cita;
    }

    public static CitaDiagnostico crearCitaDiagnostico(
            Paciente paciente,
            int duracionMin,
            Urgencia urgenciaEstimada) {
        return crearCitaDiagnostico(paciente, duracionMin, null, urgenciaEstimada);
    }

    public static CitaTratamiento crearCitaTratamiento(
            Paciente paciente,
            int duracionMin,
            Tratamiento tratamiento,
            Collection<Empleado> empleados) {
        int numeroPersonalNecesario = empleados != null && !empleados.isEmpty()
                ? empleados.size()
                : 1;
        return crearCitaTratamiento(
                paciente, duracionMin, tratamiento, numeroPersonalNecesario, empleados);
    }

    public static CitaTratamiento crearCitaTratamiento(
            Paciente paciente,
            int duracionMin,
            Tratamiento tratamiento,
            int numeroPersonalNecesario) {
        return crearCitaTratamiento(
                paciente, duracionMin, tratamiento, numeroPersonalNecesario, null);
    }

    private static CitaTratamiento crearCitaTratamiento(
            Paciente paciente,
            int duracionMin,
            Tratamiento tratamiento,
            int numeroPersonalNecesario,
            Collection<Empleado> candidatos) {
        validarDuracion(duracionMin);
        if (numeroPersonalNecesario < 1) {
            throw new IllegalArgumentException("La cita debe requerir al menos un profesional");
        }
        Patologia patologia = obtenerPatologia(tratamiento);
        Urgencia urgencia = patologia.getUrgencia() != null
                ? patologia.getUrgencia()
                : Urgencia.BAJA;
        AsignacionHueco hueco = buscarMejorHueco(paciente, duracionMin, urgencia);
        List<Empleado> equipo = seleccionarEquipo(
                patologia,
                numeroPersonalNecesario,
                candidatos,
                hueco.fechaHora,
                duracionMin);
        reservarHueco(hueco, duracionMin, urgencia);

        CitaTratamiento cita = new CitaTratamiento(
                paciente,
                hueco.sala,
                hueco.fechaHora,
                duracionMin,
                tratamiento,
                numeroPersonalNecesario);
        for (Empleado empleado : equipo) {
            cita.asignarEmpleado(empleado);
        }
        registrarCitaEnSalaYPaciente(cita, paciente, hueco.sala);
        tratamiento.anadirCita(cita);
        return cita;
    }

    private static List<Empleado> seleccionarEquipo(
            Patologia patologia,
            int numeroPersonalNecesario,
            Collection<Empleado> candidatos,
            LocalDateTime fechaHora,
            int duracionMin) {
        List<Empleado> disponibles;
        if (candidatos == null) {
            disponibles = GestorEmpleados.getInstancia()
                    .buscarDisponibles(fechaHora, duracionMin);
        } else {
            disponibles = candidatos.stream()
                    .filter(empleado -> empleado != null
                            && empleado.estaDisponible(fechaHora, duracionMin))
                    .toList();
        }
        List<Empleado> equipo = new ArrayList<>();

        if (patologia.getEspecialidad() == Especialidad.MEDICINA_GENERAL) {
            for (Empleado empleado : disponibles) {
                if (empleado instanceof Doctor || empleado instanceof Enfermero) {
                    equipo.add(empleado);
                    if (equipo.size() == numeroPersonalNecesario) {
                        return equipo;
                    }
                }
            }
            throw new IllegalStateException(
                    "No hay suficiente personal disponible para el tratamiento general");
        }

        Doctor doctorEspecialista = disponibles.stream()
                .filter(Doctor.class::isInstance)
                .map(Doctor.class::cast)
                .filter(doctor -> doctor.getEspecialidad() == patologia.getEspecialidad())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No hay un doctor disponible de la especialidad "
                                + patologia.getEspecialidad()));
        equipo.add(doctorEspecialista);

        for (Empleado empleado : disponibles) {
            if (empleado instanceof Enfermero && equipo.size() < numeroPersonalNecesario) {
                equipo.add(empleado);
            }
        }
        if (equipo.size() < numeroPersonalNecesario) {
            throw new IllegalStateException(
                    "No hay suficientes enfermeros disponibles para completar el equipo");
        }
        return equipo;
    }

    private static Patologia obtenerPatologia(Tratamiento tratamiento) {
        if (tratamiento == null
                || tratamiento.diagnostico == null
                || tratamiento.diagnostico.getPatologia() == null) {
            throw new IllegalArgumentException(
                    "El tratamiento debe estar asociado a un diagnóstico con patología");
        }
        return tratamiento.diagnostico.getPatologia();
    }

    private static Doctor buscarDoctorDisponible(LocalDateTime fechaHora, int duracionMin) {
        return GestorEmpleados.getInstancia()
                .buscarDoctoresDisponibles(fechaHora, duracionMin)
                .stream()
                .findFirst()
                .orElse(null);
    }

    private static void registrarCitaEnSalaYPaciente(
            Cita cita,
            Paciente paciente,
            Sala sala) {
        if (paciente != null) {
            paciente.registrarCita(cita);
        }
        sala.agregarCitaACola(cita);
    }

    private static void validarDuracion(int duracionMin) {
        if (duracionMin <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero");
        }
    }

    private static void reservarHueco(
            AsignacionHueco hueco,
            int duracionMin,
            Urgencia urgencia) {
        LocalDateTime fechaReservada = hueco.sala.obtenerSiguienteHuecoLibre(
                hueco.referencia, duracionMin, urgencia);
        if (!fechaReservada.equals(hueco.fechaHora)) {
            throw new IllegalStateException(
                    "La disponibilidad de la sala cambió durante la asignación");
        }
    }

    private static AsignacionHueco buscarMejorHueco(
            Paciente paciente,
            int duracionMin,
            Urgencia urgencia) {
        Collection<Sala> todasLasSalas = GestorSalas.getInstancia().getSalas();
        List<Sala> salasCandidatas = new ArrayList<>();
        boolean requiereUrgencias = urgencia == Urgencia.ALTA;
        LocalDateTime referencia = LocalDateTime.now();

        for (Sala sala : todasLasSalas) {
            sala.limpiarCitasFinalizadas();
            if (requiereUrgencias && sala instanceof SalaUrgencias) {
                salasCandidatas.add(sala);
            } else if (!requiereUrgencias && !(sala instanceof SalaUrgencias)) {
                salasCandidatas.add(sala);
            }
        }
        if (salasCandidatas.isEmpty()) {
            throw new IllegalStateException("No hay salas disponibles para urgencia: " + urgencia);
        }

        Sala mejorSala = null;
        LocalDateTime referenciaMejorHueco = referencia;
        LocalDateTime horaMasTemprana = null;
        for (Sala sala : salasCandidatas) {
            LocalDateTime referenciaSala = referencia;
            LocalDateTime disponibleEnSala =
                    sala.calcularSiguienteHuecoLibre(referenciaSala, duracionMin, urgencia);
            if (paciente != null) {
                LocalDateTime huecoPaciente =
                        paciente.siguienteHuecoDisponible(disponibleEnSala, duracionMin);
                while (!huecoPaciente.equals(disponibleEnSala)) {
                    referenciaSala = huecoPaciente;
                    disponibleEnSala = sala.calcularSiguienteHuecoLibre(
                            referenciaSala, duracionMin, urgencia);
                    huecoPaciente =
                            paciente.siguienteHuecoDisponible(disponibleEnSala, duracionMin);
                }
            }
            if (horaMasTemprana == null || disponibleEnSala.isBefore(horaMasTemprana)) {
                horaMasTemprana = disponibleEnSala;
                mejorSala = sala;
                referenciaMejorHueco = referenciaSala;
            }
        }
        return new AsignacionHueco(mejorSala, referenciaMejorHueco, horaMasTemprana);
    }

    private static class AsignacionHueco {
        private final Sala sala;
        private final LocalDateTime referencia;
        private final LocalDateTime fechaHora;

        private AsignacionHueco(
                Sala sala,
                LocalDateTime referencia,
                LocalDateTime fechaHora) {
            this.sala = sala;
            this.referencia = referencia;
            this.fechaHora = fechaHora;
        }
    }
}
