import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DominioImplementadoTest {

    private final CatalogoMedicamentos catalogoMedicamentos = CatalogoMedicamentos.getInstancia();
    private final CatalogoPatologias catalogoPatologias = CatalogoPatologias.getInstancia();

    @BeforeEach
    @AfterEach
    void limpiarCatalogos() {
        catalogoMedicamentos.medicamentos.clear();
        catalogoPatologias.patologias.clear();
    }

    @Test
    void buscaMedicamentosIgnorandoTildesEspaciosYMayusculas() {
        Medicamento medicamento = new Medicamento("Ácido acetilsalicílico", false);
        catalogoMedicamentos.medicamentos.add(medicamento);

        assertEquals(medicamento, catalogoMedicamentos.buscar(" ACIDO acetilsalicilico "));
    }

    @Test
    void buscaPatologiasPorNombreNormalizado() {
        Patologia patologia = registrarPatologia("Fractura");

        assertEquals(patologia, catalogoPatologias.buscar(" fractúra "));
        assertEquals(patologia, catalogoPatologias.buscar(new Patologia(
                Urgencia.BAJA, "FRACTURA", "", CategoriaGeneral.Ejemplo)));
    }

    @Test
    void historialSeparaPatologiasActivasDeLasCerradasEnElPasado() {
        Patologia activa = registrarPatologia("Gripe");
        Patologia pasada = registrarPatologia("Bronquitis");
        Paciente paciente = crearPaciente();
        HistorialClinico historial = paciente.getHistorial();

        Diagnostico diagnosticoActivo = crearDiagnostico(historial, activa);
        Diagnostico diagnosticoPasado = crearDiagnostico(historial, pasada);
        diagnosticoPasado.cerrar(Fechas.parsear("02/02/2020"));
        historial.registrarDiagnostico(diagnosticoActivo);
        historial.registrarDiagnostico(diagnosticoPasado);

        assertEquals(List.of(activa), historial.getPatologiasActivas());
        assertEquals(List.of(pasada), historial.getPatologiasPasadas());
        assertTrue(historial.tieneActiva(activa));
        assertFalse(historial.tieneActiva(pasada));
    }

    @Test
    void tratamientoActualizaFechasYSoloAceptaMedicamentosDelCatalogo() {
        Tratamiento tratamiento = new Tratamiento(new Date(), null, null);
        tratamiento.setFechas(null, "20/01/2025");
        Medicamento registrado = new Medicamento("Paracetamol", false);
        catalogoMedicamentos.medicamentos.add(registrado);

        tratamiento.anadirMedicamento(registrado);

        assertEquals("20/01/2025", Fechas.formatear(tratamiento.getFechaFin()));
        assertThrows(IllegalArgumentException.class,
                () -> tratamiento.anadirMedicamento(new Medicamento("No registrado", false)));
    }

    private Patologia registrarPatologia(String nombre) {
        Patologia patologia = new Patologia(Urgencia.MEDIA, nombre, "", CategoriaGeneral.Ejemplo);
        catalogoPatologias.patologias.add(patologia);
        return patologia;
    }

    private Diagnostico crearDiagnostico(HistorialClinico historial, Patologia patologia) {
        return new Diagnostico(historial, null, patologia, null,
                "01/01/2020", "", "", null);
    }

    private Paciente crearPaciente() {
        return new Paciente("12345678A", "Ana", "Lopez", "01/01/2000", "600000000");
    }
}
