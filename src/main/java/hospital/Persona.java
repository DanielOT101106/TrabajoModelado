package hospital;

import java.util.Date;
import java.util.Objects;

/** Superclase con los datos personales comunes (dni, nombre, nacimiento, teléfono). */
public abstract class Persona {
    private String dni;
    private String nombre;
    private String apellidos;
    private Date fechaNacimiento;
    private String telefono;
    private static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE";

    protected Persona(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono) {
        if (!dniValido(dni)) {
            throw new IllegalArgumentException("DNI no válido: " + dni);
        }
        this.dni = dni.toUpperCase();
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.telefono = telefono;
    }

    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public Date getFechaNacimiento() { return fechaNacimiento; }
    public String getTelefono() { return telefono; }


    /** Comprueba formato (8 dígitos + letra) y que la letra de control sea correcta. */
    public static boolean dniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Za-z]")) return false;
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letra = Character.toUpperCase(dni.charAt(8));
        return LETRAS_DNI.charAt(numero % 23) == letra;
    }

    @Override
    public String toString() { return nombre + " " + apellidos; }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Persona persona = (Persona) o;
        return Objects.equals(dni, persona.dni);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(dni);
    }
}
