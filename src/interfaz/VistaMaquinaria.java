package interfaz;

import modelo.MaquinaBufandas;
import modelo.MaquinaGuantes;
import modelo.MaquinaMedias;
import modelo.MaquinaSacos;
import modelo.MaquinaTextil;
import negocio.GestorMantenimiento;
import negocio.GestorMaquinaria;

import java.util.List;

public class VistaMaquinaria {
    private final MenuPrincipal menu;
    private final GestorMaquinaria gestorMaquinaria;
    private final GestorMantenimiento gestorMantenimiento;

    public VistaMaquinaria(MenuPrincipal menu, GestorMaquinaria gestorMaquinaria,
                           GestorMantenimiento gestorMantenimiento) {
        this.menu = menu;
        this.gestorMaquinaria = gestorMaquinaria;
        this.gestorMantenimiento = gestorMantenimiento;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n--- MÓDULO 1: PARQUE DE MAQUINARIA TEXTIL Y CONTROL DE DESGASTE ---");
            System.out.println("  1. Registrar nueva máquina textil");
            System.out.println("  2. Listar todas las máquinas");
            System.out.println("  3. Consultar máquina por código");
            System.out.println("  4. Actualizar parámetros básicos de una máquina");
            System.out.println("  5. Eliminar máquina");
            System.out.println("  6. Registrar horas trabajadas (recalcula desgaste y estado)");
            System.out.println("  7. Reporte de salud del parque y alertas preventivas");
            System.out.println("  0. Volver al menú principal");
            opcion = menu.leerEnteroEnRango("Seleccione una opción: ", 0, 7);

            try {
                switch (opcion) {
                    case 1: registrarMaquina(); break;
                    case 2: listarMaquinas(); break;
                    case 3: consultarPorCodigo(); break;
                    case 4: actualizarMaquina(); break;
                    case 5: eliminarMaquina(); break;
                    case 6: registrarHorasTrabajo(); break;
                    case 7: mostrarReporteSalud(); break;
                    default: break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  [VALIDACIÓN] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void registrarMaquina() {
        System.out.println("\nTipo de máquina tejedora:");
        System.out.println("  1. Rectilínea — Guantes");
        System.out.println("  2. Rectilínea — Sacos");
        System.out.println("  3. Circular — Medias");
        System.out.println("  4. Circular — Bufandas");
        int tipo = menu.leerEnteroEnRango("Elija tipo (1-4): ", 1, 4);

        String codigo = menu.leerTextoNoVacio("Código único (ej. GUA-02): ");
        String marca = menu.leerTextoNoVacio("Marca y modelo (ej. Shima Seiki SFG): ");
        int galga = menu.leerEnteroMinimo("Galga (ej. 7, 10, 12): ", 1);
        int agujas = menu.leerEnteroMinimo("Cantidad total de agujas: ", 1);
        double potencia = menu.leerDoubleMinimo("Potencia del motor (kW): ", 0, true);
        double horasInit = menu.leerDoubleMinimo("Horas operadas acumuladas inicialmente: ", 0, false);
        double horasLim = menu.leerDoubleMinimo("Límite de horas para preventivo: ", 0, true);
        double valorProd = menu.leerDoubleMinimo("Valor de producción por hora (USD/h): ", 0, true);

        MaquinaTextil nueva;
        if (tipo == 1 || tipo == 2) {
            double ancho = menu.leerDoubleMinimo("Ancho de fontura (pulgadas): ", 0, true);
            int sistemas = menu.leerEnteroEnRango("Número de sistemas de carro (1-6): ", 1, 6);
            if (tipo == 1) {
                int velPalma = menu.leerEnteroMinimo("Velocidad de palma (RPM): ", 1);
                double cicloPar = menu.leerDoubleMinimo("Tiempo de ciclo por par (minutos): ", 0, true);
                nueva = new MaquinaGuantes(codigo, marca, galga, agujas, potencia, horasInit,
                        horasLim, valorProd, ancho, sistemas, velPalma, cicloPar);
            } else {
                double velCarro = menu.leerDoubleMinimo("Velocidad del carro (m/s): ", 0, true);
                double cicloPrenda = menu.leerDoubleMinimo("Tiempo de ciclo por saco (minutos): ", 0, true);
                nueva = new MaquinaSacos(codigo, marca, galga, agujas, potencia, horasInit,
                        horasLim, valorProd, ancho, sistemas, velCarro, cicloPrenda);
            }
        } else {
            double diametro = menu.leerDoubleMinimo("Diámetro del cilindro (pulgadas): ", 0, true);
            int rpm = menu.leerEnteroMinimo("Velocidad nominal (RPM): ", 1);
            if (tipo == 3) {
                int alimentadores = menu.leerEnteroMinimo("Número de alimentadores: ", 1);
                double cicloPar = menu.leerDoubleMinimo("Tiempo de ciclo por par (minutos): ", 0, true);
                nueva = new MaquinaMedias(codigo, marca, galga, agujas, potencia, horasInit,
                        horasLim, valorProd, diametro, rpm, alimentadores, cicloPar);
            } else {
                double longitud = menu.leerDoubleMinimo("Longitud programada de bufanda (cm): ", 0, true);
                double cicloUnidad = menu.leerDoubleMinimo("Tiempo de ciclo por bufanda (minutos): ", 0, true);
                nueva = new MaquinaBufandas(codigo, marca, galga, agujas, potencia, horasInit,
                        horasLim, valorProd, diametro, rpm, longitud, cicloUnidad);
            }
        }

        gestorMaquinaria.registrarMaquina(nueva);
        System.out.println("  [OK] Máquina registrada correctamente: " + nueva);
    }

    private void listarMaquinas() {
        List<MaquinaTextil> lista = gestorMaquinaria.listarTodas();
        if (lista.isEmpty()) {
            System.out.println("  No existen máquinas registradas.");
            return;
        }
        System.out.println("\n--- LISTADO DEL PARQUE DE MAQUINARIA (" + lista.size() + ") ---");
        for (MaquinaTextil m : lista) {
            System.out.println("  " + m);
        }
    }

    private void consultarPorCodigo() {
        String codigo = menu.leerTextoNoVacio("Ingrese el código de la máquina: ");
        MaquinaTextil m = gestorMaquinaria.buscarPorCodigo(codigo);
        if (m == null) {
            System.out.println("  [AVISO] No se encontró ninguna máquina con código " + codigo.toUpperCase());
            return;
        }
        System.out.println("\n  Detalle técnico: " + m);
        System.out.printf("  Factor de esfuerzo mecánico : %.3fx%n", m.calcularFactorEsfuerzo());
        System.out.printf("  Horas restantes estimadas   : %.1f h%n", m.calcularHorasRestantes());
        System.out.printf("  Valor producción / hora     : $%.2f USD/h%n", m.getValorProduccionHoraUsd());
        System.out.printf("  Capacidad teórica turno 8h  : %.1f unidades/pares%n", m.calcularProduccionTeorica(480));
    }

    private void actualizarMaquina() {
        String codigo = menu.leerTextoNoVacio("Código de la máquina a actualizar: ");
        MaquinaTextil m = gestorMaquinaria.buscarPorCodigo(codigo);
        if (m == null) {
            System.out.println("  [AVISO] No existe máquina con código " + codigo.toUpperCase());
            return;
        }
        System.out.println("  Actual: " + m);
        String nuevaMarca = menu.leerTextoNoVacio("Nueva marca/modelo: ");
        double nuevoLimite = menu.leerDoubleMinimo("Nuevo límite de horas preventivas: ", 0, true);
        double nuevoValor = menu.leerDoubleMinimo("Nuevo valor de producción por hora (USD/h): ", 0, true);
        gestorMaquinaria.actualizarParametrosBasicos(codigo, nuevaMarca, nuevoLimite, nuevoValor);
        System.out.println("  [OK] Máquina actualizada: " + m);
    }

    private void eliminarMaquina() {
        String codigo = menu.leerTextoNoVacio("Código de la máquina a eliminar: ");
        boolean tieneActivas = gestorMantenimiento.tieneOrdenesActivasMaquina(codigo);
        gestorMaquinaria.eliminarMaquina(codigo, tieneActivas);
        System.out.println("  [OK] Máquina " + codigo.toUpperCase() + " eliminada correctamente.");
    }

    private void registrarHorasTrabajo() {
        String codigo = menu.leerTextoNoVacio("Código de la máquina: ");
        double horas = menu.leerDoubleMinimo("Horas operativas trabajadas a sumar: ", 0, true);
        gestorMaquinaria.registrarHorasOperacion(codigo, horas);
        MaquinaTextil m = gestorMaquinaria.buscarPorCodigo(codigo);
        System.out.printf("  [OK] Horas actualizadas. Desgaste actual: %.1f%% | Estado: %s%n",
                m.calcularPorcentajeDesgaste(), m.getEstado().getDescripcion());
    }

    private void mostrarReporteSalud() {
        List<MaquinaTextil> alertas = gestorMaquinaria.listarConAlertaOBloqueo();
        System.out.println("\n--- REPORTE DE SALUD Y ALERTAS PREVENTIVAS ---");
        if (alertas.isEmpty()) {
            System.out.println("  Todas las máquinas del taller se encuentran OPERATIVAS (< 85% desgaste).");
            return;
        }
        for (MaquinaTextil m : alertas) {
            System.out.printf("  ! [%s] %-21s | Desgaste: %5.1f%% | Restante: %5.1f h | Estado: %s%n",
                    m.getCodigo(), m.obtenerTipoMaquina(), m.calcularPorcentajeDesgaste(),
                    m.calcularHorasRestantes(), m.getEstado().getDescripcion());
        }
    }
}
