public class Administrador extends Empleado {

    private CatalogoPatologias catalogoPatologias = CatalogoPatologias.getInstancia();
    private CatalogoMedicamentos catalogoMedicamentos = CatalogoMedicamentos.getInstancia();
    private GestorSalas gestorSalas = GestorSalas.getInstancia();

    public Administrador() {
        super();
    }

    public void anadirMedicamento(Medicamento m) {
        if (catalogoMedicamentos.buscar(m.getNombre()) == null) {
            catalogoMedicamentos.medicamentos.add(m);
        } else {
            throw new RuntimeException("Medicamento ya existe");
        }
    }

    public void anadirPatologia(Patologia p) {
        if (catalogoPatologias.buscar(p) == null) {
            catalogoPatologias.patologias.add(p);
        } else {
            throw new RuntimeException("Patologia ya existe");
        }
    }

    public void anadirSala(Sala s) {
        if (s == null) {
            throw new IllegalArgumentException("La sala no puede ser nula");
        }
        if (gestorSalas.buscar(s.getNombre()) == null) {
            gestorSalas.anadirSala(s);
        } else {
            throw new RuntimeException("Sala ya existe");
        }
    }

    public Sala crearSala(TipoSala tipo, String nombre, int planta) {
        Sala nuevaSala = SalaFactory.crearSala(tipo, nombre, planta);
        anadirSala(nuevaSala);
        return nuevaSala;
    }
}
