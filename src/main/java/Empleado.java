import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.WeakHashMap;

public abstract class Empleado extends Persona {

    private static final Map<Empleado, String> identificadoresRegistrados = new WeakHashMap<>();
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
        if (idEmpleado == null || idEmpleado.isBlank()) {
            throw new IllegalArgumentException("El identificador del empleado es obligatorio");
        }
        ReglasDominio.validarFechaAlta(fechaAlta, fechaNacimiento);
        registrarIdentificador(idEmpleado);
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

    void validarDisponibilidadCita(
            LocalDateTime fechaHora,
            int duracionMin,
            Cita citaIgnorada) {
        var otrasCitas = citas.stream()
                .filter(cita -> cita != citaIgnorada)
                .toList();
        ReglasDominio.validarNoSolapamiento(
                fechaHora,
                duracionMin,
                otrasCitas,
                "El empleado no está disponible en ese horario");
    }

    void eliminarCita(Cita cita) {
        citas.remove(cita);
        if (cita instanceof CitaTratamiento citaTratamiento) {
            citasTratamiento.remove(citaTratamiento);
        }
    }

    void asignarCita(Cita cita) {
        if (cita == null) {
            throw new IllegalArgumentException("La cita no puede ser nula");
        }
        if (citas.contains(cita)) {
            return;
        }
        if (cita.getEstado() == EstadoCita.PROGRAMADA
                && !estaDisponible(cita.getFechaHora(), cita.getDuracionMin())) {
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
        registrarIdentificador(idEmpleado);
        this.idEmpleado = idEmpleado;
    }

    private void registrarIdentificador(String idEmpleado) {
        synchronized (identificadoresRegistrados) {
            if (idEmpleado.equals(identificadoresRegistrados.get(this))) {
                return;
            }
            if (identificadoresRegistrados.containsValue(idEmpleado)) {
                throw new IllegalArgumentException("Ya existe un empleado con ese identificador");
            }
            identificadoresRegistrados.put(this, idEmpleado);
        }
    }
}