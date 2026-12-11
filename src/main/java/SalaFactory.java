enum TipoSala {
    NORMAL,
    URGENCIAS
}

public class SalaFactory {

    public static Sala crearSala(
            TipoSala tipo,
            String nombre,
            int planta) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de sala no puede ser nulo");
        }
        return switch (tipo) {
            case NORMAL -> new Sala(nombre, planta);
            case URGENCIAS -> new SalaUrgencias(nombre, planta);
        };
    }
}