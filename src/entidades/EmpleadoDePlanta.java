package entidades;

/**
 * Empleado de planta permanente que cobra por día y tiene categoría.
 */
public class EmpleadoDePlanta extends Empleado {
    
    private double valorDia;
    private String categoria;
    
    /**
     * Constructor de empleado de planta.
     * Complejidad: O(1)
     */
    public EmpleadoDePlanta(String nombre, int legajo, double valorDia, String categoria) {
        super(nombre, legajo);
        validarValorDia(valorDia);
        validarCategoria(categoria);
        this.valorDia = valorDia;
        this.categoria = categoria;
    }
    
    /**
     * Obtiene el valor por día.
     * Complejidad: O(1)
     */
    public double getValorDia() {
        return valorDia;
    }
    
    /**
     * Obtiene la categoría del empleado.
     * Complejidad: O(1)
     */
    public String getCategoria() {
        return categoria;
    }
    
    /**
     * Calcula el costo por días trabajados.
     * Para empleados de planta, siempre se cobran días completos (redondeo hacia arriba).
     * Fórmula: Math.ceil(dias) * valorDia
     * Complejidad: O(1)
     */
    @Override
    public double calcularCostoPorDias(double dias) {
        return Math.ceil(dias) * valorDia;
    }
    
    /**
     * Los empleados de planta reciben 2% de adicional si no tuvieron retrasos.
     * Complejidad: O(1)
     */
    @Override
    public double calcularAdicionalSinRetraso(double costoTareas) {
        return costoTareas * 0.02;
    }
    
    /**
     * Valida que el valor por día sea positivo.
     */
    private void validarValorDia(double valorDia) {
        if (valorDia <= 0) {
            throw new IllegalArgumentException("El valor por día debe ser positivo");
        }
    }
    
    /**
     * Valida que la categoría sea una de las permitidas.
     */
    private void validarCategoria(String categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula");
        }
        if (!categoria.equals("INICIAL") && !categoria.equals("TECNICO") && !categoria.equals("EXPERTO")) {
            throw new IllegalArgumentException("Categoría inválida. Debe ser: INICIAL, TECNICO o EXPERTO");
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString());
        sb.append(", Tipo: Planta");
        sb.append(", Valor/día: $").append(valorDia);
        sb.append(", Categoría: ").append(categoria);
        return sb.toString();
    }
}