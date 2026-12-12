package hospital;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

/**
 * Programa de prueba. [RF-12]
 *
 * TRAZABILIDAD (requisitos del enunciado):
 *  RF-01 Registro de datos del paciente en su primera visita
 *  RF-02 Cita de diagnóstico (fecha, sala, doctor)
 *  RF-03 Diagnóstico: observaciones, inicio/fin, patología; 30 min; un solo doctor
 *  RF-04 Historial clínico; patologías marcables como superadas
 *  RF-05 Tratamiento por medicación (recetas)
 *  RF-06 Tratamiento por intervención: personal mínimo, especialista si procede
 *  RF-07 Urgencia grave → sala de urgencias; si no, sala normal
 *  RF-08 Colas de citas en salas y empleados; completadas/anuladas desaparecen
 *  RF-09 Creación de citas mediante factory method (sala, hora, personal)
 *  RF-10 Administrador: añade salas, medicamentos, patologías y empleados
 *  RF-11 Patrones: Singleton, Factory Method, Command
 *  RF-12 Main de demostración
 */
public class Main {
    static Date fecha(int y, int m, int d) {
        Calendar c = Calendar.getInstance(); c.set(y, m - 1, d, 0, 0, 0); return c.getTime();
    }
    static void titulo(String t) { System.out.println("\n=== " + t + " ==="); }

    public static void main(String[] args) {
        Date hoy = new Date();

        titulo("[RF-10] El administrador configura el hospital");
        Administrador admin = new Administrador("00000000A", "Marta", "Ruiz", fecha(1975, 3, 12), "600000000",
                "E-001", hoy, Especialidad.MEDICINA_GENERAL);
        admin.añadirEmpleado(admin);   // el admin también es doctor y puede atender
        admin.crearSala(TipoSala.NORMAL, "Consulta 1", 1);
        admin.crearSala(TipoSala.NORMAL, "Consulta 2", 1);
        admin.crearSala(TipoSala.URGENCIAS, "Urgencias A", 0);
        admin.añadirEmpleado(new Doctor("11111111B", "Pablo", "Lara", fecha(1980, 5, 2), "611111111", "E-002", hoy, Especialidad.TRAUMATOLOGO));
        admin.añadirEmpleado(new Doctor("22222222C", "Elena", "Gil", fecha(1983, 8, 9), "622222222", "E-003", hoy, Especialidad.CARDIOLOGO));
        admin.añadirEmpleado(new Enfermero("33333333D", "Rosa", "Mora", fecha(1990, 1, 20), "633333333", "E-004", hoy));
        admin.añadirEmpleado(new Enfermero("44444444E", "Luis", "Vega", fecha(1992, 11, 3), "644444444", "E-005", hoy));
        admin.añadirMedicamento(new Medicamento("paracetamol", false));
        admin.añadirMedicamento(new Medicamento("jarabe", false));
        admin.añadirPatologia(new Patologia("Gripe", "Infección vírica", Urgencia.BAJA, CategoriaGeneral.Ejemplo, Especialidad.SIN_ESPECIALIDAD));
        admin.añadirPatologia(new Patologia("Fractura de tibia", "Rotura ósea", Urgencia.ALTA, CategoriaGeneral.HuesoRoto, Especialidad.TRAUMATOLOGO));
        System.out.println("Salas, empleados, medicamentos y patologías añadidos.");

        titulo("[RF-01][RF-02][RF-08][RF-09] Tres pacientes piden cita de diagnóstico a la vez");
        Paciente ana = new Paciente("55555555F", "Ana", "Pérez", fecha(1995, 4, 4), "655555555");   // RF-01
        Paciente bea = new Paciente("66666666G", "Bea", "Sanz", fecha(1988, 6, 6), "666666666");
        Paciente carlos = new Paciente("77777777H", "Carlos", "Ortiz", fecha(1970, 9, 9), "677777777");
        ana.asignarCitaDiagnostico();
        bea.asignarCitaDiagnostico();
        carlos.asignarCitaDiagnostico();   // 2 salas normales → a Carlos le toca el hueco siguiente
        System.out.println(ana.getCitas().get(0));
        System.out.println(bea.getCitas().get(0));
        System.out.println(carlos.getCitas().get(0));

        titulo("Carlos cancela y se libera su hueco (se depura al crear otra cita) [RF-08]");
        carlos.getCitas().get(0).cancelar();
        Paciente dani = new Paciente("88888888J", "Dani", "Cano", fecha(2000, 2, 2), "688888888");
        dani.asignarCitaDiagnostico();
        System.out.println(dani.getCitas().get(0));

        titulo("[RF-03][RF-04][RF-05] Ana: diagnóstico y tratamiento con medicación");
        CitaDiagnostico citaAna = (CitaDiagnostico) ana.getCitas().get(0);
        citaAna.marcarCompletado();                                               // Ana.citas[0].marcarCompletado()
        Patologia gripe = CatalogoPatologias.getInstancia().buscar("Gripe");
        Diagnostico dAna = new Diagnostico("Fiebre y tos", "Reposo e hidratación", gripe, citaAna.getFechaHora(), ana);
        citaAna.registrarDiagnostico(dAna);
        ana.getHistorial().registrarDiagnostico(dAna);                            // historial.registrarDiagnostico(...)
        CatalogoMedicamentos cat = CatalogoMedicamentos.getInstancia();
        ana.getHistorial().get(0).ejecutarTratamiento(ana,
                new TratamientoMedicacion(Arrays.asList(cat.buscar("paracetamol"), cat.buscar("jarabe"))));
        System.out.println("Recetas de Ana: " + ana.getRecetasAsignadas());
        System.out.println("Diagnósticos activos de Ana: " + ana.getHistorial().getDiagnosticosActivos());

        titulo("[RF-06][RF-07] Bea: fractura grave → tratamiento en sala de urgencias con traumatólogo");
        CitaDiagnostico citaBea = (CitaDiagnostico) bea.getCitas().get(0);
        citaBea.marcarCompletado();
        Patologia fractura = CatalogoPatologias.getInstancia().buscar("Fractura de tibia");
        Diagnostico dBea = new Diagnostico("Dolor intenso en pierna", "Fractura confirmada", fractura, citaBea.getFechaHora(), bea);
        citaBea.registrarDiagnostico(dBea);
        bea.getHistorial().registrarDiagnostico(dBea);
        dBea.ejecutarTratamiento(bea, new TratamientoIntervencion(3, fractura));
        System.out.println(bea.getCitas().get(bea.getCitas().size() - 1));

        titulo("[RF-06] Ana (gripe, sin especialidad) recibe intervención con personal cualquiera");
        dAna.ejecutarTratamiento(ana, new TratamientoIntervencion(2, gripe));
        System.out.println(ana.getCitas().get(ana.getCitas().size() - 1));

        titulo("[RF-04] Ha pasado un tiempo y Ana se curó");
        Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_MONTH, 10);
        ana.getHistorial().get(0).darAlta(c.getTime());                           // darAlta(systemdate)
        System.out.println("Activos: " + ana.getHistorial().getDiagnosticosActivos()
                + " | Pasados: " + ana.getHistorial().getDiagnosticosPasados());
    }
}
