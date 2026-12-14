package modelo;

public enum EspecialidadTecnico {
    MECANICA_TEXTIL("Mecánica Textil"),
    ELECTRONICA_CONTROL("Electrónica y Tarjetas de Control"),
    ELECTRICA_POTENCIA("Eléctrica y Variadores de Potencia");

    private final String descripcion;

    EspecialidadTecnico(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
