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
        citas.removeIf(cita -> cita.getEstado() == EstadoCita.REALIZADA
                || cita.getEstado() == EstadoCita.CANCELADA);
    }

    public LocalDateTime obtenerSiguienteHuecoLibre(
            LocalDateTime referencia,
            int duracionMin,
            Urgencia urgenciaNueva) {
        LocalDateTime inicioCandidato = referencia;
        citas.sort(Comparator.comparing(Cita::getFechaHora));

        for (Cita citaExistente : citas) {
            LocalDateTime inicioExistente = citaExistente.getFechaHora();
            LocalDateTime finExistente = inicioExistente.plusMinutes(citaExistente.getDuracionMin());

            if (!inicioCandidato.plusMinutes(duracionMin).isAfter(inicioExistente)) {
                break;
            }

            int prioNueva = valorPrioridad(urgenciaNueva);
            int prioExistente = obtenerPrioridadCita(citaExistente);

            if (prioNueva > prioExistente && inicioExistente.isAfter(referencia)) {
                LocalDateTime nuevoInicioExistente = inicioCandidato.plusMinutes(duracionMin);
                citaExistente.reprogramar(nuevoInicioExistente);
                inicioCandidato = nuevoInicioExistente.plusMinutes(citaExistente.getDuracionMin());
            } else {
                if (finExistente.isAfter(inicioCandidato)) {
                    inicioCandidato = finExistente;
                }
            }
        }

        return inicioCandidato;
    }

    private int obtenerPrioridadCita(Cita c) {
        if (!(c instanceof CitaTratamiento citaTratamiento)) {
            return valorPrioridad(Urgencia.BAJA);
        }
        Tratamiento tratamiento = citaTratamiento.getTratamiento();
        if (tratamiento == null
                || tratamiento.diagnostico == null
                || tratamiento.diagnostico.getPatologia() == null) {
            return valorPrioridad(Urgencia.BAJA);
        }
        return valorPrioridad(tratamiento.diagnostico.getPatologia().getUrgencia());
    }

    private int valorPrioridad(Urgencia u) {
        if (u == null) {
            return 1;
        }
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
