import java.text.Normalizer;
import java.util.Locale;

public final class Normalizador {

    public static String normalizar(String texto) {
        if (texto == null) {
            return null;
        }

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("(?U)\\s+", "")
                .toLowerCase(Locale.ROOT);
    }
}
