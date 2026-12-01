public class Medicamento {

	CatalogoMedicamentos catalogo;
	private String nombre;
	private boolean requiereReceta;

	Medicamento(String nombre, boolean requiereReceta) {
		this.catalogo = CatalogoMedicamentos.getInstancia();
		this.nombre = nombre;
		this.requiereReceta = requiereReceta;
	}

	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public boolean isRequiereReceta() {
		return requiereReceta;
	}

	public void setRequiereReceta(boolean requiereReceta) {
		this.requiereReceta = requiereReceta;
	}

}