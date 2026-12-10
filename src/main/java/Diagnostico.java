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

    Diagnostico(
            HistorialClinico hc,
            CitaDiagnostico cd,
            Patologia p,
            Tratamiento t,
            String f,
            String s,
            String o,
            EstadoEnfermedad est) {
        this(hc, cd, p, t, f, s, o, est, null);
    }

    Diagnostico(
            HistorialClinico hc,
            CitaDiagnostico cd,
            Patologia p,
            Tratamiento t,
            String f,
            String s,
            String o,
            EstadoEnfermedad est,
            Date fechaFin) {
        if (hc == null || cd == null || p == null || est == null) {
            throw new IllegalArgumentException(
                    "El diagnóstico requiere historial, cita, patología y estado");
        }
        this.historial = hc;
        this.citadDiagnostico = cd;
        this.tratamiento = t;
        this.fecha = Fechas.parsear(f);
        this.fechaFin = fechaFin;
        this.sintomas = s;
        this.observaciones = o;
        this.estado = est;
        if (ReglasDominio.aFechaLocal(this.fecha)
                .isBefore(ReglasDominio.aFechaLocal(cd.getFechaHora()))) {
            throw new IllegalArgumentException(
                    "La fecha del diagnóstico no puede ser anterior a la cita");
        }
        validarEstadoYFechaFin();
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
        if (fechaFin == null
                || ReglasDominio.aFechaLocal(fechaFin)
                        .isBefore(ReglasDominio.aFechaLocal(fecha))) {
            throw new IllegalArgumentException(
                    "La fecha de fin debe ser igual o posterior al inicio del diagnóstico");
        }
        this.fechaFin = fechaFin;
        this.estado = EstadoEnfermedad.SUPERADA;
    }

    private void validarEstadoYFechaFin() {
        boolean superada = estado == EstadoEnfermedad.SUPERADA;
        if (superada != (fechaFin != null)
                || (fechaFin != null
                        && ReglasDominio.aFechaLocal(fechaFin)
                                .isBefore(ReglasDominio.aFechaLocal(fecha)))) {
            throw new IllegalArgumentException(
                    "El estado del diagnóstico no es coherente con su fecha de fin");
        }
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
        if (tratamiento != null && this.tratamiento != null && this.tratamiento != tratamiento) {
            throw new IllegalArgumentException(
                    "El diagnóstico ya tiene un tratamiento asociado");
        }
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
