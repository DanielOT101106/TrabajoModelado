public class Administrador extends Empleado{

    private CatalogoPatologias catalogoPatologias = CatalogoPatologias.getInstancia();
    private CatalogoMedicamentos catalogoMedicamentos = CatalogoMedicamentos.getInstancia();
    private GestorSalas gestorSalas = GestorSalas.getInstancia();


    public Administrador() {
        super(null, null, null, null, null, null, null);
        // TODO - Complete constructor
        throw new UnsupportedOperationException();
    }

    public void anadirMedicamento(Medicamento m){
        if(catalogoMedicamentos.buscar(m.getNombre())==null){
            catalogoMedicamentos.medicamentos.add(m);
        } else{
            throw new RuntimeException("Medicamento ya existe");
        }
    }

    public void anadirPatologia(Patologia p){
        if(catalogoPatologias.buscar(p) ==null){
            catalogoPatologias.patologias.add(p);
        } else {
            throw new RuntimeException("Patologia ya existe");
        }
    }

    public void anadirSala(Sala s){
        // TODO - implement Administrador.anadirSala
        throw new UnsupportedOperationException();
    }
}
