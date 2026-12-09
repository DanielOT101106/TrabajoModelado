import java.util.*;

public class CatalogoPatologias implements Iterable<Patologia> {

	private Collection<Patologia> patologias;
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

	@Override
	public Iterator<Patologia> iterator() {
		return patologias.iterator();
	}

	public void anadir(Patologia patologia) {
		if (buscar(patologia) == null) {
			patologias.add(patologia);
		} else {
			throw new RuntimeException("Patologia ya existe");
		}
	}

	public boolean contiene(Patologia patologia) {
		return patologias.contains(patologia);
	}

	/**
	 * 
	 * @param name
	 */
	public Patologia buscar(String name) {
		for(Patologia p : this) {
			if(Normalizador.normalizar(name).equals(Normalizador.normalizar(p.getName()))){
				return p;
			}
		}
		return null;
	}

	public Patologia buscar(Patologia s) {
		for(Patologia p : this) {
			if(Normalizador.normalizar(s.getName()).equals(Normalizador.normalizar(p.getName()))){
				return p;
			}
		}
		return null;
	}



}