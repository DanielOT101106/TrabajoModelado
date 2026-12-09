import java.util.ArrayList;
import java.util.Collection;

public class Paciente extends Persona {

    HistorialClinico historial;
    Collection<Cita> citas;

    public Paciente(
            String dni,
            String nombre,
            String apellidos,
            String fechaDeNacimiento,
            String telefono) {
        super(dni, nombre, apellidos, Fechas.parsear(fechaDeNacimiento), telefono);
        this.citas = new ArrayList<>();
        this.historial = new HistorialClinico(this);
    }

    void registrarCita(Cita cita) {
        if (cita != null && !citas.contains(cita)) {
            citas.add(cita);
        }
    }

    void eliminarCita(Cita cita) {
        citas.remove(cita);
    }

	public void SolicitarCitaTratamiento() {
		//Asumimos que la cita tratamiento se solicita justo después de una cita de diagnóstico por lo que el tratamiento será el del ultimo diagnostico
		CitaFactory.crearCitaTratamiento(this, 60, historial.getDiagnosticos().getLast().tratamiento, null );
	}

	public void SolicitarCitaDiagnostico() {
		// TODO - implement
		CitaFactory.crearCitaDiagnostico(this, 60, null, null);
	}

    public HistorialClinico getHistorial() {
        return historial;
    }

    @Override
    public String toString() {
        return "Paciente{" + super.toString() + ", citas=" + citas.size() + "}";
    }

}