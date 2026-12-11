import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;

public abstract class Persona {

	private String dni;
	private String nombre;
	private String apellidos;
	private Date fechaNacimiento;
	private String telefono;

	protected Persona() {
	}

	public Persona(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono) {
		ReglasDominio.validarDni(dni);
		ReglasDominio.validarTelefono(telefono);
		ReglasDominio.validarFechaCivil(fechaNacimiento);
		this.dni = dni;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.fechaNacimiento = fechaNacimiento;
		this.telefono = telefono;
	}

	// Atributo derivado: sin variable y sin setter, solo lectura
	public int getEdad() {
		if (fechaNacimiento == null) {
			return -1;
		}
		LocalDate nacimiento = fechaNacimiento.toInstant()
				.atZone(ZoneId.systemDefault())
				.toLocalDate();
		return Period.between(nacimiento, LocalDate.now()).getYears();
	}

	public String getDni() {
		return dni;
	}

	public String getNombre() {
		return nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public Date getFechaNacimiento() {
		return fechaNacimiento;
	}

	public String getTelefono() {
		return telefono;
	}

	private void setDni(String dni) {
		this.dni = dni;
	}

	private void setNombre(String nombre) {
		this.nombre = nombre;
	}

	private void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	private void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	private void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public void changeData(
			String dni,
			String nombre,
			String apellidos,
			Date fechaNacimiento,
			String telefono) {
		if (dni != null) {
			ReglasDominio.validarDni(dni);
		}
		if (telefono != null) {
			ReglasDominio.validarTelefono(telefono);
		}
		if (fechaNacimiento != null) {
			ReglasDominio.validarFechaCivil(fechaNacimiento);
		}
		if (dni != null) {
			this.setDni(dni);
		}
		if (nombre != null) {
			this.setNombre(nombre);
		}
		if (apellidos != null) {
			this.setApellidos(apellidos);
		}
		if (fechaNacimiento != null) {
			this.setFechaNacimiento(fechaNacimiento);
		}
		if (telefono != null) {
			this.setTelefono(telefono);
		}
	}

	@Override
	public String toString() {
		return "Persona{dni='" + dni + "', nombre='" + nombre + " " + apellidos +
				"', edad=" + getEdad() + ", telefono='" + telefono + "'}";
	}
}
