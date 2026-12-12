//import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.util.Date;
//import java.util.UUID;
//import org.junit.jupiter.api.Test;
//
//class ContratoInvariantesTest {
//
//    @Test
//    void INV_PER_01_y_INV_PER_02_rechazanDocumentoYTelefonoInvalidos() {
//        assertThrows(
//                IllegalArgumentException.class,
//                () -> crearPaciente("1234", "600123456"));
//        assertThrows(
//                IllegalArgumentException.class,
//                () -> crearPaciente("12345678A", "0"));
//    }
//
//    @Test
//    void INV_CIT_03_impideSolapamientosDelPacienteYPermiteCitasCanceladas() {
//        Paciente paciente = crearPaciente("12345678A", "600123456");
//        LocalDateTime inicio = LocalDateTime.of(2027, 3, 10, 10, 0);
//        assertThrows(
//                IllegalArgumentException.class,
//                () -> new CitaDiagnostico(null, null, inicio, 0, null));
//        CitaDiagnostico primera =
//                new CitaDiagnostico(paciente, null, inicio, 30, null);
//        paciente.registrarCita(primera);
//
//        CitaTratamiento solapada = new CitaTratamiento(
//                paciente, null, inicio.plusMinutes(20), 30, null, 1);
//        assertThrows(IllegalStateException.class, () -> paciente.registrarCita(solapada));
//
//        primera.cancelar();
//        assertDoesNotThrow(() -> paciente.registrarCita(solapada));
//    }
//
//    @Test
//    void INV_EMP_01_noPermiteIdentificadoresDuplicados() {
//        Date nacimiento = fecha(LocalDate.of(1980, 1, 1));
//        Date alta = fecha(LocalDate.of(2020, 1, 1));
//        Doctor existente = new Doctor(
//                "EMP-TEST-1",
//                alta,
//                "12345678B",
//                "Doctor",
//                "Uno",
//                nacimiento,
//                "600123456",
//                Especialidad.MEDICINA_GENERAL);
//
//        assertThrows(
//                IllegalArgumentException.class,
//                () -> new Doctor(
//                        "EMP-TEST-1",
//                        alta,
//                        "87654321C",
//                        "Doctor",
//                        "Dos",
//                        nacimiento,
//                        "600123457",
//                        Especialidad.MEDICINA_GENERAL));
//    }
//
//    @Test
//    void INV_TRA_01_rechazaPeriodoInvertidoYFechasInvalidas() {
//        Date inicio = fecha(LocalDate.of(2027, 5, 10));
//        Date finAnterior = fecha(LocalDate.of(2027, 5, 9));
//        assertThrows(
//                IllegalArgumentException.class,
//                () -> new Tratamiento(inicio, finAnterior, null));
//        assertThrows(
//                java.time.format.DateTimeParseException.class,
//                () -> Fechas.parsear("31/02/2027"));
//    }
//
//    @Test
//    void INV_CTR_04_rechazaCitasFueraDelPeriodoDelTratamiento() {
//        LocalDate inicio = LocalDate.of(2027, 5, 10);
//        Tratamiento tratamiento = new Tratamiento(
//                fecha(inicio), fecha(inicio.plusDays(2)), null);
//        CitaTratamiento fueraDelPeriodo = new CitaTratamiento(
//                null,
//                null,
//                inicio.plusDays(3).atTime(10, 0),
//                30,
//                tratamiento,
//                1);
//
//        assertThrows(IllegalArgumentException.class, () -> tratamiento.anadirCita(fueraDelPeriodo));
//    }
//
//    @Test
//    void INV_HIS_03_noPermiteDuplicarPatologiaActiva() {
//        Paciente paciente = crearPaciente("12345679B", "600123458");
//        String nombrePatologia = "Patologia " + UUID.randomUUID();
//        Patologia patologia = new Patologia(
//                Urgencia.BAJA,
//                nombrePatologia,
//                "Prueba de unicidad",
//                CategoriaGeneral.Ejemplo);
//        CatalogoPatologias.getInstancia().anadir(patologia);
//        String fechaInicio = Fechas.formatear(new Date());
//        CitaDiagnostico primeraCita = crearCitaDiagnostico();
//        Diagnostico primero = new Diagnostico(
//                paciente.getHistorial(),
//                primeraCita,
//                patologia,
//                null,
//                fechaInicio,
//                "Síntoma",
//                "Observación",
//                EstadoEnfermedad.ACTIVA);
//        paciente.getHistorial().registrarDiagnostico(primero);
//
//        Diagnostico duplicado = new Diagnostico(
//                paciente.getHistorial(),
//                crearCitaDiagnostico(),
//                patologia,
//                null,
//                fechaInicio,
//                "Síntoma",
//                "Observación",
//                EstadoEnfermedad.ACTIVA);
//        assertThrows(
//                IllegalArgumentException.class,
//                () -> paciente.getHistorial().registrarDiagnostico(duplicado));
//    }
//
//    private static Paciente crearPaciente(String dni, String telefono) {
//        return new Paciente(
//                dni, "Test", "Paciente", "01/01/2000", telefono);
//    }
//
//    private static Date fecha(LocalDate fecha) {
//        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
//    }
//
//    private static CitaDiagnostico crearCitaDiagnostico() {
//        return new CitaDiagnostico(
//                null, null, LocalDateTime.now(), 30, null);
//    }
//}
