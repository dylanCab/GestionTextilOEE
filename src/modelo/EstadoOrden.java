package modelo;

public enum EstadoOrden {
    ABIERTA("Abierta"),
    EN_PROCESO("En Proceso"),
    CERRADA("Cerrada");

    private final String descripcion;

    EstadoOrden(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
