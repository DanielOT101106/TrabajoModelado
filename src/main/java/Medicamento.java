import java.util.Objects;

public class Medicamento {

    CatalogoMedicamentos catalogo;
    private String nombre;
    private boolean requiereReceta;

    Medicamento(String nombre, boolean requiereReceta) {
        this.catalogo = CatalogoMedicamentos.getInstancia();
        this.nombre = nombre;
        this.requiereReceta = requiereReceta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isRequiereReceta() {
        return requiereReceta;
    }

    public void setRequiereReceta(boolean requiereReceta) {
        this.requiereReceta = requiereReceta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Medicamento m)) {
            return false;
        }
        return Objects.equals(
                Normalizador.normalizar(nombre),
                Normalizador.normalizar(m.nombre));
    }

    @Override
    public int hashCode() {
        return Objects.hash(Normalizador.normalizar(nombre));
    }

}