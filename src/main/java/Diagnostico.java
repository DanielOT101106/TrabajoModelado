import java.util.Date;
import java.util.Objects;

public class Diagnostico {

    HistorialClinico historial;
    CitaDiagnostico citadDiagnostico;
    Patologia patologia;
    Tratamiento tratamiento;
    private Date fecha;
    private String sintomas;
    private String observaciones;
    private EstadoEnfermedad estado;
    private Date fechaFin;

    Diagnostico(HistorialClinico hc, CitaDiagnostico cd, Patologia p, Tratamiento t, String f, String s, String o, EstadoEnfermedad est) {
        this.historial = hc;
        this.citadDiagnostico = cd;
        this.tratamiento = t;
        this.fecha = Fechas.parsear(f);
        this.sintomas = s;
        this.observaciones = o;
        this.estado = est;
        if (t != null) {
            t.establecerDiagnostico(this);
        }

        if (CatalogoPatologias.getInstancia().contiene(p)) {
            this.patologia = p;
        } else {
            throw new IllegalArgumentException("Patologia inexistente");
        }
    }

    public void cerrar() {
        Date fechaCierre = tratamiento != null ? tratamiento.getFechaFin() : null;
        cerrar(fechaCierre != null ? fechaCierre : new Date());
    }

    public void cerrar(Date fechaFin) {
        this.fechaFin = fechaFin;
        this.estado = EstadoEnfermedad.SUPERADA;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public EstadoEnfermedad getEstado() {
        if (estado != null) {
            return estado;
        }
        if (fechaFin == null) {
            return EstadoEnfermedad.ACTIVA;
        }
        return EstadoEnfermedad.SUPERADA;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public String getSintomas() {
        return sintomas;
    }

    public Date getFecha() {
        return fecha;
    }

    public Patologia getPatologia() {
        return patologia;
    }

    void establecerTratamiento(Tratamiento tratamiento) {
        this.tratamiento = tratamiento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Diagnostico d)) {
            return false;
        }
        return Objects.equals(patologia, d.patologia)
                && Objects.equals(fecha, d.fecha);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patologia, fecha);
    }
}
