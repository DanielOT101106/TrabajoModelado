import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Sala {

    private String nombre;
    private int planta;
    private List<Cita> citas;

    public Sala(String nombre, int planta) {
        if (planta <= 0) {
            throw new IllegalArgumentException("La planta debe ser positiva");
        }
        this.nombre = nombre;
        this.planta = planta;
        this.citas = new ArrayList<>();
    }

    public void agregarCitaACola(Cita cita) {
        if (cita != null && !citas.contains(cita)) {
            if (cita.getEstado() == EstadoCita.PROGRAMADA) {
                validarDisponibilidadCita(cita.getFechaHora(), cita.getDuracionMin(), cita);
            }
            citas.add(cita);
            citas.sort(Comparator.comparing(Cita::getFechaHora));
        }
    }

    void validarDisponibilidadCita(
            LocalDateTime fechaHora,
            int duracionMin,
            Cita citaIgnorada) {
        var otrasCitas = citas.stream()
                .filter(cita -> cita != citaIgnorada)
                .toList();
        ReglasDominio.validarNoSolapamiento(
                fechaHora,
                duracionMin,
                otrasCitas,
                "La sala ya tiene una cita en ese horario");
    }

    void eliminarCita(Cita cita) {
        citas.remove(cita);
    }

    public void limpiarCitasFinalizadas() {
        citas.removeIf(this::estaFinalizada);
    }

    public LocalDateTime obtenerSiguienteHuecoLibre(
            LocalDateTime referencia,
            int duracionMin,
            Urgencia urgenciaNueva) {
        HuecoSala hueco = calcularHueco(referencia, duracionMin, urgenciaNueva);
        reprogramarCitasDesplazadas(
                hueco.citasDesplazadas,
                hueco.fechaHora.plusMinutes(duracionMin));
        citas.sort(Comparator.comparing(Cita::getFechaHora));
        return hueco.fechaHora;
    }

    public LocalDateTime calcularSiguienteHuecoLibre(
            LocalDateTime referencia,
            int duracionMin,
            Urgencia urgenciaNueva) {
        return calcularHueco(referencia, duracionMin, urgenciaNueva).fechaHora;
    }

    private HuecoSala calcularHueco(
            LocalDateTime referencia,
            int duracionMin,
            Urgencia urgenciaNueva) {
        LocalDateTime inicioCandidato = referencia;
        citas.sort(Comparator.comparing(Cita::getFechaHora));
        List<Cita> citasDesplazadas;

        while (true) {
            LocalDateTime finCandidato = inicioCandidato.plusMinutes(duracionMin);
            citasDesplazadas = new ArrayList<>();
            boolean hayBloqueo = false;

            for (Cita citaExistente : citas) {
                if (estaFinalizada(citaExistente)) {
                    continue;
                }

                LocalDateTime inicioExistente = citaExistente.getFechaHora();
                LocalDateTime finExistente = inicioExistente.plusMinutes(citaExistente.getDuracionMin());
                if (!seSolapan(inicioCandidato, finCandidato, inicioExistente, finExistente)) {
                    continue;
                }

                if (valorPrioridad(urgenciaNueva) > obtenerPrioridadCita(citaExistente)
                        && !inicioExistente.isBefore(inicioCandidato)) {
                    citasDesplazadas.add(citaExistente);
                } else {
                    inicioCandidato = finExistente;
                    hayBloqueo = true;
                    break;
                }
            }

            if (!hayBloqueo) {
                break;
            }
        }

        return new HuecoSala(inicioCandidato, citasDesplazadas);
    }

    private void reprogramarCitasDesplazadas(
            List<Cita> citasDesplazadas,
            LocalDateTime primerHueco) {
        List<Cita> citasOcupadas = new ArrayList<>(citas);
        citasOcupadas.removeAll(citasDesplazadas);
        citasDesplazadas.sort(Comparator.comparing(Cita::getFechaHora));

        for (Cita cita : citasDesplazadas) {
            LocalDateTime nuevoInicio = buscarHuecoLibre(
                    primerHueco,
                    cita.getDuracionMin(),
                    citasOcupadas);
            cita.reprogramarPorSala(nuevoInicio);
            citasOcupadas.add(cita);
        }
    }

    private LocalDateTime buscarHuecoLibre(
            LocalDateTime referencia,
            int duracionMin,
            List<Cita> citasOcupadas) {
        LocalDateTime candidato = referencia;

        while (true) {
            LocalDateTime finCandidato = candidato.plusMinutes(duracionMin);
            LocalDateTime finConflictoMasCercano = null;

            for (Cita cita : citasOcupadas) {
                if (estaFinalizada(cita)) {
                    continue;
                }

                LocalDateTime inicioCita = cita.getFechaHora();
                LocalDateTime finCita = inicioCita.plusMinutes(cita.getDuracionMin());
                if (seSolapan(candidato, finCandidato, inicioCita, finCita)
                        && (finConflictoMasCercano == null
                        || finCita.isBefore(finConflictoMasCercano))) {
                    finConflictoMasCercano = finCita;
                }
            }

            if (finConflictoMasCercano == null) {
                return candidato;
            }
            candidato = finConflictoMasCercano;
        }
    }

    private boolean seSolapan(
            LocalDateTime inicioPrimero,
            LocalDateTime finPrimero,
            LocalDateTime inicioSegundo,
            LocalDateTime finSegundo) {
        return inicioPrimero.isBefore(finSegundo) && inicioSegundo.isBefore(finPrimero);
    }

    private boolean estaFinalizada(Cita cita) {
        return cita.getEstado() == EstadoCita.REALIZADA
                || cita.getEstado() == EstadoCita.CANCELADA;
    }

    private int obtenerPrioridadCita(Cita c) {
        if (c instanceof CitaDiagnostico citaDiagnostico) {
            return valorPrioridad(citaDiagnostico.getUrgencia());
        }
        if (c instanceof CitaTratamiento citaTratamiento) {
            Tratamiento tratamiento = citaTratamiento.getTratamiento();
            if (tratamiento == null
                    || tratamiento.diagnostico == null
                    || tratamiento.diagnostico.getPatologia() == null) {
                return valorPrioridad(Urgencia.BAJA);
            }
            return valorPrioridad(tratamiento.diagnostico.getPatologia().getUrgencia());
        }
        return valorPrioridad(Urgencia.BAJA);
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
        return List.copyOf(citas);
    }

    private static class HuecoSala {
        private final LocalDateTime fechaHora;
        private final List<Cita> citasDesplazadas;

        private HuecoSala(LocalDateTime fechaHora, List<Cita> citasDesplazadas) {
            this.fechaHora = fechaHora;
            this.citasDesplazadas = citasDesplazadas;
        }
    }
}
