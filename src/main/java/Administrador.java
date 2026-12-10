public class Administrador extends Doctor {

    private CatalogoPatologias catalogoPatologias = CatalogoPatologias.getInstancia();
    private CatalogoMedicamentos catalogoMedicamentos = CatalogoMedicamentos.getInstancia();
    private GestorSalas gestorSalas = GestorSalas.getInstancia();
    private GestorEmpleados gestorEmpleados = GestorEmpleados.getInstancia();

    public Administrador() {
        super();
    }

    public void anadirMedicamento(Medicamento m) {
        catalogoMedicamentos.anadir(m);
    }

    public void anadirPatologia(Patologia p) {
        catalogoPatologias.anadir(p);
    }

    public void anadirEmpleado(Empleado empleado) {
        gestorEmpleados.anadirEmpleado(empleado);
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
