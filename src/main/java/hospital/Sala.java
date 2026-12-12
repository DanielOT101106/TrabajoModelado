package hospital;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Sala del hospital con su cola de citas. [RF-08] */
public class Sala {
    private String nombre;
    private int planta;
    private final List<Cita> citas = new ArrayList<>();

    public Sala(String nombre, int planta) {
        this.nombre = nombre;
        if(planta < 0) throw new RuntimeException("Planta no puede ser menor que 0");
        this.planta = planta;

        // plantaPositiva: planta >= 0
        assert this.planta >= 0 : "plantaPositiva: planta " + this.planta + " de la sala " + this.nombre;
    }

    public String getNombre() { return nombre; }
    public int getPlanta() { return planta; }
    public List<Cita> getCitas() { return new ArrayList<>(citas); }
    public void añadirCita(Cita c) { citas.add(c); }

    /** [RF-08] Elimina de la cola las citas completadas o anuladas. */
    public void depurarCitas() { citas.removeIf(c -> !c.estaActiva()); }

    /** True si ninguna cita programada ocupa la sala en el intervalo. */
    public boolean estaLibre(Date inicio, int minutos) {
        for (Cita c : citas) if (c.estaActiva() && c.solapaCon(inicio, minutos)) return false;
        return true;
    }
    @Override public String toString() { return nombre + " (planta " + planta + ")"; }
}
