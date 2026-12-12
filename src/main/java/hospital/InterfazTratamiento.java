package hospital;

/**
 * Patrón COMMAND/STRATEGY [RF-11]: cada estrategia de tratamiento encapsula
 * cómo se trata al paciente. Se ejecuta desde Diagnostico.ejecutarTratamiento().
 */
public interface InterfazTratamiento {
    void aplicar(Paciente p);
}
