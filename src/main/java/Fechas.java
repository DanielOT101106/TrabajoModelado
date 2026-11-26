import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public final class Fechas {

    public static final String PATRON = "dd/MM/yyyy";

    private Fechas() { } // evita que se instancie

    public static String formatear(Date fecha) {
        return new SimpleDateFormat(PATRON).format(fecha);
    }

    public static Date parsear(String texto)  {
        LocalDate fecha = LocalDate.parse(texto, DateTimeFormatter.ofPattern(Fechas.PATRON));
        Date date = Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
        return date;
    }
}