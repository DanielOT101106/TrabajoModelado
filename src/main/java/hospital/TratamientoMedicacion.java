package hospital;

import java.util.ArrayList;
import java.util.List;

/** [RF-05] Estrategia 1: dar al paciente las recetas de una lista de medicamentos. */
public class TratamientoMedicacion implements InterfazTratamiento {
    private final List<Medicamento> medicamentos;

    public TratamientoMedicacion(List<Medicamento> l) { this.medicamentos = new ArrayList<>(l); }

    @Override
    public void aplicar(Paciente p) {
        for (Medicamento m : medicamentos) {
            if (m == null || !CatalogoMedicamentos.getInstancia().contiene(m))
                throw new IllegalArgumentException("Medicamento inexistente en el catálogo: " + m);
            p.añadirReceta(m);
        }
    }
}
