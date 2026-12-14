package modelo;

public class RegistroTurnoOEE {
    private final String idTurno;
    private final MaquinaTextil maquina;
    private final String fecha;
    private double duracionTurnoMin;
    private double paroPlanificadoMin;
    private double paroNoPlanificadoMin;
    private int unidadesProducidas;
    private int unidadesDefectuosas;

    public RegistroTurnoOEE(String idTurno, MaquinaTextil maquina, String fecha,
                            double duracionTurnoMin, double paroPlanificadoMin,
                            double paroNoPlanificadoMin, int unidadesProducidas,
                            int unidadesDefectuosas) {
        if (idTurno == null || idTurno.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del turno no puede estar vacío.");
        }
        if (maquina == null) {
            throw new IllegalArgumentException("Debe asociar una máquina válida al turno.");
        }
        if (fecha == null || fecha.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha del turno es obligatoria.");
        }
        this.idTurno = idTurno.trim().toUpperCase();
        this.maquina = maquina;
        this.fecha = fecha.trim();
        actualizarDatosTurno(duracionTurnoMin, paroPlanificadoMin, paroNoPlanificadoMin,
                unidadesProducidas, unidadesDefectuosas);
    }

    public final void actualizarDatosTurno(double duracionTurnoMin, double paroPlanificadoMin,
                                           double paroNoPlanificadoMin, int unidadesProducidas,
                                           int unidadesDefectuosas) {
        if (duracionTurnoMin <= 0) {
            throw new IllegalArgumentException("La duración total del turno (min) debe ser mayor a 0.");
        }
        if (paroPlanificadoMin < 0 || paroNoPlanificadoMin < 0) {
            throw new IllegalArgumentException("Los tiempos de paro no pueden ser negativos.");
        }
        if (paroPlanificadoMin >= duracionTurnoMin) {
            throw new IllegalArgumentException("El paro planificado no puede ser igual o mayor a todo el turno.");
        }
        if (paroPlanificadoMin + paroNoPlanificadoMin > duracionTurnoMin) {
            throw new IllegalArgumentException("La suma de paros supera la duración total del turno.");
        }
        if (unidadesProducidas < 0 || unidadesDefectuosas < 0) {
            throw new IllegalArgumentException("Las unidades producidas y defectuosas no pueden ser negativas.");
        }
        if (unidadesDefectuosas > unidadesProducidas) {
            throw new IllegalArgumentException("Las unidades defectuosas no pueden superar las unidades producidas.");
        }
        this.duracionTurnoMin = duracionTurnoMin;
        this.paroPlanificadoMin = paroPlanificadoMin;
        this.paroNoPlanificadoMin = paroNoPlanificadoMin;
        this.unidadesProducidas = unidadesProducidas;
        this.unidadesDefectuosas = unidadesDefectuosas;
    }

    public double calcularTiempoPlanificadoMin() {
        return duracionTurnoMin - paroPlanificadoMin;
    }

    public double calcularTiempoOperativoMin() {
        return calcularTiempoPlanificadoMin() - paroNoPlanificadoMin;
    }

    public double calcularDisponibilidad() {
        double tPlan = calcularTiempoPlanificadoMin();
        if (tPlan <= 0) {
            return 0.0;
        }
        return calcularTiempoOperativoMin() / tPlan;
    }

    public double calcularRendimiento() {
        double tOp = calcularTiempoOperativoMin();
        double prodTeorica = maquina.calcularProduccionTeorica(tOp);
        if (prodTeorica <= 0) {
            return 0.0;
        }
        return Math.min(1.0, unidadesProducidas / prodTeorica);
    }

    public double calcularCalidad() {
        if (unidadesProducidas == 0) {
            return 0.0;
        }
        return (double) (unidadesProducidas - unidadesDefectuosas) / unidadesProducidas;
    }

    public double calcularOEEPorcentaje() {
        return calcularDisponibilidad() * calcularRendimiento() * calcularCalidad() * 100.0;
    }

    public String clasificarOEE() {
        double oee = calcularOEEPorcentaje();
        if (oee < 45.0) {
            return "CRITICO";
        } else if (oee < 70.0) {
            return "MEJORABLE";
        }
        return "CLASE_MUNDIAL_TEXTIL";
    }

    public double calcularPerdidaEconomicaUsd() {
        return (paroNoPlanificadoMin / 60.0) * maquina.getValorProduccionHoraUsd();
    }

    public double calcularUnidadesPerdidas() {
        return maquina.calcularProduccionTeorica(paroNoPlanificadoMin);
    }

    public String getIdTurno() {
        return idTurno;
    }

    public MaquinaTextil getMaquina() {
        return maquina;
    }

    public String getFecha() {
        return fecha;
    }

    public double getDuracionTurnoMin() {
        return duracionTurnoMin;
    }

    public double getParoPlanificadoMin() {
        return paroPlanificadoMin;
    }

    public double getParoNoPlanificadoMin() {
        return paroNoPlanificadoMin;
    }

    public int getUnidadesProducidas() {
        return unidadesProducidas;
    }

    public int getUnidadesDefectuosas() {
        return unidadesDefectuosas;
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] Máq: %-6s | Fecha: %s | D: %5.1f%% | R: %5.1f%% | C: %5.1f%% | OEE: %5.1f%% (%-20s) | Pérdida: $%.2f",
                idTurno, maquina.getCodigo(), fecha,
                calcularDisponibilidad() * 100.0,
                calcularRendimiento() * 100.0,
                calcularCalidad() * 100.0,
                calcularOEEPorcentaje(),
                clasificarOEE(),
                calcularPerdidaEconomicaUsd()
        );
    }
}
