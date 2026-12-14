package modelo;

public abstract class MaquinaCircular extends MaquinaTextil {
    private double diametroCilindroPulg;
    private int velocidadRpm;

    protected MaquinaCircular(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                              double potenciaMotorKw, double horasOperacion,
                              double horasLimitePreventivo, double valorProduccionHoraUsd,
                              double diametroCilindroPulg, int velocidadRpm) {
        super(codigo, marcaModelo, galga, cantidadAgujas, potenciaMotorKw,
                horasOperacion, horasLimitePreventivo, valorProduccionHoraUsd);
        setDiametroCilindroPulg(diametroCilindroPulg);
        setVelocidadRpm(velocidadRpm);
    }

    public double getDiametroCilindroPulg() {
        return diametroCilindroPulg;
    }

    public void setDiametroCilindroPulg(double diametroCilindroPulg) {
        if (diametroCilindroPulg <= 0) {
            throw new IllegalArgumentException("El diámetro del cilindro (pulgadas) debe ser mayor a 0.");
        }
        this.diametroCilindroPulg = diametroCilindroPulg;
    }

    public int getVelocidadRpm() {
        return velocidadRpm;
    }

    public void setVelocidadRpm(int velocidadRpm) {
        if (velocidadRpm <= 0) {
            throw new IllegalArgumentException("La velocidad en RPM debe ser mayor a 0.");
        }
        this.velocidadRpm = velocidadRpm;
    }
}
