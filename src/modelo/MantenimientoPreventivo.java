package modelo;

public class MantenimientoPreventivo extends OrdenMantenimiento {
    private final String protocoloLubricacion;

    public MantenimientoPreventivo(String idOrden, MaquinaTextil maquina, Tecnico tecnico,
                                   String fechaCreacion, String descripcion, String protocoloLubricacion) {
        super(idOrden, maquina, tecnico, fechaCreacion, descripcion);
        if (protocoloLubricacion == null || protocoloLubricacion.trim().isEmpty()) {
            throw new IllegalArgumentException("El protocolo de lubricación/calibración es obligatorio.");
        }
        this.protocoloLubricacion = protocoloLubricacion.trim();
    }

    @Override
    public void cerrarOrden(double horas, double repuestos) {
        super.cerrarOrden(horas, repuestos);
        getMaquina().reiniciarDesgastePorPreventivo();
    }

    @Override
    public double calcularLucroCesante() {
        return 0.0;
    }

    @Override
    public double calcularCostoTotal() {
        double manoObra = getHorasInvertidas() * getTecnico().getTarifaHoraUsd();
        return manoObra + getCostoRepuestosUsd();
    }

    @Override
    public String obtenerTipoOrden() {
        return "Preventivo";
    }

    public String getProtocoloLubricacion() {
        return protocoloLubricacion;
    }
}
