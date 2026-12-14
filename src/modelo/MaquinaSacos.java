package modelo;

public class MaquinaSacos extends MaquinaRectilinea {
    private double velocidadCarroMs;
    private double tiempoCicloPrendaMin;

    public MaquinaSacos(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                        double potenciaMotorKw, double horasOperacion,
                        double horasLimitePreventivo, double valorProduccionHoraUsd,
                        double anchoFonturaPulg, int numeroSistemasCarro,
                        double velocidadCarroMs, double tiempoCicloPrendaMin) {
        super(codigo, marcaModelo, galga, cantidadAgujas, potenciaMotorKw, horasOperacion,
                horasLimitePreventivo, valorProduccionHoraUsd, anchoFonturaPulg, numeroSistemasCarro);
        setVelocidadCarroMs(velocidadCarroMs);
        setTiempoCicloPrendaMin(tiempoCicloPrendaMin);
        actualizarEstadoSegunDesgaste();
    }

    @Override
    public double calcularFactorEsfuerzo() {
        double extraCarro = Math.max(0.0, (velocidadCarroMs - 1.0) * 0.15);
        double extraSistemas = getNumeroSistemasCarro() * 0.03;
        double extraAgujas = getCantidadAgujas() / 5000.0;
        return 1.0 + extraCarro + extraSistemas + extraAgujas;
    }

    @Override
    public double calcularProduccionTeorica(double minutosOp) {
        if (minutosOp <= 0) {
            return 0.0;
        }
        return minutosOp / tiempoCicloPrendaMin;
    }

    @Override
    public String obtenerTipoMaquina() {
        return "Rectilínea - Sacos";
    }

    public double getVelocidadCarroMs() {
        return velocidadCarroMs;
    }

    public void setVelocidadCarroMs(double velocidadCarroMs) {
        if (velocidadCarroMs <= 0) {
            throw new IllegalArgumentException("La velocidad del carro (m/s) debe ser mayor a 0.");
        }
        this.velocidadCarroMs = velocidadCarroMs;
    }

    public double getTiempoCicloPrendaMin() {
        return tiempoCicloPrendaMin;
    }

    public void setTiempoCicloPrendaMin(double tiempoCicloPrendaMin) {
        if (tiempoCicloPrendaMin <= 0) {
            throw new IllegalArgumentException("El tiempo de ciclo por prenda (min) debe ser mayor a 0.");
        }
        this.tiempoCicloPrendaMin = tiempoCicloPrendaMin;
    }
}
