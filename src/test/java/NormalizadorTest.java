import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NormalizadorTest {

    @Test
    void eliminaAcentosEspaciosYDiferenciasDeMayusculas() {
        assertEquals("medicodenino", Normalizador.normalizar("  MÉdico de Niño\t"));
    }

    @Test
    void conservaPuntuacion() {
        assertEquals("a-b", Normalizador.normalizar(" A-B "));
    }

    @Test
    void devuelveNullCuandoLaEntradaEsNull() {
        assertNull(Normalizador.normalizar(null));
    }
}
