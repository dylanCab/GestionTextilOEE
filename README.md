# GestionTextilOEE

Sistema de Gestión de Mantenimiento Preventivo, Control de Desgaste y Eficiencia Operativa (OEE) para PYMES de Tejido de Punto de Prendas de Invierno (**Caso de Estudio:** AndesKnit Textil — Atuntaqui, Imbabura). Empresa ficticia.

## Estructura del proyecto
- `src/modelo`: Jerarquía multinivel de maquinaria textil (`MaquinaTextil` -> `MaquinaRectilinea`/`MaquinaCircular` -> `MaquinaGuantes`, `MaquinaSacos`, `MaquinaMedias`, `MaquinaBufandas`), jerarquía de órdenes (`OrdenMantenimiento` -> `MantenimientoPreventivo`, `MantenimientoCorrectivo`), `Tecnico`, `RegistroTurnoOEE` y enumeraciones.
- `src/negocio`: Lógica de negocio y CRUDs desacoplados (`GestorMaquinaria`, `GestorMantenimiento`, `GestorProduccionOEE`).
- `src/interfaz`: Aplicación interactiva en modo consola (`Main`, `MenuPrincipal`, `VistaMaquinaria`, `VistaMantenimiento`, `VistaProduccionOEE`).

## Integrantes (UDLA — Programación II)
- Dylan Mateo Cabascango Vásquez (Líder / Módulo 1)
- Leonardo David Abad Celi (Análisis y Diseño / Módulo 2)
- Samuel Alejandro Boada Jácome (Pruebas / Módulo 3)

## Ejecución en IntelliJ IDEA
1. Abrir la carpeta `GestionTextilOEE` en IntelliJ IDEA.
2. Configurar el SDK de Java (JDK 11 o superior) y verificar que `src` esté marcado como *Sources Root*.
3. Ejecutar `src/interfaz/Main.java`.
