package entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del sistema HomeSolution para gestión de proyectos de mantenimiento.
 * Implementa la interfaz IHomeSolution con todos los requerimientos especificados.
 */
public class HomeSolution implements IHomeSolution {
    
    // Atributos
    private Diccionario<Integer, Proyecto> proyectos;
    private Diccionario<Integer, Empleado> empleados;
    private int proximoIdProyecto;
    private int proximoLegajo;
    private Diccionario<Integer, Integer> empleadosConRetrasos;  // <legajo, cantidadRetrasos>
    
    /**
     * Constructor que inicializa el sistema.
     */
    public HomeSolution() {
        this.proyectos = new Diccionario<>();
        this.empleados = new Diccionario<>();
        this.empleadosConRetrasos = new Diccionario<>();
        this.proximoIdProyecto = 1;
        this.proximoLegajo = 1;
    }
    
    // REGISTRO DE EMPLEADOS (SOBRECARGADOS) 
    @Override
    public void registrarEmpleado(String nombre, double valor) throws IllegalArgumentException {
        validarNombre(nombre);
        validarValor(valor);
        
        EmpleadoContratado empleado = new EmpleadoContratado(nombre, proximoLegajo, valor);
        empleados.agregar(proximoLegajo, empleado);
        proximoLegajo++;
    }
    
    @Override
    public void registrarEmpleado(String nombre, double valor, String categoria) 
            throws IllegalArgumentException {
        validarNombre(nombre);
        validarValor(valor);
        validarCategoria(categoria);
        
        EmpleadoDePlanta empleado = new EmpleadoDePlanta(nombre, proximoLegajo, valor, categoria);
        empleados.agregar(proximoLegajo, empleado);
        proximoLegajo++;
    }
    
    // REGISTRO DE PROYECTOS
    @Override
    public void registrarProyecto(String[] titulos, String[] descripcion, double[] dias,
                                  String domicilio, String[] cliente, String inicio, String fin)
            throws IllegalArgumentException {
        
        // Validaciones
        validarArreglos(titulos, descripcion, dias);
        validarDomicilio(domicilio);
        validarCliente(cliente);
        validarFechas(inicio, fin);
        
        // Crear cliente
        Cliente clienteObj = new Cliente(cliente[0], cliente[1], cliente[2]);
        
        // Crear fechas
        Fecha fechaInicio = new Fecha(inicio);
        Fecha fechaEstimada = new Fecha(fin);
        
        // Crear proyecto
        Proyecto proyecto = new Proyecto(proximoIdProyecto, clienteObj, domicilio, 
                                         fechaInicio, fechaEstimada);
        
        // Agregar tareas al proyecto
        for (int i = 0; i < titulos.length; i++) {
            proyecto.agregarTarea(titulos[i], descripcion[i], dias[i]);
        }
        
        // Registrar proyecto
        proyectos.agregar(proximoIdProyecto, proyecto);
        proximoIdProyecto++;
    }
    
    // ASIGNACIÓN DE TAREAS
    @Override
    public void asignarResponsableEnTarea(Integer numero, String titulo) throws Exception {
        Proyecto proyecto = obtenerProyecto(numero);
        
        if (proyecto.estaFinalizado()) {
            throw new Exception("El proyecto ya está finalizado");
        }
        
        // Buscar primer empleado disponible
        Empleado empleadoDisponible = buscarPrimerEmpleadoDisponible();
        
        if (empleadoDisponible == null) {
            proyecto.setEstado(Estado.pendiente);
            throw new Exception("No hay empleados disponibles");
        }
        
        // Asignar empleado a la tarea
        proyecto.asignarEmpleadoATarea(titulo, empleadoDisponible);
    }
    
    @Override
    public void asignarResponsableMenosRetraso(Integer numero, String titulo) throws Exception {
        Proyecto proyecto = obtenerProyecto(numero);
        
        if (proyecto.estaFinalizado()) {
            throw new Exception("El proyecto ya está finalizado");
        }
        
        // Buscar empleado con menos retrasos
        Empleado empleadoMenosRetrasos = buscarEmpleadoConMenosRetrasos();
        
        if (empleadoMenosRetrasos == null) {
            proyecto.setEstado(Estado.pendiente);
            throw new Exception("No hay empleados disponibles");
        }
        
        // Asignar empleado a la tarea
        proyecto.asignarEmpleadoATarea(titulo, empleadoMenosRetrasos);
    }
    
    // GESTIÓN DE TAREAS
    @Override
    public void registrarRetrasoEnTarea(Integer numero, String titulo, double cantidadDias) 
            throws IllegalArgumentException {
        
        if (cantidadDias <= 0) {
            throw new IllegalArgumentException("Los días de retraso deben ser positivos");
        }
        
        Proyecto proyecto = obtenerProyecto(numero);
        proyecto.registrarRetraso(titulo, cantidadDias);
        
        // Actualizar contador de retrasos del empleado
        Tarea tarea = proyecto.obtenerTarea(titulo);
        if (tarea.tieneEmpleadoAsignado()) {
            int legajo = tarea.getEmpleadoAsignado().getLegajo();
            incrementarRetrasosEmpleado(legajo);
        }
    }
    
