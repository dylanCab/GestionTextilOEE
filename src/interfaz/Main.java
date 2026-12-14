package interfaz;

import modelo.EspecialidadTecnico;
import modelo.MantenimientoCorrectivo;
import modelo.MantenimientoPreventivo;
import modelo.MaquinaBufandas;
import modelo.MaquinaGuantes;
import modelo.MaquinaMedias;
import modelo.MaquinaSacos;
import modelo.NivelSeveridad;
import modelo.RegistroTurnoOEE;
import modelo.Tecnico;
import modelo.TipoFalla;
import negocio.GestorMantenimiento;
import negocio.GestorMaquinaria;
import negocio.GestorProduccionOEE;

public class Main {
    public static void main(String[] args) {
        GestorMaquinaria gestorMaquinaria = new GestorMaquinaria();
        GestorMantenimiento gestorMantenimiento = new GestorMantenimiento();
        GestorProduccionOEE gestorProduccionOEE = new GestorProduccionOEE();

        cargarDatosSemilla(gestorMaquinaria, gestorMantenimiento, gestorProduccionOEE);

        MenuPrincipal menuPrincipal = new MenuPrincipal(
                gestorMaquinaria, gestorMantenimiento, gestorProduccionOEE);
        menuPrincipal.iniciar();
    }

    private static void cargarDatosSemilla(GestorMaquinaria gMaq,
                                           GestorMantenimiento gMant,
                                           GestorProduccionOEE gOee) {
        MaquinaGuantes mGuantes = new MaquinaGuantes(
                "GUA-01", "Shima Seiki SFG", 10, 140, 0.75,
                430.0, 550.0, 18.50, 12.0, 1, 210, 2.8);
        MaquinaSacos mSacos = new MaquinaSacos(
                "SAC-01", "Stoll CMS 530", 7, 720, 2.40,
                320.0, 600.0, 42.00, 50.0, 3, 1.30, 18.0);
        MaquinaMedias mMedias = new MaquinaMedias(
                "MED-01", "Lonati Goal 615", 14, 168, 1.50,
                190.0, 500.0, 22.00, 3.75, 320, 6, 1.8);
        MaquinaBufandas mBufandas = new MaquinaBufandas(
                "BUF-01", "Santoni Mec-Mor", 12, 240, 1.80,
                210.0, 500.0, 26.00, 11.0, 160, 175.0, 5.5);

        gMaq.registrarMaquina(mGuantes);
        gMaq.registrarMaquina(mSacos);
        gMaq.registrarMaquina(mMedias);
        gMaq.registrarMaquina(mBufandas);

        Tecnico t1 = new Tecnico("TEC-01", "Carlos Morales", EspecialidadTecnico.MECANICA_TEXTIL, 12.0);
        Tecnico t2 = new Tecnico("TEC-02", "Andrés Quilumba", EspecialidadTecnico.ELECTRONICA_CONTROL, 16.0);
        Tecnico t3 = new Tecnico("TEC-03", "Luis Farinango", EspecialidadTecnico.ELECTRICA_POTENCIA, 14.5);

        gMant.registrarTecnico(t1);
        gMant.registrarTecnico(t2);
        gMant.registrarTecnico(t3);

        MantenimientoCorrectivo ordCerrada = new MantenimientoCorrectivo(
                "ORD-001", mSacos, t2, "10/12/2026",
                "Bloqueo intermitente del sensor óptico del carro",
                TipoFalla.FALLA_TARJETA_CONTROL, NivelSeveridad.CRITICA, 2.5);
        gMant.registrarOrden(ordCerrada);
        gMant.iniciarOrden("ORD-001");
        gMant.cerrarOrden("ORD-001", 2.0, 45.0, "Capacitor quemado en módulo controlador de carro");

        MantenimientoPreventivo ordAbierta = new MantenimientoPreventivo(
                "ORD-002", mGuantes, t1, "13/12/2026",
                "Mantenimiento preventivo por superar 85% de desgaste",
                "Limpieza de fonturas, cambio de 15 agujas fatigadas y lubricación general");
        gMant.registrarOrden(ordAbierta);

        gOee.registrarTurno(new RegistroTurnoOEE(
                "TUR-001", mGuantes, "11/12/2026", 480, 30, 35, 132, 4));
        gOee.registrarTurno(new RegistroTurnoOEE(
                "TUR-002", mSacos, "11/12/2026", 480, 20, 90, 16, 2));
        gOee.registrarTurno(new RegistroTurnoOEE(
                "TUR-003", mMedias, "12/12/2026", 480, 25, 20, 222, 6));
    }
}
