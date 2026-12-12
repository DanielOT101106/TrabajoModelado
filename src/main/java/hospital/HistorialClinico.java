package hospital;

import java.util.ArrayList;
import java.util.List;

/** [RF-04] Historial del paciente: guarda diagnósticos y distingue activos de pasados. */
public class HistorialClinico {
    private final Paciente paciente;
    private final List<Diagnostico> diagnosticos = new ArrayList<>();

    HistorialClinico(Paciente paciente) { this.paciente = paciente; }

    public void añadorDiagnosticoAHistorial(Diagnostico d) {
        diagnosticos.add(d);

        // sinPatologiaActivaDuplicada: no hay dos diagnósticos ACTIVA/CRONICA con la misma Patologia
        for (int i = 0; i < diagnosticos.size(); i++) {
            Diagnostico a = diagnosticos.get(i);
            if (a.getEstado() == EstadoEnfermedad.SUPERADA) continue;
            for (int j = i + 1; j < diagnosticos.size(); j++) {
                Diagnostico b = diagnosticos.get(j);
                assert b.getEstado() == EstadoEnfermedad.SUPERADA || a.getPatologia() != b.getPatologia()
                        : "sinPatologiaActivaDuplicada: patología activa repetida: " + a.getPatologia();
            }
        }
    }

    /** Diagnósticos cuya patología sigue activa (no superada). */
    public List<Diagnostico> getDiagnosticosActivos() {
        List<Diagnostico> r = new ArrayList<>();
        for (Diagnostico d : diagnosticos) if (d.getEstado() != EstadoEnfermedad.SUPERADA) r.add(d);
        return r;
    }
    /** Diagnósticos cuya patología ya fue superada. */
    public List<Diagnostico> getDiagnosticosPasados() {
        List<Diagnostico> r = new ArrayList<>();
        for (Diagnostico d : diagnosticos) if (d.getEstado() == EstadoEnfermedad.SUPERADA) r.add(d);
        return r;
    }
    /** Acceso por índice (ej. historial.get(0)), usado en el main de ejemplo. */
    public Diagnostico get(int i) { return diagnosticos.get(i); }
}
