import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Date;

final class ReglasDominio {

    private ReglasDominio() {
    }

    static void validarDni(String dni) {
        if (dni == null || !dni.matches("[0-9]{8}[A-Z]")) {
            throw new IllegalArgumentException("El DNI debe tener ocho dígitos y una letra mayúscula");
        }
    }

    static void validarTelefono(String telefono) {
        try {
            if (telefono == null || Integer.parseInt(telefono) <= 0) {
                throw new IllegalArgumentException("El teléfono debe ser un número positivo");
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("El teléfono debe ser un número positivo", exception);
        }
    }

    static void validarFechaAlta(Date fechaAlta, Date fechaNacimiento) {
        validarFechaCivil(fechaAlta);
        validarFechaCivil(fechaNacimiento);
        if (!aFechaLocal(fechaAlta).isAfter(aFechaLocal(fechaNacimiento))) {
            throw new IllegalArgumentException("La fecha de alta debe ser posterior al nacimiento");
        }
    }

    static void validarFechaCivil(Date fecha) {
        if (fecha == null || aFechaLocal(fecha).getYear() < 1) {
            throw new IllegalArgumentException("La fecha civil debe ser válida y posterior al año cero");
        }
    }

    static void validarDuracion(int duracionMin) {
        if (duracionMin <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero");
        }
    }

    static void validarNoSolapamiento(
            LocalDateTime fechaHora,
            int duracionMin,
            Collection<Cita> citas,
            String mensaje) {
        validarDuracion(duracionMin);
        if (fechaHora == null || fechaHora.getYear() < 1) {
            throw new IllegalArgumentException(
                    "La fecha y hora de la cita deben ser válidas y obligatorias");
        }
        LocalDateTime fin = fechaHora.plusMinutes(duracionMin);
        for (Cita cita : citas) {
            if (cita.getEstado() != EstadoCita.PROGRAMADA
                    || cita.getFechaHora() == null
                    || cita.getDuracionMin() <= 0) {
                continue;
            }
            LocalDateTime finExistente = cita.getFechaHora().plusMinutes(cita.getDuracionMin());
            if (fechaHora.isBefore(finExistente) && cita.getFechaHora().isBefore(fin)) {
                throw new IllegalStateException(mensaje);
            }
        }
    }

    static LocalDate aFechaLocal(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    static LocalDate aFechaLocal(LocalDateTime fechaHora) {
        return fechaHora.toLocalDate();
    }

    static void validarFechasTratamiento(Date fechaInicio, Date fechaFin) {
        validarFechaCivil(fechaInicio);
        if (fechaFin != null) {
            validarFechaCivil(fechaFin);
        }
        if (fechaFin != null && !aFechaLocal(fechaInicio).isBefore(aFechaLocal(fechaFin))) {
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior a la fecha de fin");
        }
    }
}
