package negocio;

import modelo.EstadoMaquina;
import modelo.MaquinaTextil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorMaquinaria {
    private final List<MaquinaTextil> maquinas;

    public GestorMaquinaria() {
        this.maquinas = new ArrayList<>();
    }

    public void registrarMaquina(MaquinaTextil maquina) {
        if (maquina == null) {
            throw new IllegalArgumentException("La máquina a registrar no puede ser nula.");
        }
        if (buscarPorCodigo(maquina.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una máquina registrada con el código: " + maquina.getCodigo());
        }
        maquinas.add(maquina);
    }

    public MaquinaTextil buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        for (MaquinaTextil m : maquinas) {
            if (m.getCodigo().equals(buscado)) {
                return m;
            }
        }
        return null;
    }

    public List<MaquinaTextil> listarTodas() {
        return Collections.unmodifiableList(maquinas);
    }

    public List<MaquinaTextil> listarConAlertaOBloqueo() {
        List<MaquinaTextil> resultado = new ArrayList<>();
        for (MaquinaTextil m : maquinas) {
            if (m.getEstado() != EstadoMaquina.OPERATIVA) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public void actualizarParametrosBasicos(String codigo, String nuevaMarcaModelo,
                                            double nuevoLimitePreventivo, double nuevoValorProduccionHoraUsd) {
        MaquinaTextil maquina = buscarPorCodigo(codigo);
        if (maquina == null) {
            throw new IllegalArgumentException("No se encontró ninguna máquina con el código: " + codigo);
        }
        maquina.setMarcaModelo(nuevaMarcaModelo);
        maquina.setHorasLimitePreventivo(nuevoLimitePreventivo);
        maquina.setValorProduccionHoraUsd(nuevoValorProduccionHoraUsd);
        maquina.actualizarEstadoSegunDesgaste();
    }

    public void registrarHorasOperacion(String codigo, double horas) {
        MaquinaTextil maquina = buscarPorCodigo(codigo);
        if (maquina == null) {
            throw new IllegalArgumentException("No se encontró ninguna máquina con el código: " + codigo);
        }
        maquina.registrarHorasTrabajo(horas);
    }

    public void eliminarMaquina(String codigo, boolean tieneOrdenesActivas) {
        MaquinaTextil maquina = buscarPorCodigo(codigo);
        if (maquina == null) {
            throw new IllegalArgumentException("No se encontró ninguna máquina con el código: " + codigo);
        }
        if (tieneOrdenesActivas) {
            throw new IllegalStateException(
                    "No se puede eliminar la máquina " + maquina.getCodigo()
                            + " porque tiene órdenes de mantenimiento activas (ABIERTA o EN_PROCESO).");
        }
        maquinas.remove(maquina);
    }
}
