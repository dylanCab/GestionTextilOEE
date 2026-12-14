package modelo;

public abstract class OrdenMantenimiento {
    private final String idOrden;
    private final MaquinaTextil maquina;
    private final Tecnico tecnico;
    private final String fechaCreacion;
    private final String descripcion;
    private double horasInvertidas;
    private double costoRepuestosUsd;
    private EstadoOrden estado;

    protected OrdenMantenimiento(String idOrden, MaquinaTextil maquina, Tecnico tecnico,
                                 String fechaCreacion, String descripcion) {
        if (idOrden == null || idOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de la orden no puede estar vacío.");
        }
        if (maquina == null) {
            throw new IllegalArgumentException("Debe asociar una máquina válida a la orden.");
        }
        if (tecnico == null) {
            throw new IllegalArgumentException("Debe asociar un técnico válido a la orden.");
        }
        if (fechaCreacion == null || fechaCreacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha de creación es obligatoria.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la orden es obligatoria.");
        }
        this.idOrden = idOrden.trim().toUpperCase();
        this.maquina = maquina;
        this.tecnico = tecnico;
        this.fechaCreacion = fechaCreacion.trim();
        this.descripcion = descripcion.trim();
        this.horasInvertidas = 0.0;
        this.costoRepuestosUsd = 0.0;
        this.estado = EstadoOrden.ABIERTA;
    }

    public void iniciarOrden() {
        if (estado != EstadoOrden.ABIERTA) {
            throw new IllegalStateException(
                    "Solo se puede iniciar una orden en estado ABIERTA. Estado actual: " + estado.getDescripcion());
        }
        this.estado = EstadoOrden.EN_PROCESO;
        this.maquina.marcarEnMantenimiento();
    }

    public void cerrarOrden(double horas, double repuestos) {
        if (estado != EstadoOrden.EN_PROCESO) {
            throw new IllegalStateException(
                    "Solo se puede cerrar una orden que esté EN PROCESO. Estado actual: " + estado.getDescripcion());
        }
        if (horas <= 0) {
            throw new IllegalArgumentException("Las horas invertidas deben ser mayores a 0.");
        }
        if (repuestos < 0) {
            throw new IllegalArgumentException("El costo de repuestos no puede ser negativo.");
        }
        this.horasInvertidas = horas;
        this.costoRepuestosUsd = repuestos;
        this.estado = EstadoOrden.CERRADA;
    }

    public abstract double calcularLucroCesante();

    public abstract double calcularCostoTotal();

    public abstract String obtenerTipoOrden();

    public String getIdOrden() {
        return idOrden;
    }

    public MaquinaTextil getMaquina() {
        return maquina;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getHorasInvertidas() {
        return horasInvertidas;
    }

    public double getCostoRepuestosUsd() {
        return costoRepuestosUsd;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        String costoInfo = (estado == EstadoOrden.CERRADA)
                ? String.format("Horas: %.2fh | Lucro Cesante: $%.2f | Total: $%.2f",
                        horasInvertidas, calcularLucroCesante(), calcularCostoTotal())
                : "Pendiente de cierre";
        return String.format("[%s] %-10s | Máq: %-6s | Téc: %-18s | Fecha: %s | Estado: %-10s | %s",
                idOrden, obtenerTipoOrden(), maquina.getCodigo(), tecnico.getNombre(),
                fechaCreacion, estado.getDescripcion(), costoInfo);
    }
}
