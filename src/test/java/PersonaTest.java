import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersonaTest {

    @Test
    void calculaLaEdadEnAnios() {
        Date nacimiento = Date.from(LocalDate.now().minusYears(20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant());
        Persona persona = new Persona("12345678A", "Ana", "Lopez", nacimiento, "600000000") { };

        assertEquals(20, persona.getEdad());
    }

    @Test
    void changeDataActualizaSoloLosCamposNoNull() {
        Date nacimiento = Fechas.parsear("01/01/2000");
        Persona persona = new Persona("12345678A", "Ana", "Lopez", nacimiento, "600000000") { };

        persona.changeData(null, "Eva", null, null, "611111111");

        assertEquals("12345678A", persona.getDni());
        assertEquals("Eva", persona.getNombre());
        assertEquals("Lopez", persona.getApellidos());
        assertEquals(nacimiento, persona.getFechaNacimiento());
        assertEquals("611111111", persona.getTelefono());
    }
}
