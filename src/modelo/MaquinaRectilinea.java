package modelo;

public abstract class MaquinaRectilinea extends MaquinaTextil {
    private double anchoFonturaPulg;
    private int numeroSistemasCarro;

    protected MaquinaRectilinea(String codigo, String marcaModelo, int galga, int cantidadAgujas,
                                double potenciaMotorKw, double horasOperacion,
                                double horasLimitePreventivo, double valorProduccionHoraUsd,
                                double anchoFonturaPulg, int numeroSistemasCarro) {
        super(codigo, marcaModelo, galga, cantidadAgujas, potenciaMotorKw,
                horasOperacion, horasLimitePreventivo, valorProduccionHoraUsd);
        setAnchoFonturaPulg(anchoFonturaPulg);
        setNumeroSistemasCarro(numeroSistemasCarro);
    }

    public double getAnchoFonturaPulg() {
        return anchoFonturaPulg;
    }

    public void setAnchoFonturaPulg(double anchoFonturaPulg) {
        if (anchoFonturaPulg <= 0) {
            throw new IllegalArgumentException("El ancho de fontura (pulgadas) debe ser mayor a 0.");
        }
        this.anchoFonturaPulg = anchoFonturaPulg;
    }

    public int getNumeroSistemasCarro() {
        return numeroSistemasCarro;
    }

    public void setNumeroSistemasCarro(int numeroSistemasCarro) {
        if (numeroSistemasCarro <= 0 || numeroSistemasCarro > 6) {
            throw new IllegalArgumentException("El número de sistemas de carro debe estar entre 1 y 6.");
        }
        this.numeroSistemasCarro = numeroSistemasCarro;
    }
}
