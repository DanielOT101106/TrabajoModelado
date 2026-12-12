package hospital;

import java.util.ArrayList;
import java.util.List;

/** [RF-11] SINGLETON: único catálogo de medicamentos (lo gestiona el administrador). */
public class CatalogoMedicamentos {
    private static CatalogoMedicamentos instancia;
    private final List<Medicamento> medicamentos = new ArrayList<>();

    private CatalogoMedicamentos() { }          // constructor privado: evita más instancias

    public static CatalogoMedicamentos getInstancia() {
        if (instancia == null) instancia = new CatalogoMedicamentos();
        return instancia;
    }

    /** Busca por nombre (sin distinguir mayúsculas). Devuelve null si no existe. */
    public Medicamento buscar(String name) {
        for (Medicamento m : medicamentos) if (m.getNombre().equalsIgnoreCase(name)) return m;
        return null;
    }
    public void añadirMedicamento(Medicamento m) { if (!contiene(m)) medicamentos.add(m); }
    public boolean contiene(Medicamento m) { return medicamentos.contains(m); }
}
