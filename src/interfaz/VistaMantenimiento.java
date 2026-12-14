package interfaz;

import modelo.EspecialidadTecnico;
import modelo.MantenimientoCorrectivo;
import modelo.MantenimientoPreventivo;
import modelo.MaquinaTextil;
import modelo.NivelSeveridad;
import modelo.OrdenMantenimiento;
import modelo.Tecnico;
import modelo.TipoFalla;
import negocio.GestorMantenimiento;
import negocio.GestorMaquinaria;

import java.util.List;

public class VistaMantenimiento {
    private final MenuPrincipal menu;
    private final GestorMantenimiento gestorMantenimiento;
    private final GestorMaquinaria gestorMaquinaria;

    public VistaMantenimiento(MenuPrincipal menu, GestorMantenimiento gestorMantenimiento,
                              GestorMaquinaria gestorMaquinaria) {
        this.menu = menu;
        this.gestorMantenimiento = gestorMantenimiento;
        this.gestorMaquinaria = gestorMaquinaria;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n--- MÓDULO 2: TÉCNICOS, ÓRDENES DE MANTENIMIENTO Y MTTR ---");
            System.out.println("  1. Registrar técnico");
            System.out.println("  2. Listar técnicos");
            System.out.println("  3. Actualizar técnico");
            System.out.println("  4. Eliminar técnico");
            System.out.println("  5. Crear orden de mantenimiento (Preventiva / Correctiva)");
            System.out.println("  6. Listar órdenes de mantenimiento");
            System.out.println("  7. Iniciar orden (ABIERTA -> EN_PROCESO)");
            System.out.println("  8. Cerrar orden (EN_PROCESO -> CERRADA)");
            System.out.println("  9. Eliminar orden abierta");
            System.out.println(" 10. Reporte financiero (costos, lucro cesante y MTTR)");
            System.out.println("  0. Volver al menú principal");
            opcion = menu.leerEnteroEnRango("Seleccione una opción: ", 0, 10);

            try {
                switch (opcion) {
                    case 1: registrarTecnico(); break;
                    case 2: listarTecnicos(); break;
                    case 3: actualizarTecnico(); break;
                    case 4: eliminarTecnico(); break;
                    case 5: crearOrden(); break;
                    case 6: listarOrdenes(); break;
                    case 7: iniciarOrden(); break;
                    case 8: cerrarOrden(); break;
                    case 9: eliminarOrden(); break;
                    case 10: mostrarReporteFinancieroMTTR(); break;
                    default: break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  [VALIDACIÓN] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private EspecialidadTecnico seleccionarEspecialidad() {
        EspecialidadTecnico[] valores = EspecialidadTecnico.values();
        System.out.println("  Especialidades:");
        for (int i = 0; i < valores.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, valores[i].getDescripcion());
        }
        int idx = menu.leerEnteroEnRango("  Seleccione especialidad: ", 1, valores.length);
        return valores[idx - 1];
    }

    private void registrarTecnico() {
        String codigo = menu.leerTextoNoVacio("Código del técnico (ej. TEC-04): ");
        String nombre = menu.leerTextoNoVacio("Nombre completo: ");
        EspecialidadTecnico esp = seleccionarEspecialidad();
        double tarifa = menu.leerDoubleMinimo("Tarifa por hora (USD/h): ", 0, true);
        Tecnico t = new Tecnico(codigo, nombre, esp, tarifa);
        gestorMantenimiento.registrarTecnico(t);
        System.out.println("  [OK] Técnico registrado: " + t);
    }

    private void listarTecnicos() {
        List<Tecnico> lista = gestorMantenimiento.listarTecnicos();
        if (lista.isEmpty()) {
            System.out.println("  No hay técnicos registrados.");
            return;
        }
        System.out.println("\n--- EQUIPO TÉCNICO (" + lista.size() + ") ---");
        for (Tecnico t : lista) {
            System.out.println("  " + t);
        }
    }

    private void actualizarTecnico() {
        String codigo = menu.leerTextoNoVacio("Código del técnico a actualizar: ");
        String nombre = menu.leerTextoNoVacio("Nuevo nombre: ");
        EspecialidadTecnico esp = seleccionarEspecialidad();
        double tarifa = menu.leerDoubleMinimo("Nueva tarifa por hora (USD/h): ", 0, true);
        gestorMantenimiento.actualizarTecnico(codigo, nombre, esp, tarifa);
        System.out.println("  [OK] Técnico actualizado correctamente.");
    }

    private void eliminarTecnico() {
        String codigo = menu.leerTextoNoVacio("Código del técnico a eliminar: ");
        gestorMantenimiento.eliminarTecnico(codigo);
        System.out.println("  [OK] Técnico eliminado correctamente.");
    }

    private void crearOrden() {
        System.out.println("\nTipo de orden:");
        System.out.println("  1. Mantenimiento Preventivo (planificado, reinicia desgaste al cerrar)");
        System.out.println("  2. Mantenimiento Correctivo (avería inesperada, incluye lucro cesante)");
        int tipo = menu.leerEnteroEnRango("Seleccione tipo (1-2): ", 1, 2);

        String idOrden = menu.leerTextoNoVacio("ID de la orden (ej. ORD-003): ");
        String codMaq = menu.leerTextoNoVacio("Código de la máquina: ");
        MaquinaTextil maquina = gestorMaquinaria.buscarPorCodigo(codMaq);
        if (maquina == null) {
            throw new IllegalArgumentException("No existe una máquina registrada con código: " + codMaq);
        }
        String codTec = menu.leerTextoNoVacio("Código del técnico asignado: ");
        Tecnico tecnico = gestorMantenimiento.buscarTecnico(codTec);
        if (tecnico == null) {
            throw new IllegalArgumentException("No existe un técnico registrado con código: " + codTec);
        }
        String fecha = menu.leerTextoNoVacio("Fecha de creación (DD/MM/AAAA): ");
        String desc = menu.leerTextoNoVacio("Descripción del trabajo/falla: ");

        OrdenMantenimiento nueva;
        if (tipo == 1) {
            String protocolo = menu.leerTextoNoVacio("Protocolo de lubricación y calibración: ");
            nueva = new MantenimientoPreventivo(idOrden, maquina, tecnico, fecha, desc, protocolo);
        } else {
            TipoFalla[] fallas = TipoFalla.values();
            System.out.println("  Tipos de falla:");
            for (int i = 0; i < fallas.length; i++) {
                System.out.printf("    %d. %s%n", i + 1, fallas[i].getDescripcion());
            }
            TipoFalla falla = fallas[menu.leerEnteroEnRango("  Seleccione falla: ", 1, fallas.length) - 1];

            NivelSeveridad[] sevs = NivelSeveridad.values();
            System.out.println("  Severidad:");
            for (int i = 0; i < sevs.length; i++) {
                System.out.printf("    %d. %s%n", i + 1, sevs[i].getDescripcion());
            }
            NivelSeveridad sev = sevs[menu.leerEnteroEnRango("  Seleccione severidad: ", 1, sevs.length) - 1];
            double horasParada = menu.leerDoubleMinimo("Horas de parada inesperada en turno: ", 0, false);

            nueva = new MantenimientoCorrectivo(idOrden, maquina, tecnico, fecha, desc, falla, sev, horasParada);
        }

        gestorMantenimiento.registrarOrden(nueva);
        System.out.println("  [OK] Orden creada: " + nueva);
    }

    private void listarOrdenes() {
        List<OrdenMantenimiento> lista = gestorMantenimiento.listarOrdenes();
        if (lista.isEmpty()) {
            System.out.println("  No hay órdenes registradas.");
            return;
        }
        System.out.println("\n--- ÓRDENES DE MANTENIMIENTO (" + lista.size() + ") ---");
        for (OrdenMantenimiento o : lista) {
            System.out.println("  " + o);
        }
    }

    private void iniciarOrden() {
        String id = menu.leerTextoNoVacio("ID de la orden a iniciar: ");
        gestorMantenimiento.iniciarOrden(id);
        OrdenMantenimiento o = gestorMantenimiento.buscarOrden(id);
        System.out.println("  [OK] Orden en ejecución. La máquina " + o.getMaquina().getCodigo()
                + " pasó a estado: " + o.getMaquina().getEstado().getDescripcion());
    }

    private void cerrarOrden() {
        String id = menu.leerTextoNoVacio("ID de la orden a cerrar: ");
        OrdenMantenimiento o = gestorMantenimiento.buscarOrden(id);
        if (o == null) {
            throw new IllegalArgumentException("No existe la orden con ID: " + id);
        }
        double horas = menu.leerDoubleMinimo("Horas efectivas de reparación/intervención: ", 0, true);
        double repuestos = menu.leerDoubleMinimo("Costo de repuestos (USD): ", 0, false);
        String causaRaiz = "";
        if (o instanceof MantenimientoCorrectivo) {
            causaRaiz = menu.leerTextoNoVacio("Causa raíz diagnosticada (obligatoria): ");
        }
        gestorMantenimiento.cerrarOrden(id, horas, repuestos, causaRaiz);
        System.out.printf("  [OK] Orden %s CERRADA.%n", o.getIdOrden());
        System.out.printf("       Lucro cesante : $%.2f USD%n", o.calcularLucroCesante());
        System.out.printf("       Costo total   : $%.2f USD%n", o.calcularCostoTotal());
        System.out.printf("       Nuevo estado de máquina %s: %s (Desgaste: %.1f%%)%n",
                o.getMaquina().getCodigo(),
                o.getMaquina().getEstado().getDescripcion(),
                o.getMaquina().calcularPorcentajeDesgaste());
    }

    private void eliminarOrden() {
        String id = menu.leerTextoNoVacio("ID de la orden ABIERTA a eliminar: ");
        gestorMantenimiento.eliminarOrden(id);
        System.out.println("  [OK] Orden " + id.toUpperCase() + " eliminada.");
    }

    private void mostrarReporteFinancieroMTTR() {
        double mttr = gestorMantenimiento.calcularMTTRHoras();
        System.out.println("\n--- REPORTE FINANCIERO DE MANTENIMIENTO Y CONFIABILIDAD (MTTR) ---");
        System.out.printf("  Costo total Mantenimiento Preventivo : $%.2f USD%n", gestorMantenimiento.calcularCostoPreventivoTotal());
        System.out.printf("  Costo total Mantenimiento Correctivo : $%.2f USD%n", gestorMantenimiento.calcularCostoCorrectivoTotal());
        System.out.printf("    -> Incluye Lucro Cesante (paradas) : $%.2f USD%n", gestorMantenimiento.calcularLucroCesanteTotal());
        System.out.printf("  COSTO TOTAL ACUMULADO                : $%.2f USD%n", gestorMantenimiento.calcularCostoTotalMantenimiento());
        System.out.println("  -----------------------------------------------------------------");
        if (mttr == 0.0) {
            System.out.println("  MTTR (Tiempo Medio de Reparación)    : Sin órdenes correctivas cerradas.");
        } else {
            String evaluacion = (mttr <= 1.8) ? "ÓPTIMO (<= 1.8 h)"
                    : (mttr <= 3.1 ? "ESTÁNDAR SECTORIAL (1.8 - 3.1 h)" : "CRÍTICO (> 3.1 h)");
            System.out.printf("  MTTR (Tiempo Medio de Reparación)    : %.2f horas -> %s%n", mttr, evaluacion);
        }
    }
}
