package hospital;

import java.util.ArrayList;
import java.util.List;

/** [RF-11] SINGLETON: gestor de las salas del hospital. */
public class GestorSalas {
    private static GestorSalas instancia;
    private final List<Sala> salas = new ArrayList<>();

    private GestorSalas() { }

    public static GestorSalas getInstancia() {
        if (instancia == null) instancia = new GestorSalas();
        return instancia;
    }
    public Sala buscar(String nombre) {
        for (Sala s : salas) if (s.getNombre().equalsIgnoreCase(nombre)) return s;
        return null;
    }
    public void añadirSala(Sala s) { if (!salas.contains(s)) salas.add(s); }
    /** Auxiliar para el algoritmo de creación de citas. */
    public List<Sala> getSalas() { return new ArrayList<>(salas); }
}
