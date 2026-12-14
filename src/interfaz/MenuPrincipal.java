package interfaz;

import negocio.GestorMantenimiento;
import negocio.GestorMaquinaria;
import negocio.GestorProduccionOEE;

import java.util.Scanner;

public class MenuPrincipal {
    private final Scanner scanner;
    private final VistaMaquinaria vistaMaquinaria;
    private final VistaMantenimiento vistaMantenimiento;
    private final VistaProduccionOEE vistaProduccionOEE;

    public MenuPrincipal(GestorMaquinaria gestorMaquinaria,
                         GestorMantenimiento gestorMantenimiento,
                         GestorProduccionOEE gestorProduccionOEE) {
        this.scanner = new Scanner(System.in);
        this.vistaMaquinaria = new VistaMaquinaria(this, gestorMaquinaria, gestorMantenimiento);
        this.vistaMantenimiento = new VistaMantenimiento(this, gestorMantenimiento, gestorMaquinaria);
        this.vistaProduccionOEE = new VistaProduccionOEE(this, gestorProduccionOEE, gestorMaquinaria);
    }

    public void iniciar() {
        int opcion;
        do {
            System.out.println("\n======================================================================");
            System.out.println("  ANDESKNIT TEXTIL — SISTEMA DE MANTENIMIENTO Y EFICIENCIA (OEE)");
            System.out.println("======================================================================");
            System.out.println("  1. Módulo 1: Parque de Maquinaria Textil y Control de Desgaste");
            System.out.println("  2. Módulo 2: Técnicos, Órdenes de Mantenimiento y MTTR");
            System.out.println("  3. Módulo 3: Turnos de Producción, Paradas e Indicadores OEE");
            System.out.println("  0. Salir del sistema");
            System.out.println("----------------------------------------------------------------------");
            opcion = leerEnteroEnRango("Seleccione una opción: ", 0, 3);

            switch (opcion) {
                case 1:
                    vistaMaquinaria.mostrarMenu();
                    break;
                case 2:
                    vistaMantenimiento.mostrarMenu();
                    break;
                case 3:
                    vistaProduccionOEE.mostrarMenu();
                    break;
                case 0:
                    System.out.println("\nCerrando GestionTextilOEE. ¡Hasta pronto!");
                    break;
                default:
                    break;
            }
        } while (opcion != 0);
    }

    public String leerTextoNoVacio(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            if (!linea.isEmpty()) {
                return linea;
            }
            System.out.println("  [ERROR] El campo no puede quedar vacío. Intente nuevamente.");
        }
    }

    public int leerEnteroEnRango(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.printf("  [ERROR] Ingrese un número entero entre %d y %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  [ERROR] Entrada inválida. Debe ingresar un número entero.");
            }
        }
    }

    public int leerEnteroMinimo(String mensaje, int min) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= min) {
                    return valor;
                }
                System.out.printf("  [ERROR] El valor debe ser mayor o igual a %d.%n", min);
            } catch (NumberFormatException e) {
                System.out.println("  [ERROR] Entrada inválida. Debe ingresar un número entero.");
            }
        }
    }

    public double leerDoubleMinimo(String mensaje, double min, boolean estrictoMayor) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if ((estrictoMayor && valor > min) || (!estrictoMayor && valor >= min)) {
                    return valor;
                }
                String op = estrictoMayor ? "mayor a" : "mayor o igual a";
                System.out.printf("  [ERROR] El valor debe ser %s %.2f.%n", op, min);
            } catch (NumberFormatException e) {
                System.out.println("  [ERROR] Entrada inválida. Ingrese un valor numérico válido.");
            }
        }
    }
}
