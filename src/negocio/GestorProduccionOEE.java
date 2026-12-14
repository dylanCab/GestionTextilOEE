package negocio;

import modelo.EstadoMaquina;
import modelo.RegistroTurnoOEE;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorProduccionOEE {
    private final List<RegistroTurnoOEE> turnos;

    public GestorProduccionOEE() {
        this.turnos = new ArrayList<>();
    }

    public void registrarTurno(RegistroTurnoOEE turno) {
        if (turno == null) {
            throw new IllegalArgumentException("El registro de turno no puede ser nulo.");
        }
        if (buscarTurno(turno.getIdTurno()) != null) {
            throw new IllegalArgumentException("Ya existe un turno registrado con el ID: " + turno.getIdTurno());
        }
        EstadoMaquina estadoActual = turno.getMaquina().getEstado();
        if (estadoActual == EstadoMaquina.FUERA_DE_SERVICIO
                || estadoActual == EstadoMaquina.EN_MANTENIMIENTO) {
            throw new IllegalStateException(
                    "No se puede registrar producción en la máquina " + turno.getMaquina().getCodigo()
                            + " porque su estado actual es: " + estadoActual.getDescripcion());
        }
        turnos.add(turno);
    }

    public RegistroTurnoOEE buscarTurno(String idTurno) {
        if (idTurno == null || idTurno.trim().isEmpty()) {
            return null;
        }
        String buscado = idTurno.trim().toUpperCase();
        for (RegistroTurnoOEE t : turnos) {
            if (t.getIdTurno().equals(buscado)) {
                return t;
            }
        }
        return null;
    }

    public List<RegistroTurnoOEE> listarTodos() {
        return Collections.unmodifiableList(turnos);
    }

    public List<RegistroTurnoOEE> listarPorMaquina(String codigoMaquina) {
        List<RegistroTurnoOEE> resultado = new ArrayList<>();
        if (codigoMaquina == null || codigoMaquina.trim().isEmpty()) {
            return resultado;
        }
        String cod = codigoMaquina.trim().toUpperCase();
        for (RegistroTurnoOEE t : turnos) {
            if (t.getMaquina().getCodigo().equals(cod)) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    public void actualizarTurno(String idTurno, double duracionTurnoMin, double paroPlanificadoMin,
                                double paroNoPlanificadoMin, int unidadesProducidas, int unidadesDefectuosas) {
        RegistroTurnoOEE turno = buscarTurno(idTurno);
        if (turno == null) {
            throw new IllegalArgumentException("No se encontró ningún turno con el ID: " + idTurno);
        }
        turno.actualizarDatosTurno(duracionTurnoMin, paroPlanificadoMin, paroNoPlanificadoMin,
                unidadesProducidas, unidadesDefectuosas);
    }

    public void eliminarTurno(String idTurno) {
        RegistroTurnoOEE turno = buscarTurno(idTurno);
        if (turno == null) {
            throw new IllegalArgumentException("No se encontró ningún turno con el ID: " + idTurno);
        }
        turnos.remove(turno);
    }

    public double calcularOEEPromedioPlanta() {
        if (turnos.isEmpty()) {
            return 0.0;
        }
        double suma = 0.0;
        for (RegistroTurnoOEE t : turnos) {
            suma += t.calcularOEEPorcentaje();
        }
        return suma / turnos.size();
    }

    public double calcularOEEPromedioPorMaquina(String codigoMaquina) {
        List<RegistroTurnoOEE> lista = listarPorMaquina(codigoMaquina);
        if (lista.isEmpty()) {
            return 0.0;
        }
        double suma = 0.0;
        for (RegistroTurnoOEE t : lista) {
            suma += t.calcularOEEPorcentaje();
        }
        return suma / lista.size();
    }

    public double calcularPerdidaEconomicaTotalPlanta() {
        double total = 0.0;
        for (RegistroTurnoOEE t : turnos) {
            total += t.calcularPerdidaEconomicaUsd();
        }
        return total;
    }

    public double calcularHorasPerdidasTotalPlanta() {
        double minutos = 0.0;
        for (RegistroTurnoOEE t : turnos) {
            minutos += t.getParoNoPlanificadoMin();
        }
        return minutos / 60.0;
    }

    public double calcularUnidadesPerdidasTotalPlanta() {
        double total = 0.0;
        for (RegistroTurnoOEE t : turnos) {
            total += t.calcularUnidadesPerdidas();
        }
        return total;
    }
}
