package entidades;

/**
 * Representa un cliente del sistema HomeSolution.
 */
public class Cliente {
    
    private String nombre;
    private String telefono;
    private String email;
    
    /**
     * Constructor de Cliente.
     * Complejidad: O(1)
     */
    public Cliente(String nombre, String telefono, String email) {
        validarNombre(nombre);
        this.nombre = nombre;
        this.telefono = telefono != null ? telefono : "";
        this.email = email != null ? email : "";
    }
    
    /**
     * Obtiene el nombre del cliente.
     * Complejidad: O(1)
     */
    public String getNombre() {
        return nombre;
    }
    
    /**
     * Obtiene el teléfono del cliente.
     * Complejidad: O(1)
     */
    public String getTelefono() {
        return telefono;
    }
    
    /**
     * Obtiene el email del cliente.
     * Complejidad: O(1)
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Obtiene todos los datos de contacto del cliente en un string.
     * Complejidad: O(1)
     */
    public String obtenerDatosContacto() {
        StringBuilder sb = new StringBuilder();
        sb.append("Cliente: ").append(nombre);
        if (!telefono.isEmpty()) {
            sb.append(", Tel: ").append(telefono);
        }
        if (!email.isEmpty()) {
            sb.append(", Email: ").append(email);
        }
        return sb.toString();
    }
    
    /**
     * Valida que el nombre no sea nulo ni vacío.
     */
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede ser vacío");
        }
    }
    
    @Override
    public String toString() {
        return obtenerDatosContacto();
    }
}