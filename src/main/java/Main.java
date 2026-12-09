import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            ejecutarDemostracion();
            return;
        }
        SwingUtilities.invokeLater(() -> new VentanaAdministrador().setVisible(true));
    }

    private static void ejecutarDemostracion() {
        Administrador administrador = new Administrador();
        CatalogoMedicamentos catalogoMedicamentos = CatalogoMedicamentos.getInstancia();
        CatalogoPatologias catalogoPatologias = CatalogoPatologias.getInstancia();
        Paciente paciente = new Paciente(
                "7718234H", "Ana", "García López", "21/12/2006", "62314661");
        Doctor doctor = new Doctor(
                "D-101", new Date(), "12345678A", "Luis", "Pérez",
                Fechas.parsear("12/03/1980"), "600123456", Especialidad.MEDICINA_GENERAL);
        Enfermero enfermero = new Enfermero(
                "E-204", new Date(), "87654321B", "Marta", "Ruiz",
                Fechas.parsear("05/06/1985"), "600654321", "Consultas");

        Patologia fractura = new Patologia(
                Urgencia.ALTA,
                "Fractura de muñeca",
                "Fractura no desplazada",
                CategoriaGeneral.HuesoRoto);
        Patologia lumbalgia = new Patologia(
                Urgencia.MEDIA,
                "Lumbalgia",
                "Dolor lumbar sin complicaciones",
                CategoriaGeneral.Ejemplo);
        Medicamento ibuprofeno = new Medicamento("Ibuprofeno", true);
        Medicamento paracetamol = new Medicamento("Paracetamol", false);
        administrador.anadirPatologia(fractura);
        administrador.anadirPatologia(lumbalgia);
        administrador.anadirMedicamento(ibuprofeno);
        administrador.anadirMedicamento(paracetamol);

        Sala salaGeneral = administrador.crearSala(TipoSala.NORMAL, "Consulta 1", 1);
        Sala salaUrgencias = administrador.crearSala(TipoSala.URGENCIAS, "Urgencias 1", 0);

        demostrarCatalogos(
                administrador,
                catalogoMedicamentos,
                catalogoPatologias);
        demostrarRechazoDeDuplicados(administrador);
        demostrarPrioridadDeCitas(paciente, doctor, salaUrgencias);

        System.out.println("\n--- Diagnóstico, tratamiento e historial ---");
        CitaDiagnostico citaDiagnostico = CitaFactory.crearCitaDiagnostico(
                paciente, 30, doctor, Urgencia.BAJA);
        citaDiagnostico.reprogramar(citaDiagnostico.getFechaHora().plusMinutes(5));
        Diagnostico diagnostico = new Diagnostico(
                paciente.getHistorial(),
                citaDiagnostico,
                fractura,
                null,
                Fechas.formatear(new Date()),
                "Dolor e inflamación",
                "Movilidad conservada",
                EstadoEnfermedad.ACTIVA);
        citaDiagnostico.registrarDiagnostico(diagnostico);
        doctor.realizarDiagnostico(citaDiagnostico, paciente.getHistorial(), diagnostico);

        System.out.println("Patologías asociadas a la cita: "
                + nombres(citaDiagnostico.obtenerPatologias()));
        System.out.println("Patologías activas: "
                + nombres(paciente.getHistorial().getPatologiasActivas()));

        Tratamiento tratamiento = new Tratamiento(new Date(), null, diagnostico);
        tratamiento.setFechas(null, Fechas.formatear(new Date()));
        tratamiento.anadirMedicamento(ibuprofeno);
        CitaTratamiento citaTratamiento = CitaFactory.crearCitaTratamiento(
                paciente, 20, tratamiento, List.of(enfermero));
        enfermero.atenderCita(citaTratamiento);
        paciente.SolicitarCitaTratamiento();
        paciente.SolicitarCitaDiagnostico();
        diagnostico.cerrar();

        CitaDiagnostico citaSinTratamiento = CitaFactory.crearCitaDiagnostico(
                paciente, 20, doctor, Urgencia.BAJA);
        Diagnostico diagnosticoSinTratamiento = new Diagnostico(
                paciente.getHistorial(),
                citaSinTratamiento,
                lumbalgia,
                null,
                Fechas.formatear(new Date()),
                "Dolor lumbar",
                "Sin signos de alarma",
                EstadoEnfermedad.ACTIVA);
        citaSinTratamiento.registrarDiagnostico(diagnosticoSinTratamiento);
        doctor.realizarDiagnostico(
                citaSinTratamiento,
                paciente.getHistorial(),
                diagnosticoSinTratamiento);
        diagnosticoSinTratamiento.cerrar();

        System.out.println("Cita de diagnóstico: " + citaDiagnostico.getEstado());
        System.out.println("Cita de tratamiento: " + citaTratamiento.getEstado());
        System.out.println("Cierre sin tratamiento: " + diagnosticoSinTratamiento.getFechaFin());
        System.out.println("Patologías pasadas: "
                + nombres(paciente.getHistorial().getPatologiasPasadas()));
        System.out.println("Citas registradas en el paciente: " + paciente);

        System.out.println("\n--- Cancelación y limpieza de sala ---");
        CitaDiagnostico citaCancelada = CitaFactory.crearCitaDiagnostico(
                paciente, 15, doctor, Urgencia.BAJA);
        citaCancelada.cancelar();
        int citasAntesDeLimpiar = salaGeneral.getCitas().size();
        salaGeneral.limpiarCitasFinalizadas();
        System.out.println("Estado de cita cancelada: " + citaCancelada.getEstado());
        System.out.println("Citas retiradas de la sala: "
                + (citasAntesDeLimpiar - salaGeneral.getCitas().size()));
        System.out.println("Sala encontrada por gestor: "
                + (GestorSalas.getInstancia().buscar("Consulta 1") != null));
        System.out.println("Próximo hueco normal: "
                + salaGeneral.obtenerSiguienteHuecoLibre(
                        LocalDateTime.now(), 30, Urgencia.BAJA));
    }

    private static void demostrarCatalogos(
            Administrador administrador,
            CatalogoMedicamentos catalogoMedicamentos,
            CatalogoPatologias catalogoPatologias) {
        System.out.println("--- Catálogos y normalización ---");
        System.out.println("Medicamento encontrado: "
                + catalogoMedicamentos.buscar(" ibuprofeno ").getNombre());
        System.out.println("Búsqueda inexistente: "
                + (catalogoMedicamentos.buscar("medicamento inexistente") == null));
        System.out.println("Patología encontrada: "
                + catalogoPatologias.buscar("fractura de muñeca").getName());
        Patologia patologiaEquivalente = new Patologia(
                Urgencia.ALTA,
                "FRACTURA DE MUÑECA",
                "Coincide por nombre normalizado",
                CategoriaGeneral.HuesoRoto);
        System.out.println("Búsqueda por patología equivalente: "
                + (catalogoPatologias.buscar(patologiaEquivalente) != null));
        System.out.println("Requiere receta: "
                + catalogoMedicamentos.buscar("ibuprofeno").isRequiereReceta());
        System.out.println("No requiere receta: "
                + !catalogoMedicamentos.buscar("paracetamol").isRequiereReceta());
    }

    private static void demostrarRechazoDeDuplicados(Administrador administrador) {
        boolean medicamentoDuplicadoRechazado = false;
        try {
            administrador.anadirMedicamento(new Medicamento("IBUPROFENO", true));
        } catch (RuntimeException exception) {
            if (!"Medicamento ya existe".equals(exception.getMessage())) {
                throw exception;
            }
            medicamentoDuplicadoRechazado = true;
        }

        boolean salaDuplicadaRechazada = false;
        try {
            administrador.anadirSala(new Sala("Consulta 1", 1));
        } catch (RuntimeException exception) {
            if (!"Sala ya existe".equals(exception.getMessage())) {
                throw exception;
            }
            salaDuplicadaRechazada = true;
        }

        System.out.println("Catálogo rechaza medicamentos duplicados: "
                + medicamentoDuplicadoRechazado);
        System.out.println("Gestor rechaza salas duplicadas: " + salaDuplicadaRechazada);
    }

    private static void demostrarPrioridadDeCitas(
            Paciente paciente,
            Doctor doctor,
            Sala salaUrgencias) {
        System.out.println("\n--- Salas y prioridad de citas ---");
        LocalDateTime citaBajaInicial = LocalDateTime.now().plusMinutes(10);
        CitaDiagnostico citaBaja = new CitaDiagnostico(
                null,
                salaUrgencias,
                citaBajaInicial,
                20,
                doctor,
                Urgencia.BAJA);
        salaUrgencias.agregarCitaACola(citaBaja);

        CitaDiagnostico citaUrgente = CitaFactory.crearCitaDiagnostico(
                paciente, 30, doctor, Urgencia.ALTA);
        System.out.println("Cita urgente programada: " + citaUrgente.getFechaHora());
        System.out.println("Cita de baja prioridad desplazada: "
                + citaBaja.getFechaHora());
        System.out.println("La cita urgente usa sala de urgencias: "
                + (citaUrgente.getSala() instanceof SalaUrgencias));

        LocalDateTime inicioUrgente = citaUrgente.getFechaHora();
        salaUrgencias.obtenerSiguienteHuecoLibre(
                inicioUrgente.minusMinutes(5), 30, Urgencia.ALTA);
        System.out.println("La cita urgente conserva su hora ante otra urgente: "
                + citaUrgente.getFechaHora().equals(inicioUrgente));
    }

    private static List<String> nombres(List<Patologia> patologias) {
        return patologias.stream().map(Patologia::getName).toList();
    }
}
