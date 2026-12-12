package hospital;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Paciente del hospital.
 * [RF-01] Sus datos se registran la primera vez que entra (al construirse el objeto).
 * [RF-02] asignarCitaDiagnostico() es el primer método que se llama al entrar.
 */
public class Paciente extends Persona {
    /** Composición 1-1 con el historial clínico. [RF-04] */
    private final HistorialClinico historial;
    /** Citas del paciente (diagnóstico y tratamiento). */
    private final List<Cita> citas = new ArrayList<>();
    /** Medicamentos recetados (asociación "RecetasAsignadas" *-*). [RF-05] */
    private final List<Medicamento> recetasAsignadas = new ArrayList<>();

    public Paciente(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono);
        this.historial = new HistorialClinico(this);
    }

    /**
     * [RF-02] Asigna una cita de diagnóstico (fecha, sala y doctor) y la guarda en sus citas.
     * Todos los diagnósticos duran 30 minutos y requieren un solo doctor. [RF-03]
     */
    public void asignarCitaDiagnostico() {
        Cita c = new CitaDiagnosticoFactory(this).crearCita(CitaDiagnostico.DURACION_MIN);
        citas.add(c);
    }

    public List<Cita> getCitas() { return Collections.unmodifiableList(citas); }
    public HistorialClinico getHistorial() { return historial; }

    // --- métodos auxiliares (no figuran en el diagrama) ---
    /** Guarda una cita (usado también por TratamientoIntervencion). */
    void añadirCita(Cita c) { citas.add(c); }
    /** Añade una receta al paciente. [RF-05] */
    void añadirReceta(Medicamento m) { recetasAsignadas.add(m); }
    public List<Medicamento> getRecetasAsignadas() { return Collections.unmodifiableList(recetasAsignadas); }
}
