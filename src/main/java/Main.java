import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Administrador administrador = new Administrador();
        Paciente paciente = new Paciente(
                "7718234H", "Ana", "García López", "21/12/2006", "62314661");
        Doctor doctor = new Doctor(
                "D-101", new Date(), "12345678A", "Luis", "Pérez",
                Fechas.parsear("12/03/1980"), "600123456", Especialidad.MEDICINA_GENERAL);
        Enfermero enfermero = new Enfermero(
                "E-204", new Date(), "87654321B", "Marta", "Ruiz",
                Fechas.parsear("05/06/1985"), "600654321", "Consultas");

        Patologia patologia = new Patologia(
                Urgencia.ALTA,
                "Fractura de muñeca",
                "Fractura no desplazada",
                CategoriaGeneral.HuesoRoto);
        Medicamento medicamento = new Medicamento("Ibuprofeno", true);
        administrador.anadirPatologia(patologia);
        administrador.anadirMedicamento(medicamento);

        Sala salaGeneral = administrador.crearSala(TipoSala.NORMAL, "Consulta 1", 1);
        Sala salaUrgencias = administrador.crearSala(TipoSala.URGENCIAS, "Urgencias 1", 0);

        System.out.println("Paciente: " + paciente);
        System.out.println("Búsqueda normalizada de medicamento: "
                + CatalogoMedicamentos.getInstancia()
                .buscar(" ibuprofeno ")
                .getNombre());

        CitaDiagnostico citaDiagnostico = CitaFactory.crearCitaDiagnostico(
                paciente, 30, doctor, Urgencia.ALTA);
        Diagnostico diagnostico = new Diagnostico(
                paciente.getHistorial(),
                citaDiagnostico,
                patologia,
                null,
                Fechas.formatear(new Date()),
                "Dolor e inflamación",
                "Movilidad conservada",
                EstadoEnfermedad.ACTIVA);
        citaDiagnostico.registrarDiagnostico(diagnostico);
        citaDiagnostico.reprogramar(citaDiagnostico.getFechaHora().plusMinutes(5));

        Tratamiento tratamiento = new Tratamiento(new Date(), null, diagnostico);
        tratamiento.anadirMedicamento(medicamento);
        CitaTratamiento citaTratamiento = CitaFactory.crearCitaTratamiento(
                paciente, 20, tratamiento, List.of(enfermero));

        CitaDiagnostico citaCancelada = CitaFactory.crearCitaDiagnostico(
                paciente, 15, doctor, Urgencia.BAJA);
        citaCancelada.cancelar();
        salaGeneral.limpiarCitasFinalizadas();

        doctor.realizarDiagnostico(citaDiagnostico, paciente.getHistorial(), diagnostico);
        enfermero.atenderCita(citaTratamiento);

        System.out.println("Patologías activas: "
                + paciente.getHistorial().getPatologiasActivas().stream()
                .map(Patologia::getName)
                .toList());
        System.out.println("Diagnóstico completado: " + citaDiagnostico.getEstado());
        System.out.println("Tratamiento atendido: " + citaTratamiento.getEstado());
        System.out.println("Cita cancelada: " + citaCancelada.getEstado());
        System.out.println("Citas en " + salaUrgencias.getNombre() + ": "
                + salaUrgencias.getCitas().size());
        System.out.println("Citas en " + salaGeneral.getNombre() + ": "
                + salaGeneral.getCitas().size());
        System.out.println("Próximo hueco en consulta: "
                + salaGeneral.obtenerSiguienteHuecoLibre(
                        LocalDateTime.now(), 30, Urgencia.BAJA));
    }
}
