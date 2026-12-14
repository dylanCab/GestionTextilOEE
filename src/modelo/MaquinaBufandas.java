package modelo;

public class MaquinaBufandas extends MaquinaCircular {
    private double longitudBufandaCm;
    private double tiempoCicloUnidadMin;

    public MaquinaBufandas(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                           double potenciaMotorKw, double horasOperacion,
                           double horasLimitePreventivo, double valorProduccionHoraUsd,
                           double diametroCilindroPulg, int velocidadRpm,
                           double longitudBufandaCm, double tiempoCicloUnidadMin) {
        super(codigo, marcaModelo, galga, cantidadAgujas, potenciaMotorKw, horasOperacion,
                horasLimitePreventivo, valorProduccionHoraUsd, diametroCilindroPulg, velocidadRpm);
        setLongitudBufandaCm(longitudBufandaCm);
        setTiempoCicloUnidadMin(tiempoCicloUnidadMin);
        actualizarEstadoSegunDesgaste();
    }

    @Override
    public double calcularFactorEsfuerzo() {
        double extraRpm = Math.max(0.0, (getVelocidadRpm() - 120) / 1200.0);
        double extraDiametro = getDiametroCilindroPulg() / 100.0;
        double extraAgujas = getCantidadAgujas() / 4000.0;
        return 1.0 + extraRpm + extraDiametro + extraAgujas;
    }

    @Override
    public double calcularProduccionTeorica(double minutosOp) {
        if (minutosOp <= 0) {
            return 0.0;
        }
        return minutosOp / tiempoCicloUnidadMin;
    }

    @Override
    public String obtenerTipoMaquina() {
        return "Circular - Bufandas";
    }

    public double getLongitudBufandaCm() {
        return longitudBufandaCm;
    }

    public void setLongitudBufandaCm(double longitudBufandaCm) {
        if (longitudBufandaCm <= 0) {
            throw new IllegalArgumentException("La longitud de la bufanda (cm) debe ser mayor a 0.");
        }
        this.longitudBufandaCm = longitudBufandaCm;
    }

    public double getTiempoCicloUnidadMin() {
        return tiempoCicloUnidadMin;
    }

    public void setTiempoCicloUnidadMin(double tiempoCicloUnidadMin) {
        if (tiempoCicloUnidadMin <= 0) {
            throw new IllegalArgumentException("El tiempo de ciclo por unidad (min) debe ser mayor a 0.");
        }
        this.tiempoCicloUnidadMin = tiempoCicloUnidadMin;
    }
}
