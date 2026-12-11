import java.util.ArrayList;
import java.util.Collection;

public class GestorSalas {

    private static GestorSalas instancia;
    private Collection<Sala> salas;

    private GestorSalas() {
        this.salas = new ArrayList<>();
    }

    public static GestorSalas getInstancia() {
        if (instancia == null) {
            instancia = new GestorSalas();
        }
        return instancia;
    }

    public Sala buscar(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (Sala sala : salas) {
            if (nombre.equals(sala.getNombre())) {
                return sala;
            }
        }
        return null;
    }

    public void anadirSala(Sala sala) {
        if (sala != null) {
            salas.add(sala);
        }
    }

    public Collection<Sala> getSalas() {
        return salas;
    }
}
