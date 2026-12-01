import java.util.*;

public class CatalogoMedicamentos {

	Collection<Medicamento> medicamentos;
	private static CatalogoMedicamentos instancia;

	private CatalogoMedicamentos() {
		medicamentos = new ArrayList<>();
	}

	public static CatalogoMedicamentos getInstancia() {
		if(instancia == null){
			instancia = new CatalogoMedicamentos();
		}
		return instancia;
	}

	/**
	 * 
	 * @param name
	 */
	public Medicamento buscar(String name) {
		for(Medicamento m: medicamentos){
			if(Normalizador.normalizar(m.getNombre()).equals(Normalizador.normalizar(name))){
				return m;
			}
		}
		return null;
	}


}