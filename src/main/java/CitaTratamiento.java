import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CitaTratamiento extends Cita {

    private Tratamiento tratamiento;
    private Collection<Empleado> empleados;
    private int numeroPersonalNecesario;

    public CitaTratamiento() {
        super();
        this.empleados = new ArrayList<>();
        this.numeroPersonalNecesario = 1;
    }

    public CitaTratamiento(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin,
            Tratamiento tratamiento,
            Collection<Empleado> empleados) {
        this(
                paciente,
                sala,
                fechaHora,
                duracionMin,
                tratamiento,
                empleados == null ? 0 : empleados.size());
        for (Empleado empleado : empleados) {
            asignarEmpleado(empleado);
        }
        if (this.empleados.size() != numeroPersonalNecesario) {
            throw new IllegalArgumentException(
                    "La cita debe tener todo el personal requerido");
        }
    }

    public CitaTratamiento(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin,
            Tratamiento tratamiento,
            int numeroPersonalNecesario) {
        super(paciente, sala, fechaHora, duracionMin);
        if (numeroPersonalNecesario < 1) {
            throw new IllegalArgumentException("La cita debe requerir al menos un profesional");
        }
        this.tratamiento = tratamiento;
        this.empleados = new ArrayList<>();
        this.numeroPersonalNecesario = numeroPersonalNecesario;
    }

    public void asignarEmpleado(Empleado empleado) {
        if (empleado == null) {
            throw new IllegalArgumentException("El empleado no puede ser nulo");
        }
        if (getPaciente() != null && empleado.getDni().equals(getPaciente().getDni())) {
            throw new IllegalArgumentException("El empleado no puede ser el propio paciente");
        }
        if (empleados.contains(empleado)) {
            return;
        }
        if (empleados.size() >= numeroPersonalNecesario) {
            throw new IllegalStateException("La cita ya tiene todo el personal requerido");
        }

        Patologia patologia = tratamiento != null
                && tratamiento.diagnostico != null
                ? tratamiento.diagnostico.getPatologia()
                : null;
        if (patologia == null) {
            throw new IllegalStateException("El tratamiento debe tener una patología asociada");
        }
        if (patologia.getEspecialidad() == Especialidad.MEDICINA_GENERAL) {
            if (!(empleado instanceof Doctor) && !(empleado instanceof Enfermero)) {
                throw new IllegalArgumentException(
                        "Un tratamiento general requiere doctores o enfermeros");
            }
        } else if (empleado instanceof Doctor doctor) {
            boolean yaAsignado = empleados.stream().anyMatch(Doctor.class::isInstance);
            if (yaAsignado || doctor.getEspecialidad() != patologia.getEspecialidad()) {
                throw new IllegalArgumentException(
                        "El tratamiento requiere un doctor de la especialidad de la patología");
            }
        } else if (!(empleado instanceof Enfermero)) {
            throw new IllegalArgumentException(
                    "Un tratamiento específico requiere un doctor y enfermeros");
        }
        if (empleados.size() + 1 == numeroPersonalNecesario) {
            if (getPaciente() != null) {
                getPaciente().validarCita(this);
            }
            if (getSala() != null) {
                getSala().validarDisponibilidadCita(getFechaHora(), getDuracionMin(), this);
            }
            if (tratamiento != null) {
                tratamiento.validarCitaEnPeriodo(this);
            }
        }
        empleado.asignarCita(this);
        empleados.add(empleado);
        if (empleados.size() == numeroPersonalNecesario) {
            registrarPaciente();
            if (getSala() != null) {
                getSala().agregarCitaACola(this);
            }
            if (tratamiento != null) {
                tratamiento.anadirCita(this);
            }
        }
    }

    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(Tratamiento tratamiento) {
        if (this.tratamiento == tratamiento) {
            return;
        }
        if (tratamiento != null && !empleados.isEmpty()) {
            validarEquipoCompatible(tratamiento);
        }
        if (tratamiento != null) {
            tratamiento.validarCitaEnPeriodo(this);
        }
        if (this.tratamiento != null) {
            this.tratamiento.eliminarCita(this);
        }
        this.tratamiento = tratamiento;
        if (tratamiento != null) {
            tratamiento.anadirCita(this);
        }
    }

    private void validarEquipoCompatible(Tratamiento tratamiento) {
        Patologia patologia = tratamiento.diagnostico != null
                ? tratamiento.diagnostico.getPatologia()
                : null;
        if (patologia == null) {
            throw new IllegalStateException(
                    "El tratamiento debe tener una patología asociada");
        }
        if (patologia.getEspecialidad() == Especialidad.MEDICINA_GENERAL) {
            if (empleados.stream().anyMatch(empleado ->
                    !(empleado instanceof Doctor) && !(empleado instanceof Enfermero))) {
                throw new IllegalArgumentException(
                        "Un tratamiento general requiere doctores o enfermeros");
            }
            return;
        }
        long doctoresEspecialistas = empleados.stream()
                .filter(Doctor.class::isInstance)
                .map(Doctor.class::cast)
                .filter(doctor -> doctor.getEspecialidad() == patologia.getEspecialidad())
                .count();
        boolean equipoIncorrecto = doctoresEspecialistas != 1
                || empleados.stream().anyMatch(empleado ->
                        !(empleado instanceof Enfermero)
                                && !(empleado instanceof Doctor doctor
                                && doctor.getEspecialidad() == patologia.getEspecialidad()));
        if (equipoIncorrecto) {
            throw new IllegalArgumentException(
                    "El tratamiento requiere un doctor especialista y enfermeros");
        }
    }

    public Collection<Empleado> getEmpleados() {
        return List.copyOf(empleados);
    }

    public int getNumeroPersonalNecesario() {
        return numeroPersonalNecesario;
    }

    public void finalizarTratamiento() {
        this.marcarCompletada();
    }
}
