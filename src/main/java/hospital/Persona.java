package hospital;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/** Superclase con los datos personales comunes (dni, nombre, nacimiento, teléfono). */
public abstract class Persona {
    private String dni;
    private String nombre;
    private String apellidos;
    private Date fechaNacimiento;
    private String telefono;
    private static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static List<String> DNI_usados = new ArrayList<>();

    protected Persona(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono) {
        if (!dniValido(dni)) {
            throw new IllegalArgumentException("DNI no válido: " + dni);
        }
        if(DNI_usados.contains(dni.toUpperCase())) {
            throw new IllegalArgumentException("DNI existente: " + dni);
        }
        this.dni = dni.toUpperCase();
        DNI_usados.add(dni.toUpperCase());
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        if (Integer.parseInt(telefono) <= 0) {
            throw new IllegalArgumentException("Teléfono no válido:" + telefono);
        }
        this.telefono = telefono;

        // dniValido: 9 caracteres, 8 primeros = entero >= 0 y última = letra MAYÚSCULA de control correcta
        assert dniValido(this.dni) && Character.isUpperCase(this.dni.charAt(8))
                : "dniValido: " + this.dni;

        // telefonoPositivo: telefono > 0 (estrictamente)
        assert Integer.parseInt(this.telefono) > 0 : "telefonoPositivo: " + this.telefono;

        // formatoFechaNacimientoValido: dd/MM/yyyy -> longitud 10, '/' en pos. 3 y 6, día 1-31, mes 1-12, año >= 1900
        assert this.fechaNacimiento != null
                && formatoFechaNacimientoValido(new java.text.SimpleDateFormat("dd/MM/yyyy").format(this.fechaNacimiento))
                : "formatoFechaNacimientoValido: " + this.fechaNacimiento;
    }

    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public Date getFechaNacimiento() { return fechaNacimiento; }
    public String getTelefono() { return telefono; }


    /** Comprueba formato (8 dígitos + letra) y que la letra de control sea correcta. */
    private static boolean dniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Za-z]")) return false;
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letra = Character.toUpperCase(dni.charAt(8));
        return LETRAS_DNI.charAt(numero % 23) == letra;
    }

    private static boolean formatoFechaNacimientoValido(String fecha) {
        if (fecha == null || !fecha.matches("\\d{2}/\\d{2}/\\d{4}")) return false;
        int dia  = Integer.parseInt(fecha.substring(0, 2));
        int mes  = Integer.parseInt(fecha.substring(3, 5));
        int anio = Integer.parseInt(fecha.substring(6, 10));
        return dia >= 1 && dia <= 31 && mes >= 1 && mes <= 12 && anio >= 1900;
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
