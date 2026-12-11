import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Administrador administrador = new Administrador();
        CatalogoMedicamentos catalogoMedicamentos = CatalogoMedicamentos.getInstancia();
        CatalogoPatologias catalogoPatologias = CatalogoPatologias.getInstancia();
        Paciente paciente = new Paciente(
                "07718234H", "Ana", "García López", "21/12/2006", "62314661");
        Doctor doctor = new Doctor(
                "D-101", new Date(), "12345678A", "Luis", "Pérez",
                Fechas.parsear("12/03/1980"), "600123456", Especialidad.MEDICINA_GENERAL);
        Doctor doctorTraumatologo = new Doctor(
                "D-102", new Date(), "23456789B", "Elena", "Sánchez",
                Fechas.parsear("18/07/1978"), "600123457", Especialidad.TRAUMATOLOGO);
        Doctor doctorCardiologo = new Doctor(
                "D-103", new Date(), "34567890C", "Pablo", "Díaz",
                Fechas.parsear("27/11/1982"), "600123458", Especialidad.CARDIOLOGO);
        Enfermero enfermero = new Enfermero(
                "E-204", new Date(), "87654321B", "Marta", "Ruiz",
                Fechas.parsear("05/06/1985"), "600654321", "Consultas");
        Enfermero enfermeroUrgencias = new Enfermero(
                "E-205", new Date(), "98765432C", "Sergio", "López",
                Fechas.parsear("14/02/1987"), "600654322", "Urgencias");
        administrador.anadirEmpleado(doctor);
        administrador.anadirEmpleado(doctorTraumatologo);
        administrador.anadirEmpleado(doctorCardiologo);
        administrador.anadirEmpleado(enfermero);
        administrador.anadirEmpleado(enfermeroUrgencias);
        demostrarDisponibilidad(doctorCardiologo);
        demostrarSinDoctoresDisponibles(List.of(doctor, doctorTraumatologo, doctorCardiologo));

        Patologia fractura = new Patologia(
                Urgencia.ALTA,
                "Fractura de muñeca",
                "Fractura no desplazada",
                CategoriaGeneral.HuesoRoto,
                Especialidad.TRAUMATOLOGO);
        Patologia lumbalgia = new Patologia(
                Urgencia.MEDIA,
                "Lumbalgia",
                "Dolor lumbar sin complicaciones",
                CategoriaGeneral.Ejemplo,
                Especialidad.MEDICINA_GENERAL);
        Medicamento ibuprofeno = new Medicamento("Ibuprofeno", true);
        Medicamento paracetamol = new Medicamento("Paracetamol", false);
        administrador.anadirPatologia(fractura);
        administrador.anadirPatologia(lumbalgia);
        administrador.anadirMedicamento(ibuprofeno);
        administrador.anadirMedicamento(paracetamol);

        Sala salaGeneral = administrador.crearSala(TipoSala.NORMAL, "Consulta 1", 1);
        Sala salaUrgencias = administrador.crearSala(TipoSala.URGENCIAS, "Urgencias 1", 1);

        demostrarCatalogos(
                administrador,
                catalogoMedicamentos,
                catalogoPatologias);
        demostrarRechazoDeDuplicados(administrador);
        demostrarPrioridadDeCitas(paciente, doctorCardiologo, salaUrgencias);

        System.out.println("\n--- Diagnóstico, tratamiento e historial ---");
        CitaDiagnostico citaDiagnostico = paciente.solicitarCitaDiagnostico(
                30, Urgencia.BAJA);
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
        citaDiagnostico.getDoctor().realizarDiagnostico(
                citaDiagnostico, paciente.getHistorial(), diagnostico);
        System.out.println("Doctor asignado al diagnóstico: "
                + citaDiagnostico.getDoctor().getEspecialidad());

        System.out.println("Patologías asociadas a la cita: "
                + nombres(citaDiagnostico.obtenerPatologias()));
        System.out.println("Patologías activas: "
                + nombres(paciente.getHistorial().getPatologiasActivas()));

        Tratamiento tratamiento = new Tratamiento(new Date(), null, diagnostico);
        tratamiento.setFechas(
                null,
                Fechas.formatear(Date.from(
                        java.time.LocalDate.now().plusDays(30)
                                .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant())));
        tratamiento.anadirMedicamento(ibuprofeno);
        CitaTratamiento citaTratamiento = paciente.solicitarCitaTratamiento(20, 2);
        enfermero.atenderCita(citaTratamiento);
        System.out.println("Equipo de tratamiento específico: "
                + citaTratamiento.getEmpleados().size()
                + " profesionales (incluye al doctor especialista)");
        System.out.println("Incluye traumatólogo y enfermero: "
                + citaTratamiento.getEmpleados().stream()
                        .anyMatch(personal -> personal instanceof Doctor asignado
                                && asignado.getEspecialidad() == Especialidad.TRAUMATOLOGO)
                + " / "
                + citaTratamiento.getEmpleados().stream()
                        .anyMatch(Enfermero.class::isInstance));
        diagnostico.cerrar();

        CitaDiagnostico citaSinTratamiento = CitaFactory.crearCitaDiagnostico(
                paciente, 20, doctorTraumatologo, Urgencia.BAJA);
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
        citaSinTratamiento.getDoctor().realizarDiagnostico(
                citaSinTratamiento,
                paciente.getHistorial(),
                diagnosticoSinTratamiento);
        System.out.println("Doctor de otra especialidad asignado al diagnóstico: "
                + citaSinTratamiento.getDoctor().getEspecialidad());
        diagnosticoSinTratamiento.cerrar();

        demostrarTratamientosGenerales(paciente, lumbalgia, enfermero, doctor);
        demostrarFaltaDePersonal(paciente, tratamiento);

        System.out.println("Cita de diagnóstico: " + citaDiagnostico.getEstado());
        System.out.println("Cita de tratamiento: " + citaTratamiento.getEstado());
        System.out.println("Cierre sin tratamiento: " + diagnosticoSinTratamiento.getFechaFin());
        System.out.println("Patologías pasadas: "
                + nombres(paciente.getHistorial().getPatologiasPasadas()));
        System.out.println("Citas registradas en el paciente: " + paciente);

        System.out.println("\n--- Cancelación y limpieza de sala ---");
        CitaDiagnostico citaCancelada = paciente.solicitarCitaDiagnostico(
                15, Urgencia.BAJA);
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
        System.out.println("Citas de diagnóstico asignadas al doctor general: "
                + doctor.getCitasDiagnostico().size());
        System.out.println("Citas de tratamiento registradas para el doctor general: "
                + doctor.getCitasTratamiento().size());
    }

    private static void demostrarDisponibilidad(Doctor doctor) {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        CitaDiagnostico ocupacion = new CitaDiagnostico(
                null, null, inicio, 60, doctor, Urgencia.BAJA);
        doctor.asignarCita(ocupacion);
        boolean bloqueaSolapamiento = !doctor.estaDisponible(inicio.plusMinutes(30), 15);
        ocupacion.cancelar();
        boolean liberaTrasCancelar = doctor.estaDisponible(inicio.plusMinutes(30), 15);
        System.out.println("Disponibilidad detecta solapamiento y cancelación: "
                + bloqueaSolapamiento + " / " + liberaTrasCancelar);
    }

    private static void demostrarSinDoctoresDisponibles(List<Doctor> doctores) {
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        List<CitaDiagnostico> ocupaciones = doctores.stream()
                .map(doctor -> new CitaDiagnostico(
                        null, null, inicio, 60, doctor, Urgencia.BAJA))
                .toList();
        for (int i = 0; i < doctores.size(); i++) {
            doctores.get(i).asignarCita(ocupaciones.get(i));
        }
        boolean noHayDoctores = GestorEmpleados.getInstancia()
                .buscarDoctoresDisponibles(inicio, 30)
                .isEmpty();
        ocupaciones.forEach(CitaDiagnostico::cancelar);
        System.out.println("El gestor detecta que no hay doctores disponibles: " + noHayDoctores);
    }

    private static void demostrarTratamientosGenerales(
            Paciente paciente,
            Patologia patologiaGeneral,
            Enfermero enfermero,
            Doctor doctor) {
        System.out.println("\n--- Tratamientos generales con doctor o enfermero ---");
        Diagnostico diagnosticoDoctor = crearDiagnostico(paciente, patologiaGeneral);
        Tratamiento tratamientoDoctor = new Tratamiento(new Date(), null, diagnosticoDoctor);
        CitaTratamiento citaConDoctor = CitaFactory.crearCitaTratamiento(
                paciente, 15, tratamientoDoctor, List.of(doctor));
        System.out.println("Tratamiento general asignado a doctor: "
                + (citaConDoctor.getEmpleados().iterator().next() instanceof Doctor));
        diagnosticoDoctor.cerrar();

        Diagnostico diagnosticoEnfermero = crearDiagnostico(paciente, patologiaGeneral);
        Tratamiento tratamientoEnfermero =
                new Tratamiento(new Date(), null, diagnosticoEnfermero);
        CitaTratamiento citaConEnfermero = CitaFactory.crearCitaTratamiento(
                paciente, 15, tratamientoEnfermero, List.of(enfermero));
        System.out.println("Tratamiento general asignado solo a enfermero: "
                + (citaConEnfermero.getEmpleados().iterator().next() instanceof Enfermero));
    }

    private static Diagnostico crearDiagnostico(Paciente paciente, Patologia patologia) {
        CitaDiagnostico cita = paciente.solicitarCitaDiagnostico(10, Urgencia.BAJA);
        Diagnostico diagnostico = new Diagnostico(
                paciente.getHistorial(),
                cita,
                patologia,
                null,
                Fechas.formatear(new Date()),
                "Seguimiento",
                "Sin complicaciones",
                EstadoEnfermedad.ACTIVA);
        cita.registrarDiagnostico(diagnostico);
        cita.getDoctor().realizarDiagnostico(cita, paciente.getHistorial(), diagnostico);
        return diagnostico;
    }

    private static void demostrarFaltaDePersonal(Paciente paciente, Tratamiento tratamiento) {
        System.out.println("\n--- Falta de personal para un tratamiento específico ---");
        boolean solicitudRechazada = false;
        try {
            CitaFactory.crearCitaTratamiento(paciente, 15, tratamiento, 6);
        } catch (IllegalStateException exception) {
            solicitudRechazada = true;
            System.out.println("Solicitud rechazada: " + exception.getMessage());
        }
        System.out.println("No se agenda sin equipo suficiente: " + solicitudRechazada);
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
                CategoriaGeneral.HuesoRoto,
                Especialidad.TRAUMATOLOGO);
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
                null,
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
