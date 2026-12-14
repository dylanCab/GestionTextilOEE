package modelo;

public class MaquinaMedias extends MaquinaCircular {
    private int numeroAlimentadores;
    private double tiempoCicloParMin;

    public MaquinaMedias(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                         double potenciaMotorKw, double horasOperacion,
                         double horasLimitePreventivo, double valorProduccionHoraUsd,
                         double diametroCilindroPulg, int velocidadRpm,
                         int numeroAlimentadores, double tiempoCicloParMin) {
        super(codigo, marcaModelo, galga, cantidadAgujas, potenciaMotorKw, horasOperacion,
                horasLimitePreventivo, valorProduccionHoraUsd, diametroCilindroPulg, velocidadRpm);
        setNumeroAlimentadores(numeroAlimentadores);
        setTiempoCicloParMin(tiempoCicloParMin);
        actualizarEstadoSegunDesgaste();
    }

    @Override
    public double calcularFactorEsfuerzo() {
        double extraRpm = Math.max(0.0, (getVelocidadRpm() - 250) / 1500.0);
        double extraAlimentadores = numeroAlimentadores * 0.02;
        double extraAgujas = getCantidadAgujas() / 3000.0;
        return 1.0 + extraRpm + extraAlimentadores + extraAgujas;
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
        return "Circular - Medias";
    }

    public int getNumeroAlimentadores() {
        return numeroAlimentadores;
    }

    public void setNumeroAlimentadores(int numeroAlimentadores) {
        if (numeroAlimentadores <= 0) {
            throw new IllegalArgumentException("El número de alimentadores debe ser mayor a 0.");
        }
        this.numeroAlimentadores = numeroAlimentadores;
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
