package hospital;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Superclase de los trabajadores. [RF-08] Mantiene una cola de citas de tratamiento
 * y sabe si está disponible en un intervalo.
 */
public abstract class Empleado extends Persona {
    private String idEmpleado;
    private Date fechaAlta;
    /** Cola de citas de tratamiento en las que participa. [RF-08] */
    private final List<CitaTratamiento> citasTratamiento = new ArrayList<>();

    protected Empleado(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono,
                       String idEmpleado) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono);
        this.idEmpleado = idEmpleado;
        this.fechaAlta = new Date();

        // fechaAltaPosteriorNacimiento: si ambas están definidas, año*10000+mes*100+día de alta > el de nacimiento
        java.text.SimpleDateFormat ymd = new java.text.SimpleDateFormat("yyyyMMdd");
        assert this.fechaAlta == null || getFechaNacimiento() == null
                || Integer.parseInt(ymd.format(this.fechaAlta)) > Integer.parseInt(ymd.format(getFechaNacimiento()))
                : "fechaAltaPosteriorNacimiento: alta " + this.fechaAlta + " <= nacimiento " + getFechaNacimiento();

        // formatoFechaAltaValido: dd/MM/yyyy -> longitud 10, '/' en pos. 3 y 6, día 1-31, mes 1-12, año >= 1900
        assert this.fechaAlta != null : "formatoFechaAltaValido: fechaAlta nula";
        String fAlta = new java.text.SimpleDateFormat("dd/MM/yyyy").format(this.fechaAlta);
        assert fAlta.length() == 10 : "formatoFechaAltaValido: longitud != 10";
        assert fAlta.charAt(2) == '/' && fAlta.charAt(5) == '/' : "formatoFechaAltaValido: separadores incorrectos";
        assert Integer.parseInt(fAlta.substring(0, 2)) >= 1 && Integer.parseInt(fAlta.substring(0, 2)) <= 31
                : "formatoFechaAltaValido: día fuera de rango";
        assert Integer.parseInt(fAlta.substring(3, 5)) >= 1 && Integer.parseInt(fAlta.substring(3, 5)) <= 12
                : "formatoFechaAltaValido: mes fuera de rango";
        assert Integer.parseInt(fAlta.substring(6, 10)) >= 1900 : "formatoFechaAltaValido: año < 1900";
    }

    /** True si no tiene ninguna cita PROGRAMADA que solape con [currentDate, currentDate+minutes). */
    public boolean estaDisponible(Date currentDate, int minutes) {
        for (Cita c : getCitas()) {
            if (c.estaActiva() && c.solapaCon(currentDate, minutes)) return false;
        }
        return true;
    }

    /** Añade una cita a la cola. El empleado base solo admite citas de tratamiento. */
    public void asignarCita(Cita c) {
        if (c instanceof CitaTratamiento) citasTratamiento.add((CitaTratamiento) c);
        else throw new IllegalArgumentException(this + " no puede atender una cita de ese tipo");
    }

    /** Todas las citas en la cola del empleado. */
    public List<Cita> getCitas() { return new ArrayList<>(citasTratamiento); }

    /** [RF-08] Elimina de la cola las citas completadas o anuladas. */
    public void depurarCitas() { citasTratamiento.removeIf(c -> !c.estaActiva()); }

    public String getIdEmpleado() { return idEmpleado; }
    public Date getFechaAlta() { return fechaAlta; }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Empleado empleado = (Empleado) o;
        return Objects.equals(idEmpleado, empleado.idEmpleado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), idEmpleado);
    }
}
