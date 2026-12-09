import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

public class CatalogoPatologias implements Iterable<Patologia> {

    private Collection<Patologia> patologias;
    private static CatalogoPatologias instancia;

    private CatalogoPatologias() {
        patologias = new ArrayList<>();
    }

    private CatalogoPatologias(Collection<Patologia> patologias) {
        this.patologias = patologias;
    }

    public static CatalogoPatologias getInstancia() {
        if (instancia == null) {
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
            throw new IllegalArgumentException("Patologia ya existe");
        }
    }

    public boolean contiene(Patologia patologia) {
        return patologias.contains(patologia);
    }

    public Patologia buscar(String name) {
        for (Patologia patologia : this) {
            if (Normalizador.normalizar(name)
                    .equals(Normalizador.normalizar(patologia.getName()))) {
                return patologia;
            }
        }
        return null;
    }

    public Patologia buscar(Patologia s) {
        for (Patologia patologia : this) {
            if (Normalizador.normalizar(s.getName())
                    .equals(Normalizador.normalizar(patologia.getName()))) {
                return patologia;
            }
        }
        return null;
    }
}