package hospital;

import jdk.jshell.Diag;

import java.util.Date;

/**
 * Diagnóstico abierto por el doctor tras la cita. [RF-03]
 * Contiene observaciones, patología, fecha de inicio y fecha de fin (asignada al dar el alta).
 */
public class Diagnostico {
    private String sintomas;
    private String observaciones;
    private EstadoEnfermedad estado;
    private Date fechaFin;
    private Date fechaInicio;
    private final Patologia patologia;
    private CitaDiagnostico citaDiagnostico;
    private HistorialClinico historialClinico;

    public Diagnostico(String sintomas, String observaciones, Patologia patologia, Date fechaInicio, Paciente paciente) {
        historialClinico = paciente.getHistorial();

        for(Diagnostico diag : historialClinico.getDiagnosticosActivos()){
            if(diag.patologia == patologia){
                throw new RuntimeException("El paciente ya tiene esta patología");
            }
        }
        this.sintomas = sintomas;
        this.observaciones = observaciones;
        this.patologia = patologia;
        this.fechaInicio = fechaInicio;
        this.estado = EstadoEnfermedad.ACTIVA;
    }

    /** [RF-04] Da el alta: la patología queda SUPERADA y se fija la fecha de fin. */
    public void darAlta(Date fechaFin) {
        this.fechaFin = fechaFin;
        this.estado = EstadoEnfermedad.SUPERADA;
    }

    /** [RF-05][RF-06][RF-11] COMMAND: aplica la estrategia de tratamiento al paciente. */
    public void ejecutarTratamiento(Paciente p, InterfazTratamiento t) { t.aplicar(p); }

    public EstadoEnfermedad getEstado() { return estado; }
    public String getObservaciones() { return observaciones; }
    public String getSintomas() { return sintomas; }
    public Patologia getPatologia() { return patologia; }
    public Date getFechaInicio() { return fechaInicio; }
    public Date getFechaFin() { return fechaFin; }
    public CitaDiagnostico getCitaDiagnostico() { return citaDiagnostico; }
    void setCitaDiagnostico(CitaDiagnostico c) { this.citaDiagnostico = c; }

    @Override public String toString() { return patologia + " [" + estado + "]"; }
}
