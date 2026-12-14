package modelo;

public enum EstadoMaquina {
    OPERATIVA("Operativa"),
    ALERTA_PREVENTIVA("Alerta Preventiva"),
    EN_MANTENIMIENTO("En Mantenimiento"),
    FUERA_DE_SERVICIO("Fuera de Servicio (Bloqueada)");

    private final String descripcion;

    EstadoMaquina(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
