package modelo;

public enum TipoFalla {
    ROTURA_AGUJAS_PLATINAS("Rotura de agujas o platinas"),
    FALLA_TARJETA_CONTROL("Falla en tarjeta electrónica de control"),
    DESAJUSTE_CARRO_LEVAS("Desajuste de carro o levas"),
    FALLA_MOTOR_VARIADOR("Falla de motor o variador de frecuencia"),
    ATASCO_TENSION_HILO("Atasco por tensión irregular de hilo");

    private final String descripcion;

    TipoFalla(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
