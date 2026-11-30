import java.util.*;

public class Tratamiento {

	Diagnostico diagnostico;
	Collection<CitaTratamiento> citasTratamiento;
	Collection<Medicamento> medicamentos;
	private Date fechaInicio;
	private Date fechaFin;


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
		// TODO - implement Tratamiento.añadirMedicamento
		throw new UnsupportedOperationException();
	}

}