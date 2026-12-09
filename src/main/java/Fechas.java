import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class Fechas {

    public static final String PATRON = "dd/MM/yyyy";

    private Fechas() {
    }

    public static String formatear(Date fecha) {
        return new SimpleDateFormat(PATRON).format(fecha);
    }

    public static Date parsear(String texto) {
        LocalDate fecha = LocalDate.parse(texto, DateTimeFormatter.ofPattern(Fechas.PATRON));
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}