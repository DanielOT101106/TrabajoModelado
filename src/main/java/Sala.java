import java.util.ArrayList;
import java.util.Collection;

public class Sala {

    private GestorSalas gestor;
    private Collection<Cita> citas;
    private String nombre;
    private int planta;

    public Sala(GestorSalas gestor, String nombre, int planta) {
        this.gestor = (gestor != null) ? gestor : GestorSalas.getInstancia();
        this.nombre = nombre;
        this.planta = planta;
        this.citas = new ArrayList<>();
    }

    public Sala(String nombre, int planta) {
        this(GestorSalas.getInstancia(), nombre, planta);
    }

    public void agregarCita(Cita cita) {
        if (cita != null) {
            this.citas.add(cita);
        }
    }

    public GestorSalas getGestor() {
        return gestor;
    }

    public void setGestor(GestorSalas gestor) {
        this.gestor = gestor;
    }

    public Collection<Cita> getCitas() {
        return citas;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPlanta() {
        return planta;
    }

    public void setPlanta(int planta) {
        this.planta = planta;
    }
}
