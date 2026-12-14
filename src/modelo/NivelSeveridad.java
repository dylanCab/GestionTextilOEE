package modelo;

public enum NivelSeveridad {
    BAJA("Baja", 1.00),
    MEDIA("Media", 1.00),
    CRITICA("Crítica (+25% recargo mano de obra)", 1.25);

    private final String descripcion;
    private final double factorRecargoManoObra;

    NivelSeveridad(String descripcion, double factorRecargoManoObra) {
        this.descripcion = descripcion;
        this.factorRecargoManoObra = factorRecargoManoObra;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getFactorRecargoManoObra() {
        return factorRecargoManoObra;
    }
}
