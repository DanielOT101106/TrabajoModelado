import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class DatosHospital {

    private static final DatosHospital INSTANCIA = new DatosHospital();

    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Doctor> doctores = new ArrayList<>();
    private final List<Enfermero> enfermeros = new ArrayList<>();
    private final Administrador administrador = new Administrador();

    private DatosHospital() {
    }

    public static DatosHospital getInstancia() {
        return INSTANCIA;
    }

    public void anadirPaciente(Paciente paciente) {
        Objects.requireNonNull(paciente, "El paciente no puede ser nulo");
        boolean dniDuplicado = pacientes.stream()
                .anyMatch(actual -> mismoIdentificador(actual.getDni(), paciente.getDni()));
        if (dniDuplicado) {
            throw new IllegalArgumentException("Ya existe un paciente con ese DNI");
        }
        pacientes.add(paciente);
    }

    public void anadirDoctor(Doctor doctor) {
        Objects.requireNonNull(doctor, "El doctor no puede ser nulo");
        validarEmpleadoNuevo(doctor.getDni(), doctor.getIdEmpleado());
        doctores.add(doctor);
    }

    public void anadirEnfermero(Enfermero enfermero) {
        Objects.requireNonNull(enfermero, "El enfermero no puede ser nulo");
        validarEmpleadoNuevo(enfermero.getDni(), enfermero.getIdEmpleado());
        enfermeros.add(enfermero);
    }

    public Sala crearSala(TipoSala tipo, String nombre, int planta) {
        return administrador.crearSala(tipo, nombre, planta);
    }

    public void anadirPatologia(Patologia patologia) {
        administrador.anadirPatologia(patologia);
    }

    public void anadirMedicamento(Medicamento medicamento) {
        administrador.anadirMedicamento(medicamento);
    }

    public List<Paciente> getPacientes() {
        return List.copyOf(pacientes);
    }

    public List<Doctor> getDoctores() {
        return List.copyOf(doctores);
    }

    public List<Enfermero> getEnfermeros() {
        return List.copyOf(enfermeros);
    }

    public List<Sala> getSalas() {
        return List.copyOf(GestorSalas.getInstancia().getSalas());
    }

    public List<Patologia> getPatologias() {
        List<Patologia> patologias = new ArrayList<>();
        CatalogoPatologias.getInstancia().forEach(patologias::add);
        return List.copyOf(patologias);
    }

    public List<Medicamento> getMedicamentos() {
        List<Medicamento> medicamentos = new ArrayList<>();
        CatalogoMedicamentos.getInstancia().forEach(medicamentos::add);
        return List.copyOf(medicamentos);
    }

    public List<Cita> getCitas() {
        return GestorSalas.getInstancia().getSalas().stream()
                .flatMap(sala -> sala.getCitas().stream())
                .distinct()
                .sorted(Comparator.comparing(Cita::getFechaHora))
                .toList();
    }

    private void validarEmpleadoNuevo(String dni, String idEmpleado) {
        boolean dniDuplicado = doctores.stream()
                .anyMatch(actual -> mismoIdentificador(actual.getDni(), dni))
                || enfermeros.stream()
                .anyMatch(actual -> mismoIdentificador(actual.getDni(), dni));
        boolean idDuplicado = doctores.stream()
                .anyMatch(actual -> mismoIdentificador(actual.getIdEmpleado(), idEmpleado))
                || enfermeros.stream()
                .anyMatch(actual -> mismoIdentificador(actual.getIdEmpleado(), idEmpleado));
        if (dniDuplicado) {
            throw new IllegalArgumentException("Ya existe un empleado con ese DNI");
        }
        if (idDuplicado) {
            throw new IllegalArgumentException("Ya existe un empleado con ese identificador");
        }
    }

    private boolean mismoIdentificador(String primero, String segundo) {
        return primero != null && segundo != null && primero.trim().equalsIgnoreCase(segundo.trim());
    }
}
