package hospital;

/**
 * Patología. Su urgencia decide el tipo de sala (ALTA → urgencias) [RF-07] y su
 * especialidad requerida decide si hace falta un doctor especialista [RF-06].
 */
public class Patologia {
    private String name;
    private String descripcion;
    private Urgencia urgencia;
    private CategoriaGeneral categoriaGeneral;
    private Especialidad especialidadRequerida;

    public Patologia(String name, String descripcion, Urgencia urgencia,
                     CategoriaGeneral categoriaGeneral, Especialidad especialidadRequerida) {
        this.name = name;
        this.descripcion = descripcion;
        this.urgencia = urgencia;
        this.categoriaGeneral = categoriaGeneral;
        this.especialidadRequerida = especialidadRequerida;
    }
    public String getName() { return name; }
    public String getDescripcion() { return descripcion; }
    public Urgencia getUrgencia() { return urgencia; }
    public CategoriaGeneral getCategoriaGeneral() { return categoriaGeneral; }
    public Especialidad getEspecialidadRequerida() { return especialidadRequerida; }
    @Override public String toString() { return name; }
}
