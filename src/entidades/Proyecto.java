package entidades;

import java.util.ArrayList;
import java.util.List;

public class Proyecto {
    
    private int id;
    private Cliente cliente;
    private String domicilio;
    private Fecha fechaInicio;
    private Fecha fechaEstimadaFinalizacion;
    private Fecha fechaRealFinalizacion;
    private String estado;
    private double costoFinal; // Ahora mantiene el valor actualizado siempre
    private Diccionario<String, Tarea> tareas; // <titulo, Tarea>
    private Diccionario<Integer, String> historialEmpleados; // <legajo, nombre>
    private double sumaCostosBase; // La suma de los costos de las tareas (sin recargo del proyecto)
    private boolean tieneRetrasoConfirmado; // Bandera para saber si aplicamos 25% o 35% sin iterar
    
    public Proyecto(int id, Cliente cliente, String domicilio, Fecha fechaInicio, Fecha fechaEstimada) {
        validarId(id);
        validarCliente(cliente);
        validarDomicilio(domicilio);
        validarFecha(fechaInicio);
        validarFecha(fechaEstimada);
        
        this.id = id;
        this.cliente = cliente;
        this.domicilio = domicilio;
        this.fechaInicio = fechaInicio;
        this.fechaEstimadaFinalizacion = fechaEstimada;
        this.fechaRealFinalizacion = new Fecha(fechaEstimada.toString());
        this.estado = Estado.pendiente;
        this.costoFinal = 0.0;
        this.tareas = new Diccionario<>();
        this.historialEmpleados = new Diccionario<>();
    }
    
    public void agregarTarea(String titulo, String descripcion, double diasNecesarios) {
        if (tareas.pertenece(titulo)) {
            throw new IllegalArgumentException("Ya existe una tarea con ese título");
        }
        
        Tarea tarea = new Tarea(titulo, descripcion, diasNecesarios);
        tareas.agregar(titulo, tarea);
        
        // Actualizamos el costo (aunque sea 0 al inicio, asi mantiene consistencia)
        actualizarCosto();
    }
    
    public void asignarEmpleadoATarea(String tituloTarea, Empleado empleado) {
        Tarea tarea = obtenerTarea(tituloTarea);
        
        if (tarea.tieneEmpleadoAsignado()) {
            throw new RuntimeException("La tarea ya tiene un empleado asignado");
        }
        
        tarea.asignarEmpleado(empleado);
        
        if (estado.equals(Estado.pendiente)) {
            estado = Estado.activo;
        }
        
        // Al asignar empleado, el costo sube.
        actualizarCosto();
    }
    
    public void reasignarEmpleado(String tituloTarea, Empleado nuevoEmpleado) {
        Tarea tarea = obtenerTarea(tituloTarea);
        
        // Calculamos cuánto costaba esta tarea con el empleado VIEJO. Antes de liberar al empleado
        double costoViejo = 0;
        if (tarea.tieneEmpleadoAsignado()) {
            costoViejo = tarea.calcularCostoConAdicional(); // O(1)
            tarea.liberarEmpleado(); // O(1)
        }
        
        // Asignamos al NUEVO
        tarea.asignarEmpleado(nuevoEmpleado); // O(1)
        
        // Calculamos cuánto cuesta ahora con el empleado NUEVO
        double costoNuevo = tarea.calcularCostoConAdicional(); // O(1)
        
        // Restamos lo viejo y sumamos lo nuevo a nuestra base cacheada
        this.sumaCostosBase = this.sumaCostosBase + costoNuevo - costoViejo ;
        
        // Actualizamos el final usando la caché O(1)
        recalcularCostoFinalDesdeCache();
    }
    
    public void registrarRetraso(String tituloTarea, double dias) {
        Tarea tarea = obtenerTarea(tituloTarea);
        tarea.actualizarRetraso(dias);
        
        int diasRetraso = (int) Math.ceil(dias);
        fechaRealFinalizacion = fechaRealFinalizacion.sumarDias(diasRetraso);
        
        // El retraso afecta el porcentaje de recargo.
        actualizarCosto();
    }
    
    public void establecerTareaComoFinalizada(String tituloTarea) {
        Tarea tarea = obtenerTarea(tituloTarea);
        tarea.marcarComoTerminada();
    }

    private void actualizarCosto() {
        this.sumaCostosBase = 0;
        this.tieneRetrasoConfirmado = false;
        
        // Verificación rápida de fechas (O(1))
        if (this.fechaRealFinalizacion.esMayorQue(this.fechaEstimadaFinalizacion)) {
            this.tieneRetrasoConfirmado = true;
        }
        
        // Iteración O(n)
        for (Tarea tarea : tareas.valores()) {
            if (tarea.tieneEmpleadoAsignado()) {
                this.sumaCostosBase += tarea.calcularCostoConAdicional();
                
                if (tarea.tieneRetraso()) {
                    this.tieneRetrasoConfirmado = true;
                }
            }
        }
        
        // Calculamos el final usando los valores cacheados
        recalcularCostoFinalDesdeCache();
    }

    /**
     * Método auxiliar O(1) que usa los valores guardados
     */
    private void recalcularCostoFinalDesdeCache() {
        double porcentajeRecargo = this.tieneRetrasoConfirmado ? 0.25 : 0.35;
        this.costoFinal = this.sumaCostosBase * (1 + porcentajeRecargo);
    }
    
