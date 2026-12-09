import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Sala {

    private String nombre;
    private int planta;
    private List<Cita> citas;

    public Sala(String nombre, int planta) {
        this.nombre = nombre;
        this.planta = planta;
        this.citas = new ArrayList<>();
    }

    public void agregarCitaACola(Cita cita) {
        if (cita != null && !citas.contains(cita)) {
            citas.add(cita);
            citas.sort(Comparator.comparing(Cita::getFechaHora));
        }
    }

    public void limpiarCitasFinalizadas() {
        citas.removeIf(c -> c.getEstado() == EstadoCita.REALIZADA
                || c.getEstado() == EstadoCita.CANCELADA);
    }

    public LocalDateTime obtenerSiguienteHuecoLibre(LocalDateTime referencia, int duracionMin, Urgencia urgenciaNueva) {
        LocalDateTime inicioCandidato = referencia;

        // Ordenar por fechaHora actual
        citas.sort(Comparator.comparing(Cita::getFechaHora));

        for (Cita c : citas) {
            LocalDateTime inicioExistente = c.getFechaHora();
            LocalDateTime finExistente = inicioExistente.plusMinutes(c.getDuracionMin());

            // Si la cita nueva termina antes de que empiece la siguiente, cabe en este hueco
            if (!inicioCandidato.plusMinutes(duracionMin).isAfter(inicioExistente)) {
                break;
            }

            // Si hay solapamiento, comparamos prioridad si es CitaTratamiento
            int prioNueva = valorPrioridad(urgenciaNueva);
            int prioExistente = obtenerPrioridadCita(c);

            if (prioNueva > prioExistente && inicioExistente.isAfter(referencia)) {
                // La nueva cita tiene mayor prioridad (ej. MEDIA sobre BAJA):
                // desplazamos la existente hacia adelante
                LocalDateTime nuevoInicioExistente = inicioCandidato.plusMinutes(duracionMin);
                c.reprogramar(nuevoInicioExistente);
                inicioCandidato = nuevoInicioExistente.plusMinutes(c.getDuracionMin());
            } else {
                // Misma o menor prioridad: esperamos a que termine la existente
                if (finExistente.isAfter(inicioCandidato)) {
                    inicioCandidato = finExistente;
                }
            }
        }

        return inicioCandidato;
    }

    private int obtenerPrioridadCita(Cita c) {
        if (c instanceof CitaTratamiento ct && ct.getTratamiento() != null
                && ct.getTratamiento().diagnostico != null
                && ct.getTratamiento().diagnostico.getPatologia() != null) {
            return valorPrioridad(ct.getTratamiento().diagnostico.getPatologia().getUrgencia());
        }
        return valorPrioridad(Urgencia.BAJA);
    }

    private int valorPrioridad(Urgencia u) {
        if (u == null) return 1;
        return switch (u) {
            case ALTA -> 3;
            case MEDIA -> 2;
            case BAJA -> 1;
        };
    }

    public String getNombre() {
        return nombre;
    }

    public int getPlanta() {
        return planta;
    }

    public List<Cita> getCitas() {
        return citas;
    }
}
