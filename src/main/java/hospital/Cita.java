package hospital;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Cita abstracta: fecha/hora de inicio, duración en minutos y estado. [RF-08]
 * Se crea siempre mediante una CitaFactory. [RF-09]
 */
public abstract class Cita {
    private Date fechaHora;
    private int duracionMin;
    private EstadoCita estado;
    private Sala sala;
    private Paciente paciente;

    protected Cita(Date fechaHora, int duracionMin, Sala sala, Paciente paciente) {
        this.fechaHora = fechaHora;
        this.duracionMin = duracionMin;
        this.sala = sala;
        this.paciente = paciente;
        this.estado = EstadoCita.PROGRAMADA;

        // duracionPositiva: duracionMin > 0
        assert this.duracionMin > 0 : "duracionPositiva: " + this.duracionMin;

        // pacienteSinCitasSolapadas: ninguna otra cita NO cancelada del paciente tiene la misma fechaHora
        for (Cita c : this.paciente.getCitas())
            assert c == this || c.getEstado() == EstadoCita.CANCELADA
                    || c.getFechaHora().getTime() != this.fechaHora.getTime()
                    : "pacienteSinCitasSolapadas: " + this.paciente + " ya tiene otra cita a las " + this.fechaHora;

        // salaSinCitasSolapadas: ninguna otra cita NO cancelada de la sala tiene la misma fechaHora
        for (Cita c : this.sala.getCitas())
            assert c == this || c.getEstado() == EstadoCita.CANCELADA
                    || c.getFechaHora().getTime() != this.fechaHora.getTime()
                    : "salaSinCitasSolapadas: " + this.sala + " ya tiene otra cita a las " + this.fechaHora;

        // formatoFechaValido: dd/MM/yyyy -> longitud 10, '/' en pos. 3 y 6, día 1-31, mes 1-12, año >= 1900
        assert this.fechaHora != null : "formatoFechaValido: fechaHora nula";
        String f = new SimpleDateFormat("dd/MM/yyyy").format(this.fechaHora);
        assert f.length() == 10 : "formatoFechaValido: longitud != 10";
        assert f.charAt(2) == '/' && f.charAt(5) == '/' : "formatoFechaValido: separadores incorrectos";
        assert Integer.parseInt(f.substring(0, 2)) >= 1 && Integer.parseInt(f.substring(0, 2)) <= 31
                : "formatoFechaValido: día fuera de rango";
        assert Integer.parseInt(f.substring(3, 5)) >= 1 && Integer.parseInt(f.substring(3, 5)) <= 12
                : "formatoFechaValido: mes fuera de rango";
        assert Integer.parseInt(f.substring(6, 10)) >= 1900 : "formatoFechaValido: año < 1900";
    }

    /** Anula la cita; desaparecerá de las colas en la siguiente depuración. [RF-08] */
    public void cancelar() { estado = EstadoCita.CANCELADA; }

    /** Cambia la fecha/hora y la deja programada. (No revalida disponibilidad.) */
    public void reprogramar(Date fechaHora) {
        this.fechaHora = fechaHora;
        this.estado = EstadoCita.PROGRAMADA;

        // pacienteSinCitasSolapadas: ninguna otra cita NO cancelada del paciente tiene la misma fechaHora
        for (Cita c : this.paciente.getCitas())
            assert c == this || c.getEstado() == EstadoCita.CANCELADA
                    || c.getFechaHora().getTime() != this.fechaHora.getTime()
                    : "pacienteSinCitasSolapadas: " + this.paciente + " ya tiene otra cita a las " + this.fechaHora;

        // salaSinCitasSolapadas: ninguna otra cita NO cancelada de la sala tiene la misma fechaHora
        for (Cita c : this.sala.getCitas())
            assert c == this || c.getEstado() == EstadoCita.CANCELADA
                    || c.getFechaHora().getTime() != this.fechaHora.getTime()
                    : "salaSinCitasSolapadas: " + this.sala + " ya tiene otra cita a las " + this.fechaHora;

        // formatoFechaValido: dd/MM/yyyy -> longitud 10, '/' en pos. 3 y 6, día 1-31, mes 1-12, año >= 1900
        assert this.fechaHora != null : "formatoFechaValido: fechaHora nula";
        String f = new SimpleDateFormat("dd/MM/yyyy").format(this.fechaHora);
        assert f.length() == 10 : "formatoFechaValido: longitud != 10";
        assert f.charAt(2) == '/' && f.charAt(5) == '/' : "formatoFechaValido: separadores incorrectos";
        assert Integer.parseInt(f.substring(0, 2)) >= 1 && Integer.parseInt(f.substring(0, 2)) <= 31
                : "formatoFechaValido: día fuera de rango";
        assert Integer.parseInt(f.substring(3, 5)) >= 1 && Integer.parseInt(f.substring(3, 5)) <= 12
                : "formatoFechaValido: mes fuera de rango";
        assert Integer.parseInt(f.substring(6, 10)) >= 1900 : "formatoFechaValido: año < 1900";
    }

    /** Marca la cita como realizada; saldrá de las colas en la siguiente depuración. [RF-08] */
    public void marcarCompletado() { estado = EstadoCita.REALIZADA; }

    public Paciente getPaciente() { return paciente; }
    public Sala getSala() { return sala; }
    public Date getFechaHora() { return fechaHora; }
    public int getDuracionMin() { return duracionMin; }
    public EstadoCita getEstado() { return estado; }

    // --- auxiliares ---
    boolean estaActiva() { return estado == EstadoCita.PROGRAMADA; }

    /** True si [inicio, inicio+min) se solapa con esta cita. */
    boolean solapaCon(Date inicio, int min) {
        long s1 = fechaHora.getTime(), e1 = s1 + duracionMin * 60000L;
        long s2 = inicio.getTime(),    e2 = s2 + min * 60000L;
        return s1 < e2 && s2 < e1;
    }

    @Override
    public String toString() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fechaHora) + " " + duracionMin + "min, "
                + sala + ", paciente " + paciente + " [" + estado + "]";
    }
}
