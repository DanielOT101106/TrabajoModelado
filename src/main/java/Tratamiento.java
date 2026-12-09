import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Objects;

public class Tratamiento {

    Diagnostico diagnostico;
    Collection<CitaTratamiento> citasTratamiento;
    Collection<Medicamento> medicamentos;
    private Date fechaInicio;
    private Date fechaFin;


    Tratamiento(Date fechaInicio, Date fechaFin, Diagnostico diagnostico) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.diagnostico = diagnostico;
        this.citasTratamiento = new ArrayList<>();
        this.medicamentos = new ArrayList<>();
        if (diagnostico != null) {
            diagnostico.establecerTratamiento(this);
        }
    }

    void establecerDiagnostico(Diagnostico diagnostico) {
        this.diagnostico = diagnostico;
    }

    public void setFechas(String fechaInicio, String fechaFin) {
        if (fechaInicio != null) {
            Date fechaIni = Fechas.parsear(fechaInicio);
            this.fechaInicio = fechaIni;
        }
        if (fechaFin != null) {
            Date fechaEnd = Fechas.parsear(fechaFin);
            this.fechaFin = fechaEnd;
        }
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }


    public void anadirMedicamento(Medicamento m) {
        if (CatalogoMedicamentos.getInstancia().contiene(m)) {
            medicamentos.add(m);
        } else {
            throw new IllegalArgumentException("Medicamento inexistente");
        }
    }

    public void anadirCita(CitaTratamiento c) {
        citasTratamiento.add(c);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tratamiento t)) {
            return false;
        }
        return fechaInicio.equals(t.fechaInicio)
                && fechaFin.equals(t.fechaFin)
                && diagnostico.equals(t.diagnostico)
                && citasTratamiento.equals(t.citasTratamiento)
                && medicamentos.equals(t.medicamentos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.fechaInicio,
                this.fechaFin,
                this.diagnostico,
                this.citasTratamiento,
                this.medicamentos);
    }

}