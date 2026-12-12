package hospital;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/** Cita de diagnóstico: dirigida por un único doctor y de 30 min. [RF-02][RF-03] */
public class CitaDiagnostico extends Cita {
    public static final int DURACION_MIN = 30;     // [RF-03]
    private final Doctor doctor;
    private final List<Diagnostico> diagnosticos = new ArrayList<>();

    CitaDiagnostico(Date fechaHora, int duracionMin, Sala sala, Paciente paciente, Doctor doctor) {
        super(fechaHora, duracionMin, sala, paciente);
        this.doctor = doctor;

        // doctorNoEsElPropioPaciente: el doctor no tiene el mismo dni que el paciente de la cita
        assert !this.doctor.getDni().equals(getPaciente().getDni())
                : "doctorNoEsElPropioPaciente: " + this.doctor + " es el propio paciente";
    }

    /** Vincula un diagnóstico a esta cita (el doctor abre el diagnóstico tras la cita). [RF-03] */
    public void registrarDiagnostico(Diagnostico d) {
        diagnosticos.add(d);
        d.setCitaDiagnostico(this);
        this.marcarCompletado();

        // diagnosticosSoloEnCitaRealizada: si la cita tiene diagnósticos, su estado es REALIZADA
        assert diagnosticos.isEmpty() || getEstado() == EstadoCita.REALIZADA
                : "diagnosticosSoloEnCitaRealizada: estado " + getEstado();
    }
    public Doctor getDoctor() { return doctor; }
    public List<Diagnostico> getDiagnosticos() { return Collections.unmodifiableList(diagnosticos); }

    @Override public String toString() { return "CitaDiagnostico " + super.toString() + ", doctor " + doctor; }
}
