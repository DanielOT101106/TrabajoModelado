package hospital;

/** Medicamento recetable. 'requiereReceta' no se utiliza (según enunciado). */
public class Medicamento {
    private String nombre;
    private boolean requiereReceta;

    public Medicamento(String nombre, boolean requiereReceta) {
        this.nombre = nombre;
        this.requiereReceta = requiereReceta;
    }
    public String getNombre() { return nombre; }
    public boolean isRequiereReceta() { return requiereReceta; }
    @Override public String toString() { return nombre; }
}
