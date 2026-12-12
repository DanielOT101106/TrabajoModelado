package hospital;

import java.util.ArrayList;
import java.util.List;

/** [RF-11] SINGLETON: catálogo de patologías (las añade el administrador). */
public class CatalogoPatologias {
    private static CatalogoPatologias instancia;
    private final List<Patologia> patologias = new ArrayList<>();

    private CatalogoPatologias() { }

    public static CatalogoPatologias getInstancia() {
        if (instancia == null) instancia = new CatalogoPatologias();
        return instancia;
    }
    public Patologia buscar(String name) {
        for (Patologia p : patologias) if (p.getName().equalsIgnoreCase(name)) return p;
        return null;
    }
    public void añadirPatologia(Patologia p) { if (!contiene(p)) patologias.add(p); }
    public boolean contiene(Patologia p) { return patologias.contains(p); }
}
