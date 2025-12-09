package entidades;

/**
 * Representa una tarea dentro de un proyecto.
 */
public class Tarea {
    
    private String titulo;
    private String descripcion;
    private double diasNecesarios;
    private double diasRetraso;  // Agregué de vuelta
    private Empleado empleadoAsignado;
    private String estado;  // "En progreso" o "Terminada"
    
    /**
     * Constructor de Tarea.
     * Complejidad: O(1)
     */
    public Tarea(String titulo, String descripcion, double diasNecesarios) {
        validarTitulo(titulo);
        validarDescripcion(descripcion);
        validarDiasNecesarios(diasNecesarios);
        
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.diasNecesarios = diasNecesarios;
        this.diasRetraso = 0;
        this.empleadoAsignado = null;
        this.estado = "En progreso";
    }
    
    /**
     * Asigna un empleado a la tarea.
     * Complejidad: O(1)
     */
    public void asignarEmpleado(Empleado empleado) {
        if (empleado == null) {
            throw new IllegalArgumentException("El empleado no puede ser nulo");
        }
        if (this.empleadoAsignado != null) {
            throw new RuntimeException("La tarea ya tiene un empleado asignado");
        }
        this.empleadoAsignado = empleado;
        empleado.marcarComoOcupado();
    }
    
    /**
     * Libera al empleado asignado.
     * Complejidad: O(1)
     * @return legajo del empleado liberado
     */
    public int liberarEmpleado() {
        if (empleadoAsignado == null) {
            throw new RuntimeException("No hay empleado asignado para liberar");
        }
        int legajo = empleadoAsignado.getLegajo();
        empleadoAsignado.marcarComoDisponible();
        empleadoAsignado = null;
        return legajo;
    }
    
    /**
     * Registra días de retraso en la tarea.
     * Complejidad: O(1)
     */
    public void actualizarRetraso(double dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("Los días de retraso deben ser positivos");
        }
        this.diasRetraso += dias;
    }
    
    /**
     * Marca la tarea como terminada y libera al empleado.
     * Complejidad: O(1)
     */
    public void marcarComoTerminada() {
        if (estado.equals("Terminada")) {
            throw new RuntimeException("La tarea ya está terminada");
        }
        if (empleadoAsignado != null) {
            empleadoAsignado.marcarComoDisponible();
            empleadoAsignado = null;
        }
        this.estado = "Terminada";
    }
    
    /**
     * Calcula las horas de trabajo considerando el tipo de empleado.
     * Para empleados de planta, medio día = día completo.
     * Complejidad: O(1)
     */
    public double calcularHorasTrabajo(boolean esEmpleadoPlanta) {
        double diasParaCalculo = diasNecesarios;
        
        if (esEmpleadoPlanta) {
            // Para empleados de planta, siempre días completos
            diasParaCalculo = Math.ceil(diasNecesarios);
        } else {
            // Para empleados contratados, considerar al menos 1 día para estimación
            diasParaCalculo = Math.max(1.0, diasNecesarios);
        }
        
        return diasParaCalculo * 8;  // 8 horas por día
    }
    
    /**
     * Calcula el costo de la tarea usando polimorfismo del empleado.
     * Complejidad: O(1)
     */
    public double calcularCostoTarea() {
        if (empleadoAsignado == null) {
            return 0;
        }
        // Usa el método polimórfico del empleado
        return empleadoAsignado.calcularCostoPorDias(diasNecesarios);
    }
    
    /**
     * Calcula el costo total de la tarea incluyendo adicionales si corresponde.
     * Delega al empleado el cálculo del costo base y del adicional.
     * Complejidad: O(1)
     */
    public double calcularCostoConAdicional() {
        if (empleadoAsignado == null) {
            return 0;
        }
        
        // 1. Calculamos costo base (Delegado en el empleado)
        double costoBase = empleadoAsignado.calcularCostoPorDias(diasNecesarios);
        
        // 2. Calculamos adicional solo si la tarea NO tiene retraso
        double adicional = 0;
        if (!tieneRetraso()) {
            adicional = empleadoAsignado.calcularAdicionalSinRetraso(costoBase);
        }
        
        return costoBase + adicional;
    }
    
    /**
     * Verifica si la tarea tiene empleado asignado.
     * Complejidad: O(1)
     */
    public boolean tieneEmpleadoAsignado() {
        return empleadoAsignado != null;
    }
    
    /**
     * Verifica si la tarea está terminada.
     * Complejidad: O(1)
     */
    public boolean estaTerminada() {
        return estado.equals("Terminada");
    }
    
    /**
     * Verifica si la tarea tiene retrasos.
     * Complejidad: O(1)
     */
    public boolean tieneRetraso() {
        return diasRetraso > 0;
    }
    
    // Getters
    
    public String getTitulo() {
        return titulo;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public double getDiasNecesarios() {
        return diasNecesarios;
    }
    
    public double getDiasRetraso() {
        return diasRetraso;
    }
    
    public Empleado getEmpleadoAsignado() {
        return empleadoAsignado;
    }
    
    public String getEstado() {
        return estado;
    }
    
    // Validaciones
    
    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título de la tarea no puede ser vacío");
        }
    }
    
    private void validarDescripcion(String descripcion) {
        if (descripcion == null) {
            throw new IllegalArgumentException("La descripción no puede ser nula");
        }
    }
    
    private void validarDiasNecesarios(double dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("Los días necesarios deben ser positivos");
        }
        if (dias != 0.5 && dias < 1.0) {
            throw new IllegalArgumentException("Los días deben ser 0.5 o >= 1.0");
        }
    }
    
    /**
     * toString solo devuelve el título.
     */
    @Override
    public String toString() {
        return titulo;
    }
}