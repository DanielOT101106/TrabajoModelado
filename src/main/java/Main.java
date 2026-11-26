import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;



public class Main {
	public static void main(String[] args) {
		Paciente p = new Paciente("7718234H", "XD","PRUEBA", "21/12/2006", "62314661");
		System.out.println(p.getHistorial());

	}
}
