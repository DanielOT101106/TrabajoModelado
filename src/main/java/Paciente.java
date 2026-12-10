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

    public CitaTratamiento solicitarCitaTratamiento(
            int duracionMin,
            int numeroPersonalNecesario) {
        if (historial.getDiagnosticos().isEmpty()) {
            throw new IllegalStateException("El paciente no tiene un diagnóstico para tratar");
        }
        Tratamiento tratamiento = historial.getDiagnosticos().getLast().tratamiento;
        if (tratamiento == null) {
            throw new IllegalStateException("El último diagnóstico no tiene tratamiento asociado");
        }
        return CitaFactory.crearCitaTratamiento(
                this, duracionMin, tratamiento, numeroPersonalNecesario);
    }

    public CitaTratamiento SolicitarCitaTratamiento() {
        return solicitarCitaTratamiento(60, 1);
    }

    public CitaDiagnostico solicitarCitaDiagnostico(int duracionMin, Urgencia urgencia) {
        return CitaFactory.crearCitaDiagnostico(this, duracionMin, urgencia);
    }

    public CitaDiagnostico SolicitarCitaDiagnostico() {
        return solicitarCitaDiagnostico(60, Urgencia.BAJA);
    }

    public HistorialClinico getHistorial() {
        return historial;
    }

    @Override
    public String toString() {
        return "Paciente{" + super.toString() + ", citas=" + citas.size() + "}";
    }

}