import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CitaDiagnostico extends Cita {

    private Doctor doctor;
    private Collection<Diagnostico> diagnosticos;

    public CitaDiagnostico() {
        super();
        this.diagnosticos = new ArrayList<>();
    }

    public CitaDiagnostico(
            Paciente paciente,
            Sala sala,
            LocalDateTime fechaHora,
            int duracionMin,
            Doctor doctor) {
        super(paciente, sala, fechaHora, duracionMin);
        this.doctor = doctor;
        this.diagnosticos = new ArrayList<>();
    }

    public void registrarDiagnostico(Diagnostico d) {
        if (d != null) {
            this.diagnosticos.add(d);
        }
    }

    public List<Patologia> obtenerPatologias() {
        List<Patologia> patologias = new ArrayList<>();
        for (Diagnostico d : diagnosticos) {
            if (d != null
                    && d.getPatologia() != null
                    && !patologias.contains(d.getPatologia())) {
                patologias.add(d.getPatologia());
            }
        }
        return patologias;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public Collection<Diagnostico> getDiagnosticos() {
        return diagnosticos;
    }
}
