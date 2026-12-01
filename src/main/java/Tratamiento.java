import java.util.*;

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
	}

	public void setFechas(String fechaInicio, String fechaFin) {
		if(fechaInicio != null){
			Date fechaIni = Fechas.parsear(fechaInicio);
			this.fechaInicio = fechaIni;
		}
		if(fechaFin != null){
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


	/**
	 * 
	 * @param m
	 */
	public void anadirMedicamento(Medicamento m) {
		if(CatalogoMedicamentos.getInstancia().medicamentos.contains(m)){
			medicamentos.add(m);
		} else {
			throw new IllegalArgumentException("Medicamento inexistente");
		}
	}

	public void anadirCita(CitaTratamiento c) {
		citasTratamiento.add(c);
	}

}