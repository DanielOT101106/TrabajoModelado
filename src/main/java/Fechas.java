import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.format.ResolverStyle;
import java.time.ZoneId;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class Fechas {

    public static final String PATRON = "dd/MM/yyyy";

    private Fechas() {
    }

    public static String formatear(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat(PATRON);
        formato.setLenient(false);
        return formato.format(fecha);
    }

    public static Date parsear(String texto) {
        DateTimeFormatter formato = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);
        LocalDate fecha = LocalDate.parse(texto, formato);
        if (fecha.getYear() < 1) {
            throw new IllegalArgumentException("La fecha debe pertenecer a un año positivo");
        }
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}