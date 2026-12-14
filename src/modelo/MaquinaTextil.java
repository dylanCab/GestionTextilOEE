package modelo;

public abstract class MaquinaTextil {
    public static final double UMBRAL_ALERTA_DESGASTE = 85.0;
    public static final double UMBRAL_BLOQUEO_DESGASTE = 100.0;

    private final String codigo;
    private String marcaModelo;
    private int galga;
    private int cantidadAgujas;
    private double potenciaMotorKw;
    private double horasOperacion;
    private double horasLimitePreventivo;
    private double valorProduccionHoraUsd;
    private EstadoMaquina estado;

    protected MaquinaTextil(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                            double potenciaMotorKw, double horasOperacion,
                            double horasLimitePreventivo, double valorProduccionHoraUsd) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de la máquina no puede estar vacío.");
        }
        this.codigo = codigo.trim().toUpperCase();
        setMarcaModelo(marcaModelo);
        setGalga(galga);
        setCantidadAgujas(cantidadAgujas);
        setPotenciaMotorKw(potenciaMotorKw);
        if (horasOperacion < 0) {
            throw new IllegalArgumentException("Las horas de operación iniciales no pueden ser negativas.");
        }
        this.horasOperacion = horasOperacion;
        setHorasLimitePreventivo(horasLimitePreventivo);
        setValorProduccionHoraUsd(valorProduccionHoraUsd);
        this.estado = EstadoMaquina.OPERATIVA;
    }

    public abstract double calcularFactorEsfuerzo();

    public abstract double calcularProduccionTeorica(double minutosOp);

    public abstract String obtenerTipoMaquina();

    public double calcularPorcentajeDesgaste() {
        return (horasOperacion / horasLimitePreventivo) * calcularFactorEsfuerzo() * 100.0;
    }

    public double calcularHorasRestantes() {
        double limiteEfectivo = horasLimitePreventivo / calcularFactorEsfuerzo();
        return Math.max(0.0, limiteEfectivo - horasOperacion);
    }

    public void actualizarEstadoSegunDesgaste() {
        if (estado == EstadoMaquina.EN_MANTENIMIENTO) {
            return;
        }
        double desgaste = calcularPorcentajeDesgaste();
        if (desgaste >= UMBRAL_BLOQUEO_DESGASTE) {
            this.estado = EstadoMaquina.FUERA_DE_SERVICIO;
        } else if (desgaste >= UMBRAL_ALERTA_DESGASTE) {
            this.estado = EstadoMaquina.ALERTA_PREVENTIVA;
        } else {
            this.estado = EstadoMaquina.OPERATIVA;
        }
    }

    public void registrarHorasTrabajo(double horas) {
        if (horas <= 0) {
            throw new IllegalArgumentException("Las horas trabajadas deben ser mayores a 0.");
        }
        if (estado == EstadoMaquina.FUERA_DE_SERVICIO) {
            throw new IllegalStateException(
                    "La máquina " + codigo + " está FUERA DE SERVICIO por desgaste >= 100%. "
                            + "Debe cerrar una orden de mantenimiento preventivo antes de operarla.");
        }
        if (estado == EstadoMaquina.EN_MANTENIMIENTO) {
            throw new IllegalStateException(
                    "La máquina " + codigo + " se encuentra actualmente EN MANTENIMIENTO.");
        }
        this.horasOperacion += horas;
        actualizarEstadoSegunDesgaste();
    }

    public void marcarEnMantenimiento() {
        this.estado = EstadoMaquina.EN_MANTENIMIENTO;
    }

    public void reiniciarDesgastePorPreventivo() {
        this.horasOperacion = 0.0;
        this.estado = EstadoMaquina.OPERATIVA;
    }

    public void restaurarEstadoTrasCorrectivo() {
        this.estado = EstadoMaquina.OPERATIVA;
        actualizarEstadoSegunDesgaste();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarcaModelo() {
        return marcaModelo;
    }

    public void setMarcaModelo(String marcaModelo) {
        if (marcaModelo == null || marcaModelo.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca y modelo no pueden estar vacíos.");
        }
        this.marcaModelo = marcaModelo.trim();
    }

    public int getGalga() {
        return galga;
    }

    public void setGalga(int galga) {
        if (galga <= 0) {
            throw new IllegalArgumentException("La galga debe ser un entero positivo (ej. 7, 10, 12).");
        }
        this.galga = galga;
    }

    public int getCantidadAgujas() {
        return cantidadAgujas;
    }

    public void setCantidadAgujas(int cantidadAgujas) {
        if (cantidadAgujas <= 0) {
            throw new IllegalArgumentException("La cantidad de agujas debe ser mayor a 0.");
        }
        this.cantidadAgujas = cantidadAgujas;
    }

    public double getPotenciaMotorKw() {
        return potenciaMotorKw;
    }

    public void setPotenciaMotorKw(double potenciaMotorKw) {
        if (potenciaMotorKw <= 0) {
            throw new IllegalArgumentException("La potencia del motor (kW) debe ser mayor a 0.");
        }
        this.potenciaMotorKw = potenciaMotorKw;
    }

    public double getHorasOperacion() {
        return horasOperacion;
    }

    public double getHorasLimitePreventivo() {
        return horasLimitePreventivo;
    }

    public void setHorasLimitePreventivo(double horasLimitePreventivo) {
        if (horasLimitePreventivo <= 0) {
            throw new IllegalArgumentException("El límite de horas preventivas debe ser mayor a 0.");
        }
        this.horasLimitePreventivo = horasLimitePreventivo;
    }

    public double getValorProduccionHoraUsd() {
        return valorProduccionHoraUsd;
    }

    public void setValorProduccionHoraUsd(double valorProduccionHoraUsd) {
        if (valorProduccionHoraUsd <= 0) {
            throw new IllegalArgumentException("El valor de producción por hora (USD/h) debe ser mayor a 0.");
        }
        this.valorProduccionHoraUsd = valorProduccionHoraUsd;
    }

    public EstadoMaquina getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] %-22s | %-18s | %dG | %d agujas | %.2f kW | %.1f/%.1f h | Desgaste: %.1f%% | Estado: %s",
                codigo, obtenerTipoMaquina(), marcaModelo, galga, cantidadAgujas,
                potenciaMotorKw, horasOperacion, horasLimitePreventivo,
                calcularPorcentajeDesgaste(), estado.getDescripcion()
        );
    }
}
