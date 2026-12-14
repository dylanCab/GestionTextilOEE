package modelo;

public class Tecnico {
    private final String codigo;
    private String nombre;
    private EspecialidadTecnico especialidad;
    private double tarifaHoraUsd;

    public Tecnico(String codigo, String nombre, EspecialidadTecnico especialidad, double tarifaHoraUsd) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del técnico no puede estar vacío.");
        }
        this.codigo = codigo.trim().toUpperCase();
        setNombre(nombre);
        setEspecialidad(especialidad);
        setTarifaHoraUsd(tarifaHoraUsd);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del técnico no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public EspecialidadTecnico getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(EspecialidadTecnico especialidad) {
        if (especialidad == null) {
            throw new IllegalArgumentException("La especialidad del técnico es obligatoria.");
        }
        this.especialidad = especialidad;
    }

    public double getTarifaHoraUsd() {
        return tarifaHoraUsd;
    }

    public void setTarifaHoraUsd(double tarifaHoraUsd) {
        if (tarifaHoraUsd <= 0) {
            throw new IllegalArgumentException("La tarifa por hora (USD/h) debe ser mayor a 0.");
        }
        this.tarifaHoraUsd = tarifaHoraUsd;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | %-34s | Tarifa: $%.2f/h",
                codigo, nombre, especialidad.getDescripcion(), tarifaHoraUsd);
    }
}
