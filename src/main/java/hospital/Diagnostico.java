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

        // formatoFechaInicioValido: dd/MM/yyyy -> longitud 10, '/' en pos. 3 y 6, día 1-31, mes 1-12, año >= 1900
        assert this.fechaInicio != null : "formatoFechaInicioValido: fechaInicio nula";
        String fIni = new java.text.SimpleDateFormat("dd/MM/yyyy").format(this.fechaInicio);
        assert fIni.length() == 10 : "formatoFechaInicioValido: longitud != 10";
        assert fIni.charAt(2) == '/' && fIni.charAt(5) == '/' : "formatoFechaInicioValido: separadores incorrectos";
        assert Integer.parseInt(fIni.substring(0, 2)) >= 1 && Integer.parseInt(fIni.substring(0, 2)) <= 31
                : "formatoFechaInicioValido: día fuera de rango";
        assert Integer.parseInt(fIni.substring(3, 5)) >= 1 && Integer.parseInt(fIni.substring(3, 5)) <= 12
                : "formatoFechaInicioValido: mes fuera de rango";
        assert Integer.parseInt(fIni.substring(6, 10)) >= 1900 : "formatoFechaInicioValido: año < 1900";

        // estadoYFechaFinCoherentes: fechaFin != null <=> estado == SUPERADA (aquí: ACTIVA y sin fechaFin)
        assert (this.fechaFin != null) == (this.estado == EstadoEnfermedad.SUPERADA)
                : "estadoYFechaFinCoherentes: estado " + this.estado + ", fechaFin " + this.fechaFin;
    }

    /** [RF-04] Da el alta: la patología queda SUPERADA y se fija la fecha de fin. */
    public void darAlta(Date fechaFin) {
        this.fechaFin = fechaFin;
        this.estado = EstadoEnfermedad.SUPERADA;

        // estadoYFechaFinCoherentes: fechaFin != null <=> estado == SUPERADA
        assert (this.fechaFin != null) == (this.estado == EstadoEnfermedad.SUPERADA)
                : "estadoYFechaFinCoherentes: estado " + this.estado + ", fechaFin " + this.fechaFin;

        // fechasDiagnosticoCoherentes (parte fechaFin): fechaFin >= fechaInicio
        assert this.fechaFin == null || this.fechaInicio == null || !this.fechaFin.before(this.fechaInicio)
                : "fechasDiagnosticoCoherentes: fechaFin " + this.fechaFin + " < fechaInicio " + this.fechaInicio;

        // formatoFechaFinValido: si no es nula -> dd/MM/yyyy, longitud 10, '/' en pos. 3 y 6, día 1-31, mes 1-12, año >= 1900
        if (this.fechaFin != null) {
            String fFin = new java.text.SimpleDateFormat("dd/MM/yyyy").format(this.fechaFin);
            assert fFin.length() == 10 : "formatoFechaFinValido: longitud != 10";
            assert fFin.charAt(2) == '/' && fFin.charAt(5) == '/' : "formatoFechaFinValido: separadores incorrectos";
            assert Integer.parseInt(fFin.substring(0, 2)) >= 1 && Integer.parseInt(fFin.substring(0, 2)) <= 31
                    : "formatoFechaFinValido: día fuera de rango";
            assert Integer.parseInt(fFin.substring(3, 5)) >= 1 && Integer.parseInt(fFin.substring(3, 5)) <= 12
                    : "formatoFechaFinValido: mes fuera de rango";
            assert Integer.parseInt(fFin.substring(6, 10)) >= 1900 : "formatoFechaFinValido: año < 1900";
        }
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
    void setCitaDiagnostico(CitaDiagnostico c) {
        this.citaDiagnostico = c;

        // fechasDiagnosticoCoherentes (parte cita): fechaInicio >= fechaHora de la cita
        assert this.fechaInicio == null || this.citaDiagnostico == null
                || !this.fechaInicio.before(this.citaDiagnostico.getFechaHora())
                : "fechasDiagnosticoCoherentes: fechaInicio " + this.fechaInicio + " < cita " + this.citaDiagnostico.getFechaHora();
    }

    @Override public String toString() { return patologia + " [" + estado + "]"; }
}
