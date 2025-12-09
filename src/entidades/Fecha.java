package entidades;

/**
 * Representa una fecha en formato YYYY-MM-DD.
 * Permite operaciones de comparación y manipulación de fechas.
 */
public class Fecha {
    
    private int dia;
    private int mes;
    private int anio;
    
    /**
     * Constructor que recibe una fecha en formato String "YYYY-MM-DD".
     * Complejidad: O(1)
     */
    public Fecha(String fecha) {
        validarFormatoString(fecha);
        parsearFecha(fecha);
        validarFechaValida();
    }
    
    /**
     * Constructor con día, mes y año.
     * Complejidad: O(1)
     */
    public Fecha(int dia, int mes, int anio) {
        this.dia = dia;
        this.mes = mes;
        this.anio = anio;
        validarFechaValida();
    }
    
    /**
     * Parsea una fecha en formato "YYYY-MM-DD".
     * Complejidad: O(1)
     */
    private void parsearFecha(String fecha) {
        String[] partes = fecha.split("-");
        this.anio = Integer.parseInt(partes[0]);
        this.mes = Integer.parseInt(partes[1]);
        this.dia = Integer.parseInt(partes[2]);
    }
    
    /**
     * Suma días a la fecha actual y retorna una nueva fecha.
     * Complejidad: O(d) donde d es la cantidad de días a sumar
     */
    public Fecha sumarDias(int dias) {
        if (dias < 0) {
            throw new IllegalArgumentException("No se pueden sumar días negativos");
        }
        
        int nuevoDia = this.dia;
        int nuevoMes = this.mes;
        int nuevoAnio = this.anio;
        
        for (int i = 0; i < dias; i++) {
            nuevoDia++;
            
            int diasEnMes = obtenerDiasDelMes(nuevoMes, nuevoAnio);
            
            if (nuevoDia > diasEnMes) {
                nuevoDia = 1;
                nuevoMes++;
                
                if (nuevoMes > 12) {
                    nuevoMes = 1;
                    nuevoAnio++;
                }
            }
        }
        
        return new Fecha(nuevoDia, nuevoMes, nuevoAnio);
    }
    
    /**
     * Compara si esta fecha es menor que otra.
     * Complejidad: O(1)
     */
    public boolean esMenorQue(Fecha otra) {
        if (this.anio < otra.anio) return true;
        if (this.anio > otra.anio) return false;
        
        if (this.mes < otra.mes) return true;
        if (this.mes > otra.mes) return false;
        
        return this.dia < otra.dia;
    }
    
    /**
     * Compara si esta fecha es mayor que otra.
     * Complejidad: O(1)
     */
    public boolean esMayorQue(Fecha otra) {
        return !this.esMenorQue(otra) && !this.esIgual(otra);
    }
    
    /**
     * Compara si dos fechas son iguales.
     * Complejidad: O(1)
     */
    public boolean esIgual(Fecha otra) {
        return this.dia == otra.dia && this.mes == otra.mes && this.anio == otra.anio;
    }
    
    /**
     * Calcula la diferencia en días entre dos fechas.
     * Complejidad: O(d) donde d es la diferencia en días
     */
    public int diferenciaEnDias(Fecha otra) {
        if (this.esMayorQue(otra)) {
            return otra.diferenciaEnDias(this);
        }
        
        int dias = 0;
        Fecha temp = new Fecha(this.dia, this.mes, this.anio);
        
        while (temp.esMenorQue(otra)) {
            temp = temp.sumarDias(1);
            dias++;
        }
        
        return dias;
    }
    
    /**
     * Obtiene los días del mes considerando años bisiestos.
     * Complejidad: O(1)
     */
    private int obtenerDiasDelMes(int mes, int anio) {
        switch (mes) {
            case 1: case 3: case 5: case 7: case 8: case 10: case 12:
                return 31;
            case 4: case 6: case 9: case 11:
                return 30;
            case 2:
                return esBisiesto(anio) ? 29 : 28;
            default:
                throw new IllegalArgumentException("Mes inválido: " + mes);
        }
    }
    
    /**
     * Verifica si un año es bisiesto.
     * Complejidad: O(1)
     */
    private boolean esBisiesto(int anio) {
        return (anio % 4 == 0 && anio % 100 != 0) || (anio % 400 == 0);
    }
    
    /**
     * Valida que la fecha sea válida en el calendario.
     * Complejidad: O(1)
     */
    private void validarFechaValida() {
        if (anio < 1900 || anio > 2100) {
            throw new IllegalArgumentException("Año fuera de rango válido (1900-2100)");
        }
        
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Mes inválido: " + mes + ". Debe estar entre 1 y 12");
        }
        
        int diasMaximos = obtenerDiasDelMes(mes, anio);
        if (dia < 1 || dia > diasMaximos) {
            throw new IllegalArgumentException("Día inválido: " + dia + 
                ". Para el mes " + mes + " debe estar entre 1 y " + diasMaximos);
        }
    }
    
    /**
     * Valida el formato del string de fecha.
     * Complejidad: O(1)
     */
    private void validarFormatoString(String fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        
        if (!fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException(
                "Formato de fecha inválido. Debe ser YYYY-MM-DD, recibido: " + fecha);
        }
    }
    
    // Getters
    
    public int getDia() {
        return dia;
    }
    
    public int getMes() {
        return mes;
    }
    
    public int getAnio() {
        return anio;
    }
    
    /**
     * Retorna la fecha en formato "YYYY-MM-DD".
     * Complejidad: O(1)
     */
    @Override
    public String toString() {
        return String.format("%04d-%02d-%02d", anio, mes, dia);
    }
    
    /**
     * Compara dos fechas para igualdad.
     * Complejidad: O(1)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Fecha otra = (Fecha) obj;
        return this.dia == otra.dia && this.mes == otra.mes && this.anio == otra.anio;
    }
    
    @Override
    public int hashCode() {
        return anio * 10000 + mes * 100 + dia;
    }

}