    @Override
    public void agregarTareaEnProyecto(Integer numero, String titulo, String descripcion, double dias)
            throws IllegalArgumentException {
        
        Proyecto proyecto = obtenerProyecto(numero);
        
        if (proyecto.estaFinalizado()) {
            throw new IllegalArgumentException("No se pueden agregar tareas a un proyecto finalizado");
        }
        
        proyecto.agregarTarea(titulo, descripcion, dias);
    }
    
    @Override
    public void finalizarTarea(Integer numero, String titulo) throws Exception {
        Proyecto proyecto = obtenerProyecto(numero);
        proyecto.establecerTareaComoFinalizada(titulo);
    }
    
    @Override
    public void finalizarProyecto(Integer numero, String fin) throws IllegalArgumentException {
        Proyecto proyecto = obtenerProyecto(numero);
        
        Fecha fechaFin = new Fecha(fin);
        
        if (fechaFin.esMenorQue(proyecto.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de finalización no puede ser anterior a la fecha de inicio");
        }
        
        proyecto.finalizarProyecto(fechaFin);
    }
    
    // REASIGNACIÓN (SOBRECARGADOS)
    @Override
    public void reasignarEmpleadoEnProyecto(Integer numero, Integer legajo, String titulo) 
            throws Exception {
        
        Proyecto proyecto = obtenerProyecto(numero);
        Empleado nuevoEmpleado = empleados.obtener(legajo);
        
        if (nuevoEmpleado == null) {
            throw new Exception("Empleado no encontrado");
        }
        
        if (!nuevoEmpleado.estaDisponible()) {
            throw new Exception("El empleado no está disponible");
        }
        
        // Reasignar en O(1) usando acceso directo por legajo
        proyecto.reasignarEmpleado(titulo, nuevoEmpleado);
    }
    
    @Override
    public void reasignarEmpleadoConMenosRetraso(Integer numero, String titulo) throws Exception {
        Proyecto proyecto = obtenerProyecto(numero);
        
        Empleado empleadoMenosRetrasos = buscarEmpleadoConMenosRetrasos();
        
        if (empleadoMenosRetrasos == null) {
            throw new Exception("No hay empleados disponibles");
        }
        
        proyecto.reasignarEmpleado(titulo, empleadoMenosRetrasos);
    }
    
    // CONSULTAS    
    @Override
    public double costoProyecto(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.calcularCostoTotal();
    }
    
    @Override
    public List<Tupla<Integer, String>> proyectosFinalizados() {
        return filtrarProyectosPorEstado(Estado.finalizado);
    }
    
    @Override
    public List<Tupla<Integer, String>> proyectosPendientes() {
        return filtrarProyectosPorEstado(Estado.pendiente);
    }
    
    @Override
    public List<Tupla<Integer, String>> proyectosActivos() {
        return filtrarProyectosPorEstado(Estado.activo);
    }
    
    @Override
    public Object[] empleadosNoAsignados() {
        List<Integer> legajos = new ArrayList<>();
        
        // Usar foreach para recorrer empleados
        for (Empleado emp : empleados.valores()) {
            if (emp.estaDisponible()) {
                legajos.add(emp.getLegajo());
            }
        }
        
        return legajos.toArray();
    }
    
    @Override
    public boolean estaFinalizado(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.estaFinalizado();
    }
    
    @Override
    public int consultarCantidadRetrasosEmpleado(Integer legajo) {
        if (empleadosConRetrasos.pertenece(legajo)) {
            return empleadosConRetrasos.obtener(legajo);
        }
        return 0;
    }
    
    @Override
    public List<Tupla<Integer, String>> empleadosAsignadosAProyecto(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.obtenerEmpleadosAsignados();
    }
    
    // NUEVOS REQUERIMIENTOS (19-22)    
    @Override
    public Object[] tareasProyectoNoAsignadas(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.obtenerTareasNoAsignadas();
    }
    
    @Override
    public Object[] tareasDeUnProyecto(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.obtenerTodasLasTareas();
    }
    
    @Override
    public String consultarDomicilioProyecto(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.getDomicilio();
    }
    
    @Override
    public boolean tieneRetrasos(Integer legajo) {  
        return consultarCantidadRetrasosEmpleado(legajo) > 0;
    }
    
    @Override
    public List<Tupla<Integer, String>> empleados() {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        
        // Usar iterator para recorrer
        for (Empleado emp : empleados.valores()) {
            lista.add(new Tupla<>(emp.getLegajo(), emp.getNombre()));
        }
        
        return lista;
    }
    
    @Override
    public String consultarProyecto(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.toString();  // Usa el toString del proyecto
    }
    
    // MÉTODOS toString  
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SISTEMA HOMESOLUTION ===\n");
        sb.append("Total de proyectos: ").append(proyectos.tamanio()).append("\n");
        sb.append("Total de empleados: ").append(empleados.tamanio()).append("\n\n");
        
        // Iterar proyectos
        for (Proyecto p : proyectos.valores()) {
            sb.append(p.toString()).append("\n");
            sb.append("----------------------------\n");
        }
        
        return sb.toString();
    }
}