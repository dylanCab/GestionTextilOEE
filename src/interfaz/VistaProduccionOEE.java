package interfaz;

import modelo.MaquinaTextil;
import modelo.RegistroTurnoOEE;
import negocio.GestorMaquinaria;
import negocio.GestorProduccionOEE;

import java.util.List;

public class VistaProduccionOEE {
    private final MenuPrincipal menu;
    private final GestorProduccionOEE gestorOEE;
    private final GestorMaquinaria gestorMaquinaria;

    public VistaProduccionOEE(MenuPrincipal menu, GestorProduccionOEE gestorOEE,
                              GestorMaquinaria gestorMaquinaria) {
        this.menu = menu;
        this.gestorOEE = gestorOEE;
        this.gestorMaquinaria = gestorMaquinaria;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n--- MÓDULO 3: TURNOS DE PRODUCCIÓN, PARADAS E INDICADORES OEE ---");
            System.out.println("  1. Registrar parte de turno y calcular OEE");
            System.out.println("  2. Listar todos los turnos registrados");
            System.out.println("  3. Consultar turnos y OEE promedio por máquina");
            System.out.println("  4. Actualizar datos de un turno");
            System.out.println("  5. Eliminar registro de turno");
            System.out.println("  6. Reporte gerencial consolidado de planta (OEE y pérdidas USD)");
            System.out.println("  0. Volver al menú principal");
            opcion = menu.leerEnteroEnRango("Seleccione una opción: ", 0, 6);

            try {
                switch (opcion) {
                    case 1: registrarTurno(); break;
                    case 2: listarTurnos(); break;
                    case 3: consultarPorMaquina(); break;
                    case 4: actualizarTurno(); break;
                    case 5: eliminarTurno(); break;
                    case 6: mostrarReporteConsolidado(); break;
                    default: break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  [VALIDACIÓN] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void registrarTurno() {
        String idTurno = menu.leerTextoNoVacio("ID del turno (ej. TUR-004): ");
        String codMaq = menu.leerTextoNoVacio("Código de la máquina: ");
        MaquinaTextil maquina = gestorMaquinaria.buscarPorCodigo(codMaq);
        if (maquina == null) {
            throw new IllegalArgumentException("No existe una máquina registrada con código: " + codMaq);
        }
        String fecha = menu.leerTextoNoVacio("Fecha del turno (DD/MM/AAAA): ");
        double duracion = menu.leerDoubleMinimo("Duración total del turno (minutos, ej. 480): ", 0, true);
        double paroPlan = menu.leerDoubleMinimo("Paro planificado (cambio hilo/talla, min): ", 0, false);
        double paroNoPlan = menu.leerDoubleMinimo("Paro NO planificado (averías/roturas, min): ", 0, false);
        int producidas = menu.leerEnteroMinimo("Unidades/pares producidos totales: ", 0);
        int defectuosas = menu.leerEnteroMinimo("Unidades/pares defectuosos (huecos/fallas): ", 0);

        RegistroTurnoOEE turno = new RegistroTurnoOEE(idTurno, maquina, fecha, duracion,
                paroPlan, paroNoPlan, producidas, defectuosas);
        gestorOEE.registrarTurno(turno);

        System.out.println("  [OK] Turno registrado y evaluado:");
        System.out.println("  " + turno);
        System.out.printf("       Unidades no fabricadas por avería: %.1f | Pérdida directa: $%.2f USD%n",
                turno.calcularUnidadesPerdidas(), turno.calcularPerdidaEconomicaUsd());
    }

    private void listarTurnos() {
        List<RegistroTurnoOEE> lista = gestorOEE.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("  No existen turnos registrados.");
            return;
        }
        System.out.println("\n--- HISTORIAL DE TURNOS Y OEE (" + lista.size() + ") ---");
        for (RegistroTurnoOEE t : lista) {
            System.out.println("  " + t);
        }
    }

    private void consultarPorMaquina() {
        String codMaq = menu.leerTextoNoVacio("Código de la máquina a consultar: ");
        List<RegistroTurnoOEE> lista = gestorOEE.listarPorMaquina(codMaq);
        if (lista.isEmpty()) {
            System.out.println("  No existen turnos registrados para la máquina " + codMaq.toUpperCase());
            return;
        }
        System.out.println("\n--- TURNOS DE LA MÁQUINA " + codMaq.toUpperCase() + " ---");
        for (RegistroTurnoOEE t : lista) {
            System.out.println("  " + t);
        }
        System.out.printf("  OEE promedio histórico de %s: %.2f%%%n",
                codMaq.toUpperCase(), gestorOEE.calcularOEEPromedioPorMaquina(codMaq));
    }

    private void actualizarTurno() {
        String id = menu.leerTextoNoVacio("ID del turno a actualizar: ");
        RegistroTurnoOEE t = gestorOEE.buscarTurno(id);
        if (t == null) {
            throw new IllegalArgumentException("No existe un turno con ID: " + id);
        }
        System.out.println("  Actual: " + t);
        double duracion = menu.leerDoubleMinimo("Nueva duración total del turno (min): ", 0, true);
        double paroPlan = menu.leerDoubleMinimo("Nuevo paro planificado (min): ", 0, false);
        double paroNoPlan = menu.leerDoubleMinimo("Nuevo paro NO planificado (min): ", 0, false);
        int producidas = menu.leerEnteroMinimo("Nuevas unidades producidas: ", 0);
        int defectuosas = menu.leerEnteroMinimo("Nuevas unidades defectuosas: ", 0);

        gestorOEE.actualizarTurno(id, duracion, paroPlan, paroNoPlan, producidas, defectuosas);
        System.out.println("  [OK] Turno actualizado: " + t);
    }

    private void eliminarTurno() {
        String id = menu.leerTextoNoVacio("ID del turno a eliminar: ");
        gestorOEE.eliminarTurno(id);
        System.out.println("  [OK] Turno " + id.toUpperCase() + " eliminado.");
    }

    private void mostrarReporteConsolidado() {
        double oeePromedio = gestorOEE.calcularOEEPromedioPlanta();
        String estadoPlanta = (oeePromedio < 45.0) ? "CRÍTICO"
                : (oeePromedio < 70.0 ? "MEJORABLE" : "CLASE MUNDIAL TEXTIL");

        System.out.println("\n--- REPORTE GERENCIAL CONSOLIDADO DE PLANTA (OEE Y PÉRDIDAS) ---");
        System.out.printf("  Turnos evaluados en planta            : %d%n", gestorOEE.listarTodos().size());
        System.out.printf("  OEE Promedio Global del Taller        : %.2f%% (%s)%n", oeePromedio, estadoPlanta);
        System.out.printf("  Horas perdidas por paros imprevistos  : %.2f horas%n", gestorOEE.calcularHorasPerdidasTotalPlanta());
        System.out.printf("  Unidades/pares dejados de producir    : %.1f unidades%n", gestorOEE.calcularUnidadesPerdidasTotalPlanta());
        System.out.printf("  PÉRDIDA ECONÓMICA DIRECTA POR PAROS   : $%.2f USD%n", gestorOEE.calcularPerdidaEconomicaTotalPlanta());
    }
}
