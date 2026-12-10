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
        ReglasDominio.validarFechasTratamiento(fechaInicio, fechaFin);
        if (diagnostico != null && diagnostico.tratamiento != null) {
            throw new IllegalArgumentException(
                    "El diagnóstico ya tiene un tratamiento asociado");
        }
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
        if (diagnostico != null && this.diagnostico != null && this.diagnostico != diagnostico) {
            throw new IllegalArgumentException(
                    "El tratamiento ya pertenece a otro diagnóstico");
        }
        if (diagnostico != null
                && diagnostico.tratamiento != null
                && diagnostico.tratamiento != this) {
            throw new IllegalArgumentException(
                    "El diagnóstico ya tiene un tratamiento asociado");
        }
        this.diagnostico = diagnostico;
    }

    public void setFechas(String fechaInicio, String fechaFin) {
        Date nuevaFechaInicio = this.fechaInicio;
        Date nuevaFechaFin = this.fechaFin;
        if (fechaInicio != null) {
            nuevaFechaInicio = Fechas.parsear(fechaInicio);
        }
        if (fechaFin != null) {
            nuevaFechaFin = Fechas.parsear(fechaFin);
        }
        ReglasDominio.validarFechasTratamiento(nuevaFechaInicio, nuevaFechaFin);
        validarCitasEnPeriodo(nuevaFechaInicio, nuevaFechaFin);
        this.fechaInicio = nuevaFechaInicio;
        this.fechaFin = nuevaFechaFin;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }


    public void anadirMedicamento(Medicamento m) {
        if (CatalogoMedicamentos.getInstancia().contiene(m)) {
            if (!medicamentos.contains(m)) {
                medicamentos.add(m);
            }
        } else {
            throw new IllegalArgumentException("Medicamento inexistente");
        }
    }

    public void anadirCita(CitaTratamiento c) {
        if (c == null) {
            throw new IllegalArgumentException("La cita de tratamiento no puede ser nula");
        }
        validarCitaEnPeriodo(c);
        if (!citasTratamiento.contains(c)) {
            citasTratamiento.add(c);
        }
    }

    private void validarCitasEnPeriodo(Date inicio, Date fin) {
        for (CitaTratamiento cita : citasTratamiento) {
            validarCitaEnPeriodo(cita, inicio, fin);
        }
    }

    void validarCitaEnPeriodo(CitaTratamiento cita) {
        validarCitaEnPeriodo(cita, fechaInicio, fechaFin);
    }

    void eliminarCita(CitaTratamiento cita) {
        citasTratamiento.remove(cita);
    }

    private static void validarCitaEnPeriodo(
            CitaTratamiento cita, Date inicio, Date fin) {
        if (inicio == null || fin == null) {
            return;
        }
        var fechaCita = ReglasDominio.aFechaLocal(cita.getFechaHora());
        if (fechaCita.isBefore(ReglasDominio.aFechaLocal(inicio))
                || fechaCita.isAfter(ReglasDominio.aFechaLocal(fin))) {
            throw new IllegalArgumentException(
                    "La cita debe estar dentro del periodo del tratamiento");
        }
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