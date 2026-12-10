import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

public abstract class Empleado extends Persona {

    private final Collection<Cita> citas;
    Collection<CitaTratamiento> citasTratamiento;
    private String idEmpleado;
    private Date fechaAlta;

    protected Empleado() {
        super();
        this.citas = new ArrayList<>();
        this.citasTratamiento = new ArrayList<>();
    }

    public Empleado(
            String idEmpleado,
            Date fechaAlta,
            String dni,
            String nombre,
            String apellidos,
            Date fechaNacimiento,
            String telefono) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono);
        this.citas = new ArrayList<>();
        this.citasTratamiento = new ArrayList<>();
        this.idEmpleado = idEmpleado;
        this.fechaAlta = fechaAlta;
    }

    public boolean estaDisponible(LocalDateTime fechaHora, int duracionMin) {
        if (fechaHora == null || duracionMin <= 0) {
            return false;
        }

        LocalDateTime finSolicitado = fechaHora.plusMinutes(duracionMin);
        for (Cita cita : citas) {
            if (cita.getEstado() != EstadoCita.PROGRAMADA
                    || cita.getFechaHora() == null
                    || cita.getDuracionMin() <= 0) {
                continue;
            }
            LocalDateTime finCita = cita.getFechaHora().plusMinutes(cita.getDuracionMin());
            if (fechaHora.isBefore(finCita) && cita.getFechaHora().isBefore(finSolicitado)) {
                return false;
            }
        }
        return true;
    }

    void asignarCita(Cita cita) {
        if (cita == null) {
            throw new IllegalArgumentException("La cita no puede ser nula");
        }
        if (!estaDisponible(cita.getFechaHora(), cita.getDuracionMin())) {
            throw new IllegalStateException("El empleado no está disponible en ese horario");
        }
        citas.add(cita);
        if (cita instanceof CitaTratamiento citaTratamiento) {
            citasTratamiento.add(citaTratamiento);
        }
        if (this instanceof Doctor doctor && cita instanceof CitaDiagnostico citaDiagnostico) {
            doctor.registrarCitaDiagnostico(citaDiagnostico);
        }
    }

    public Collection<Cita> getCitas() {
        return List.copyOf(citas);
    }

    public Collection<CitaTratamiento> getCitasTratamiento() {
        return List.copyOf(citasTratamiento);
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    private void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getIdEmpleado() {
        return idEmpleado;
    }

    private void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
}