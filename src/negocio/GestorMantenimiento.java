package negocio;

import modelo.EspecialidadTecnico;
import modelo.EstadoOrden;
import modelo.MantenimientoCorrectivo;
import modelo.MantenimientoPreventivo;
import modelo.OrdenMantenimiento;
import modelo.Tecnico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorMantenimiento {
    private final List<Tecnico> tecnicos;
    private final List<OrdenMantenimiento> ordenes;

    public GestorMantenimiento() {
        this.tecnicos = new ArrayList<>();
        this.ordenes = new ArrayList<>();
    }

    public void registrarTecnico(Tecnico tecnico) {
        if (tecnico == null) {
            throw new IllegalArgumentException("El técnico no puede ser nulo.");
        }
        if (buscarTecnico(tecnico.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un técnico con el código: " + tecnico.getCodigo());
        }
        tecnicos.add(tecnico);
    }

    public Tecnico buscarTecnico(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        for (Tecnico t : tecnicos) {
            if (t.getCodigo().equals(buscado)) {
                return t;
            }
        }
        return null;
    }

    public List<Tecnico> listarTecnicos() {
        return Collections.unmodifiableList(tecnicos);
    }

    public void actualizarTecnico(String codigo, String nuevoNombre,
                                  EspecialidadTecnico nuevaEspecialidad, double nuevaTarifa) {
        Tecnico tecnico = buscarTecnico(codigo);
        if (tecnico == null) {
            throw new IllegalArgumentException("No existe un técnico con el código: " + codigo);
        }
        tecnico.setNombre(nuevoNombre);
        tecnico.setEspecialidad(nuevaEspecialidad);
        tecnico.setTarifaHoraUsd(nuevaTarifa);
    }

    public void eliminarTecnico(String codigo) {
        Tecnico tecnico = buscarTecnico(codigo);
        if (tecnico == null) {
            throw new IllegalArgumentException("No existe un técnico con el código: " + codigo);
        }
        for (OrdenMantenimiento o : ordenes) {
            if (o.getTecnico().getCodigo().equals(tecnico.getCodigo())
                    && o.getEstado() != EstadoOrden.CERRADA) {
                throw new IllegalStateException(
                        "No se puede eliminar al técnico " + tecnico.getNombre()
                                + " porque tiene órdenes de mantenimiento activas.");
            }
        }
        tecnicos.remove(tecnico);
    }

    public void registrarOrden(OrdenMantenimiento orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de mantenimiento no puede ser nula.");
        }
        if (buscarOrden(orden.getIdOrden()) != null) {
            throw new IllegalArgumentException("Ya existe una orden con el ID: " + orden.getIdOrden());
        }
        if (buscarTecnico(orden.getTecnico().getCodigo()) == null) {
            throw new IllegalArgumentException("El técnico asignado no está registrado en el sistema.");
        }
        ordenes.add(orden);
    }

    public OrdenMantenimiento buscarOrden(String idOrden) {
        if (idOrden == null || idOrden.trim().isEmpty()) {
            return null;
        }
        String buscado = idOrden.trim().toUpperCase();
        for (OrdenMantenimiento o : ordenes) {
            if (o.getIdOrden().equals(buscado)) {
                return o;
            }
        }
        return null;
    }

    public List<OrdenMantenimiento> listarOrdenes() {
        return Collections.unmodifiableList(ordenes);
    }

    public void iniciarOrden(String idOrden) {
        OrdenMantenimiento orden = buscarOrden(idOrden);
        if (orden == null) {
            throw new IllegalArgumentException("No se encontró ninguna orden con ID: " + idOrden);
        }
        for (OrdenMantenimiento otra : ordenes) {
            if (otra != orden
                    && otra.getMaquina().getCodigo().equals(orden.getMaquina().getCodigo())
                    && otra.getEstado() == EstadoOrden.EN_PROCESO) {
                throw new IllegalStateException(
                        "La máquina " + orden.getMaquina().getCodigo()
                                + " ya tiene otra orden EN PROCESO (" + otra.getIdOrden() + ").");
            }
        }
        orden.iniciarOrden();
    }

    public void cerrarOrden(String idOrden, double horas, double repuestos, String causaRaiz) {
        OrdenMantenimiento orden = buscarOrden(idOrden);
        if (orden == null) {
            throw new IllegalArgumentException("No se encontró ninguna orden con ID: " + idOrden);
        }
        if (orden instanceof MantenimientoCorrectivo) {
            MantenimientoCorrectivo corr = (MantenimientoCorrectivo) orden;
            corr.setCausaRaiz(causaRaiz);
            corr.cerrarOrden(horas, repuestos);
        } else {
            orden.cerrarOrden(horas, repuestos);
        }
    }

    public void eliminarOrden(String idOrden) {
        OrdenMantenimiento orden = buscarOrden(idOrden);
        if (orden == null) {
            throw new IllegalArgumentException("No se encontró ninguna orden con ID: " + idOrden);
        }
        if (orden.getEstado() != EstadoOrden.ABIERTA) {
            throw new IllegalStateException(
                    "Solo se pueden eliminar órdenes en estado ABIERTA para preservar la trazabilidad.");
        }
        ordenes.remove(orden);
    }

    public boolean tieneOrdenesActivasMaquina(String codigoMaquina) {
        if (codigoMaquina == null) {
            return false;
        }
        String cod = codigoMaquina.trim().toUpperCase();
        for (OrdenMantenimiento o : ordenes) {
            if (o.getMaquina().getCodigo().equals(cod) && o.getEstado() != EstadoOrden.CERRADA) {
                return true;
            }
        }
        return false;
    }

    public double calcularCostoTotalMantenimiento() {
        double total = 0.0;
        for (OrdenMantenimiento o : ordenes) {
            if (o.getEstado() == EstadoOrden.CERRADA) {
                total += o.calcularCostoTotal();
            }
        }
        return total;
    }

    public double calcularCostoPreventivoTotal() {
        double total = 0.0;
        for (OrdenMantenimiento o : ordenes) {
            if (o.getEstado() == EstadoOrden.CERRADA && o instanceof MantenimientoPreventivo) {
                total += o.calcularCostoTotal();
            }
        }
        return total;
    }

    public double calcularCostoCorrectivoTotal() {
        double total = 0.0;
        for (OrdenMantenimiento o : ordenes) {
            if (o.getEstado() == EstadoOrden.CERRADA && o instanceof MantenimientoCorrectivo) {
                total += o.calcularCostoTotal();
            }
        }
        return total;
    }

    public double calcularLucroCesanteTotal() {
        double total = 0.0;
        for (OrdenMantenimiento o : ordenes) {
            if (o.getEstado() == EstadoOrden.CERRADA) {
                total += o.calcularLucroCesante();
            }
        }
        return total;
    }

    public double calcularMTTRHoras() {
        double sumaHoras = 0.0;
        int cerradasCorrectivas = 0;
        for (OrdenMantenimiento o : ordenes) {
            if (o.getEstado() == EstadoOrden.CERRADA && o instanceof MantenimientoCorrectivo) {
                sumaHoras += o.getHorasInvertidas();
                cerradasCorrectivas++;
            }
        }
        return cerradasCorrectivas == 0 ? 0.0 : sumaHoras / cerradasCorrectivas;
    }
}
