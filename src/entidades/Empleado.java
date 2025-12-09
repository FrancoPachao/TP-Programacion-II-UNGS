package entidades;

/**
 * Clase abstracta que representa un empleado del sistema HomeSolution.
 * Define el comportamiento común a todos los tipos de empleados.
 */
public abstract class Empleado {
    
    // Atributos protegidos para acceso de subclases
    protected String nombre;
    protected int legajo;
    protected boolean ocupado;
    protected int cantidadRetrasos;
    
    /**
     * Constructor protegido para uso de subclases.
     * Complejidad: O(1)
     */
    protected Empleado(String nombre, int legajo) {
        validarNombre(nombre);
        validarLegajo(legajo);
        
        this.nombre = nombre;
        this.legajo = legajo;
        this.ocupado = false;
        this.cantidadRetrasos = 0;
    }
    
    // ============================================================
    // MÉTODOS CONCRETOS
    // ============================================================
    
    /**
     * Marca al empleado como ocupado.
     * Complejidad: O(1)
     */
    public void marcarComoOcupado() {
        this.ocupado = true;
    }
    
    /**
     * Marca al empleado como disponible.
     * Complejidad: O(1)
     */
    public void marcarComoDisponible() {
        this.ocupado = false;
    }
    
    /**
     * Incrementa el contador de retrasos.
     * Complejidad: O(1)
     */
    public void incrementarRetrasos() {
        this.cantidadRetrasos++;
    }
    
    /**
     * Verifica si el empleado está disponible.
     * Complejidad: O(1)
     */
    public boolean estaDisponible() {
        return !ocupado;
    }
    
    /**
     * Obtiene el legajo del empleado.
     * Complejidad: O(1)
     */
    public int getLegajo() {
        return legajo;
    }
    
    /**
     * Obtiene el nombre del empleado.
     * Complejidad: O(1)
     */
    public String getNombre() {
        return nombre;
    }
    
    /**
     * Obtiene la cantidad de retrasos acumulados.
     * Complejidad: O(1)
     */
    public int getCantidadRetrasos() {
        return cantidadRetrasos;
    }
    
    // ============================================================
    // MÉTODOS ABSTRACTOS
    // ============================================================
    
    /**
     * Calcula el costo por días trabajados.
     * Cada subclase implementa según su forma de pago.
     * @param dias Cantidad de días trabajados
     * @return Costo calculado
     */
    public abstract double calcularCostoPorDias(double dias);
    
    /**
     * Calcula el adicional por no tener retrasos.
     * Cada subclase implementa según su política.
     * @param costoTareas Costo total de las tareas realizadas
     * @return Adicional calculado
     */
    public abstract double calcularAdicionalSinRetraso(double costoTareas);
    
    // ============================================================
    // MÉTODOS DE VALIDACIÓN PRIVADOS
    // ============================================================
    
    /**
     * Valida que el nombre no sea nulo ni vacío.
     */
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del empleado no puede ser vacío");
        }
    }
    
    /**
     * Valida que el legajo sea positivo.
     */
    private void validarLegajo(int legajo) {
        if (legajo <= 0) {
            throw new IllegalArgumentException("El legajo debe ser positivo");
        }
    }
    
    // ============================================================
    // toString
    // ============================================================
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Legajo: ").append(legajo);
        sb.append(", Nombre: ").append(nombre);
        sb.append(", Estado: ").append(ocupado ? "Ocupado" : "Disponible");
        return sb.toString();
    }
}