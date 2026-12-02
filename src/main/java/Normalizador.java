import java.text.Normalizer;
import java.util.Locale;

public final class Normalizador {

    public static String normalizar(String texto) {
        if (texto == null) return null;

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")       // Eliminar tildes
                .replaceAll("(?U)\\s+", "")     // Eliminar espacios y otros blancos
                .toLowerCase(Locale.ROOT);      // Pasar a minúsculas
    }
}
