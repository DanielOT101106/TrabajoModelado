import org.junit.jupiter.api.Test;

import java.time.format.DateTimeParseException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FechasTest {

    @Test
    void parseaYFormateaConElPatronEsperado() {
        Date fecha = Fechas.parsear("21/12/2006");

        assertEquals("21/12/2006", Fechas.formatear(fecha));
    }

    @Test
    void rechazaTextoConFormatoInvalido() {
        assertThrows(DateTimeParseException.class, () -> Fechas.parsear("2006-12-21"));
    }
}
