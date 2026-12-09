import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

public class CatalogoMedicamentos implements Iterable<Medicamento> {

    private Collection<Medicamento> medicamentos;
    private static CatalogoMedicamentos instancia;

    private CatalogoMedicamentos() {
        medicamentos = new ArrayList<>();
    }

    public static CatalogoMedicamentos getInstancia() {
        if (instancia == null) {
            instancia = new CatalogoMedicamentos();
        }
        return instancia;
    }

    @Override
    public Iterator<Medicamento> iterator() {
        return medicamentos.iterator();
    }

    public void anadir(Medicamento medicamento) {
        if (buscar(medicamento.getNombre()) == null) {
            medicamentos.add(medicamento);
        } else {
            throw new IllegalArgumentException("Medicamento ya existe");
        }
    }

    public boolean contiene(Medicamento medicamento) {
        return medicamentos.contains(medicamento);
    }

    public Medicamento buscar(String name) {
        for (Medicamento medicamento : this) {
            if (Normalizador.normalizar(medicamento.getNombre())
                    .equals(Normalizador.normalizar(name))) {
                return medicamento;
            }
        }
        return null;
    }
}