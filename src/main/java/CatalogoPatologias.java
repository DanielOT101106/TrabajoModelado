import java.util.*;

public class CatalogoPatologias {

	Collection<Patologia> patologias;
	private static CatalogoPatologias instancia;

	private CatalogoPatologias() {
		patologias = new ArrayList<>();
	}

	private CatalogoPatologias(Collection<Patologia> p) {
		patologias = p;
	}

	public static CatalogoPatologias getInstancia() {
		if(instancia == null) {
			instancia = new CatalogoPatologias();
		}
		return instancia;
	}

	/**
	 * 
	 * @param name
	 */
	public Patologia buscar(String name) {
		for(Patologia p : patologias) {
			if(Normalizador.normalizar(name).equals(Normalizador.normalizar(p.getName()))){
				return p;
			}
		}
		return null;
	}

	public Patologia buscar(Patologia s) {
		for(Patologia p : patologias) {
			if(Normalizador.normalizar(s.getName()).equals(Normalizador.normalizar(p.getName()))){
				return p;
			}
		}
		return null;
	}

	/**
	 * 
	 * @param p
	 */
	public void anadirPatologia(Patologia p) {
		// TODO - implement CatalogoPatologias.añadirPatologia
		throw new UnsupportedOperationException();
	}

}