    /**
     * Devuelve el valor del costo final almacenado.
     * Complejidad: O(1)
     */
    public double calcularCostoTotal() {
        return this.costoFinal;
    }

    // ============================================================
    
    public void finalizarProyecto(Fecha fechaFinalizacion) {
    	if (fechaFinalizacion.esMenorQue(this.fechaInicio)) {
            throw new IllegalArgumentException("La fecha de finalización no puede ser anterior a la fecha de inicio");
        }
        
        if (!verificarAsignacionCompleta()) {
            throw new IllegalArgumentException("No se puede finalizar el proyecto: hay tareas sin asignar.");
        }

        this.fechaRealFinalizacion = fechaFinalizacion;
        
        // Actualizamos el costo una última vez antes de cerrar
        actualizarCosto();
        
        for (Tarea tarea : tareas.valores()) {
            if (tarea.tieneEmpleadoAsignado()) {
                Empleado emp = tarea.getEmpleadoAsignado();
                if (!historialEmpleados.pertenece(emp.getLegajo())) {
                    historialEmpleados.agregar(emp.getLegajo(), emp.getNombre());
                }
                tarea.liberarEmpleado();
            }
        }
        
        this.estado = Estado.finalizado;
    }
    
    public boolean verificarAsignacionCompleta() {
        for (Tarea tarea : tareas.valores()) {
            if (!tarea.tieneEmpleadoAsignado()) {
                return false;
            }
        }
        return true;
    }
    
    public boolean tieneRetrasos() {
        if (this.fechaRealFinalizacion.esMayorQue(this.fechaEstimadaFinalizacion)) {
            return true;
        }
        for (Tarea tarea : tareas.valores()) {
            if (tarea.tieneRetraso()) {
                return true;
            }
        }
        return false;
    }
    
    public List<Tupla<Integer, String>> obtenerEmpleadosAsignados() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        if (estado.equals(Estado.finalizado)) {
            for (Integer legajo : historialEmpleados.claves()) {
                lista.add(new Tupla<>(legajo, historialEmpleados.obtener(legajo)));
            }
        } else {
            for (Tarea tarea : tareas.valores()) {
                if (tarea.tieneEmpleadoAsignado()) {
                    Empleado emp = tarea.getEmpleadoAsignado();
                    lista.add(new Tupla<>(emp.getLegajo(), emp.getNombre()));
                }
            }
        }
        return lista;
    }
    
    public Object[] obtenerTareasNoAsignadas() {
        List<String> tareasNoAsignadas = new ArrayList<>();
        for (Tarea tarea : tareas.valores()) {
            if (!tarea.tieneEmpleadoAsignado()) {
                tareasNoAsignadas.add(tarea.getTitulo());
            }
        }
        return tareasNoAsignadas.toArray();
    }
    
    public Object[] obtenerTodasLasTareas() {
        List<String> listaTareas = new ArrayList<>();
        for (Tarea tarea : tareas.valores()) {
            listaTareas.add(tarea.getTitulo());
        }
        return listaTareas.toArray();
    }
    
    public boolean existeTarea(String titulo) {
        return tareas.pertenece(titulo);
    }
    
    public Tarea obtenerTarea(String titulo) {
        Tarea tarea = tareas.obtener(titulo);
        if (tarea == null) {
            throw new IllegalArgumentException("Tarea no encontrada: " + titulo);
        }
        return tarea;
    }
    
    public int getId() { return id; }
    public String getDomicilio() { return domicilio; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean estaFinalizado() { return estado.equals(Estado.finalizado); }
    public Fecha getFechaInicio() { return fechaInicio; }
    public Fecha getFechaEstimada() { return fechaEstimadaFinalizacion; }
    public Diccionario<String, Tarea> getTareas() { return tareas; }
    
    private void validarId(int id) {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser positivo");
    }
    private void validarCliente(Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("El cliente no puede ser nulo");
    }
    private void validarDomicilio(String domicilio) {
        if (domicilio == null || domicilio.trim().isEmpty()) throw new IllegalArgumentException("El domicilio no puede ser vacío");
    }
    private void validarFecha(Fecha fecha) {
        if (fecha == null) throw new IllegalArgumentException("La fecha no puede ser nula");
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Proyecto N° ").append(id).append("\n");
        sb.append("Domicilio: ").append(domicilio).append("\n");
        sb.append(cliente.toString()).append("\n");
        sb.append("Estado: ").append(estado).append("\n");
        sb.append("Fecha Inicio: ").append(fechaInicio).append("\n");
        sb.append("Fecha Fin Real: ").append(fechaRealFinalizacion).append("\n");
        sb.append("Tareas realizadas: ").append(tareas.tamanio()).append("\n");
        
        if (estado.equals(Estado.finalizado)) {
            sb.append("Costo Final: $").append(costoFinal).append("\n");
            sb.append("Tuvo retrasos: ").append(tieneRetrasos() ? "Sí" : "No").append("\n");
        } else {
            sb.append("Costo Actual: $").append(calcularCostoTotal()).append("\n");
        }
        
        return sb.toString();
    }
}