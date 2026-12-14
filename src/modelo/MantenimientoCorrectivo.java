package modelo;

public class MantenimientoCorrectivo extends OrdenMantenimiento {
    private final TipoFalla tipoFalla;
    private final NivelSeveridad severidad;
    private final double horasParadaInesperada;
    private String causaRaiz;

    public MantenimientoCorrectivo(String idOrden, MaquinaTextil maquina, Tecnico tecnico,
                                   String fechaCreacion, String descripcion, TipoFalla tipoFalla,
                                   NivelSeveridad severidad, double horasParadaInesperada) {
        super(idOrden, maquina, tecnico, fechaCreacion, descripcion);
        if (tipoFalla == null) {
            throw new IllegalArgumentException("El tipo de falla es obligatorio para una orden correctiva.");
        }
        if (severidad == null) {
            throw new IllegalArgumentException("El nivel de severidad es obligatorio.");
        }
        if (horasParadaInesperada < 0) {
            throw new IllegalArgumentException("Las horas de parada inesperada no pueden ser negativas.");
        }
        this.tipoFalla = tipoFalla;
        this.severidad = severidad;
        this.horasParadaInesperada = horasParadaInesperada;
        this.causaRaiz = "";
    }

    public void setCausaRaiz(String causaRaiz) {
        if (causaRaiz == null || causaRaiz.trim().isEmpty()) {
            throw new IllegalArgumentException("La causa raíz es obligatoria para documentar la falla.");
        }
        this.causaRaiz = causaRaiz.trim();
    }

    @Override
    public void cerrarOrden(double horas, double repuestos) {
        if (causaRaiz == null || causaRaiz.trim().isEmpty()) {
            throw new IllegalStateException(
                    "No se puede cerrar una orden correctiva sin registrar previamente la causa raíz.");
        }
        super.cerrarOrden(horas, repuestos);
        getMaquina().restaurarEstadoTrasCorrectivo();
    }

    @Override
    public double calcularLucroCesante() {
        return horasParadaInesperada * getMaquina().getValorProduccionHoraUsd();
    }

    @Override
    public double calcularCostoTotal() {
        double manoObra = getHorasInvertidas() * getTecnico().getTarifaHoraUsd()
                * severidad.getFactorRecargoManoObra();
        return manoObra + getCostoRepuestosUsd() + calcularLucroCesante();
    }

    @Override
    public String obtenerTipoOrden() {
        return "Correctivo";
    }

    public TipoFalla getTipoFalla() {
        return tipoFalla;
    }

    public NivelSeveridad getSeveridad() {
        return severidad;
    }

    public double getHorasParadaInesperada() {
        return horasParadaInesperada;
    }

    public String getCausaRaiz() {
        return causaRaiz;
    }
}
