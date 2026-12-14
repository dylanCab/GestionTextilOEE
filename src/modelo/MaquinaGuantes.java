package modelo;

public class MaquinaGuantes extends MaquinaRectilinea {
    private int velocidadPalmaRpm;
    private double tiempoCicloParMin;

    public MaquinaGuantes(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                          double potenciaMotorKw, double horasOperacion,
                          double horasLimitePreventivo, double valorProduccionHoraUsd,
                          double anchoFonturaPulg, int numeroSistemasCarro,
                          int velocidadPalmaRpm, double tiempoCicloParMin) {
        super(codigo, marcaModelo, galga, cantidadAgujas, potenciaMotorKw, horasOperacion,
                horasLimitePreventivo, valorProduccionHoraUsd, anchoFonturaPulg, numeroSistemasCarro);
        setVelocidadPalmaRpm(velocidadPalmaRpm);
        setTiempoCicloParMin(tiempoCicloParMin);
        actualizarEstadoSegunDesgaste();
    }

    @Override
    public double calcularFactorEsfuerzo() {
        double extraVelocidad = Math.max(0.0, (velocidadPalmaRpm - 180) / 1000.0);
        double extraAgujas = getCantidadAgujas() / 2000.0;
        double extraSistemas = (getNumeroSistemasCarro() - 1) * 0.04;
        return 1.0 + extraVelocidad + extraAgujas + extraSistemas;
    }

    @Override
    public double calcularProduccionTeorica(double minutosOp) {
        if (minutosOp <= 0) {
            return 0.0;
        }
        return minutosOp / tiempoCicloParMin;
    }

    @Override
    public String obtenerTipoMaquina() {
        return "Rectilínea - Guantes";
    }

    public int getVelocidadPalmaRpm() {
        return velocidadPalmaRpm;
    }

    public void setVelocidadPalmaRpm(int velocidadPalmaRpm) {
        if (velocidadPalmaRpm <= 0) {
            throw new IllegalArgumentException("La velocidad de palma (RPM) debe ser mayor a 0.");
        }
        this.velocidadPalmaRpm = velocidadPalmaRpm;
    }

    public double getTiempoCicloParMin() {
        return tiempoCicloParMin;
    }

    public void setTiempoCicloParMin(double tiempoCicloParMin) {
        if (tiempoCicloParMin <= 0) {
            throw new IllegalArgumentException("El tiempo de ciclo por par (min) debe ser mayor a 0.");
        }
        this.tiempoCicloParMin = tiempoCicloParMin;
    }
}
