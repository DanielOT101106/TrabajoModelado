package hospital;

import java.util.Date;

/**
 * [RF-10] Doctor especial que puede añadir salas, medicamentos, patologías y empleados.
 * Delega en los catálogos/gestores singleton. [RF-11]
 */
public class Administrador extends Doctor {
    public Administrador(String dni, String nombre, String apellidos, Date fechaNacimiento, String telefono,
                         String idEmpleado, Date fechaAlta, Especialidad especialidad) {
        super(dni, nombre, apellidos, fechaNacimiento, telefono, idEmpleado, fechaAlta, especialidad);
    }

    public void añadirMedicamento(Medicamento m) { CatalogoMedicamentos.getInstancia().añadirMedicamento(m); }
    public void añadirPatologia(Patologia p) { CatalogoPatologias.getInstancia().añadirPatologia(p); }
    public void añadirEmpleado(Empleado e) { GestorEmpleados.getInstancia().añadirEmpleado(e); }

    /** Crea una sala normal o de urgencias según el tipo. */
    public void crearSala(TipoSala tipo, String nombre, int planta) {
        Sala s = (tipo == TipoSala.URGENCIAS) ? new SalaUrgencias(nombre, planta) : new Sala(nombre, planta);
        GestorSalas.getInstancia().añadirSala(s);
    }
}
