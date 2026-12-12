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

    protected Persona(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono) {
        this.dni = dni;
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
