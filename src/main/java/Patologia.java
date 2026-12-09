import java.util.Objects;

public class Patologia {

    CatalogoPatologias catalogo;
    private String name;
    private String descripcion;
    private Urgencia urgencia;
    private CategoriaGeneral categoriaGeneral;

    Patologia(Urgencia urgencia, String name, String descripcion, CategoriaGeneral categoriaGeneral) {
        this.urgencia = urgencia;
        this.name = name;
        this.descripcion = descripcion;
        this.categoriaGeneral = categoriaGeneral;
        this.catalogo = CatalogoPatologias.getInstancia();
    }

    public String getName() {
        return name;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Urgencia getUrgencia() {
        return urgencia;
    }

    public CategoriaGeneral getCategoriaGeneral() {
        return categoriaGeneral;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Patologia p)) {
            return false;
        }
        return Objects.equals(Normalizador.normalizar(name), Normalizador.normalizar(p.name))
                && categoriaGeneral == p.categoriaGeneral;
    }

    @Override
    public int hashCode() {
        return Objects.hash(Normalizador.normalizar(name));
    }

}