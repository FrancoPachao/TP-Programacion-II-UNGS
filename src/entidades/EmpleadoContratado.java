package entidades;

/**
 * Empleado contratado que cobra por hora de trabajo.
 */
public class EmpleadoContratado extends Empleado {
    
    private double valorHora;
    
    /**
     * Constructor de empleado contratado.
     * Complejidad: O(1)
     */
    public EmpleadoContratado(String nombre, int legajo, double valorHora) {
        super(nombre, legajo);
        validarValorHora(valorHora);
        this.valorHora = valorHora;
    }
    
    /**
     * Obtiene el valor por hora.
     * Complejidad: O(1)
     */
    public double getValorHora() {
        return valorHora;
    }
    
    /**
     * Calcula el costo por días trabajados.
     * Fórmula: dias * 8 horas * valorHora
     * Complejidad: O(1)
     */
    @Override
    public double calcularCostoPorDias(double dias) {
        return dias * 8 * valorHora;
    }
    
    /**
     * Los empleados contratados no reciben adicional.
     * Complejidad: O(1)
     */
    @Override
    public double calcularAdicionalSinRetraso(double costoTareas) {
        return 0;
    }
    
    /**
     * Valida que el valor por hora sea positivo.
     */
    private void validarValorHora(double valorHora) {
        if (valorHora <= 0) {
            throw new IllegalArgumentException("El valor por hora debe ser positivo");
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString());
        sb.append(", Tipo: Contratado");
        sb.append(", Valor/hora: $").append(valorHora);
        return sb.toString();
    }
}