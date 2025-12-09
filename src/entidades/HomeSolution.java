package entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del sistema HomeSolution para gestión de proyectos de mantenimiento.
 * Implementa la interfaz IHomeSolution.
 */

public class HomeSolution implements IHomeSolution {
    
    // Atributos
    private Diccionario<Integer, Proyecto> proyectos; // <id, Proyecto>
    private Diccionario<Integer, Empleado> empleados; // <legajo, Empleado>
    private int proximoIdProyecto;
    private int proximoLegajo;
    private Diccionario<Integer, Integer> empleadosConRetrasos; // <legajo, cantidadRetrasos>
    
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
    
    // ============================================================
    // REGISTRO DE EMPLEADOS (SOBRECARGADOS)
    // ============================================================
    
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
    
    // ============================================================
    // REGISTRO DE PROYECTOS
    // ============================================================
    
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
    
    // ============================================================
    // ASIGNACIÓN DE TAREAS
    // ============================================================
    
    @Override
    public void asignarResponsableEnTarea(Integer numero, String titulo) throws Exception {
        Proyecto proyecto = obtenerProyecto(numero);
        
        if (proyecto.estaFinalizado()) {
            throw new Exception("El proyecto ya está finalizado");
        }
        
        // Validar que la tarea exista
        if (!proyecto.existeTarea(titulo)) {
            throw new IllegalArgumentException("La tarea no existe en el proyecto");
        }
        
        // Validar que la tarea no esté ya asignada
        Tarea tarea = proyecto.obtenerTarea(titulo);
        if (tarea.tieneEmpleadoAsignado()) {
            throw new Exception("La tarea ya tiene un empleado asignado");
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
        
        // Validar que la tarea exista
        if (!proyecto.existeTarea(titulo)) {
            throw new IllegalArgumentException("La tarea no existe en el proyecto");
        }
        
        // Validar que la tarea no esté ya asignada
        Tarea tarea = proyecto.obtenerTarea(titulo);
        if (tarea.tieneEmpleadoAsignado()) {
            throw new Exception("La tarea ya tiene un empleado asignado");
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
    
    // ============================================================
    // GESTIÓN DE TAREAS
    // ============================================================
    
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
    
    // ============================================================
    // REASIGNACIÓN (SOBRECARGADOS)
    // ============================================================
    
    /**
     * Reasigna un empleado a una tarea.
     * Complejidad: O(1) - Acceso directo por legajo en diccionario de empleados
     * y acceso directo por título en diccionario de tareas del proyecto.
     */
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
    
    /**
     * Reasigna el empleado con menos retrasos a una tarea.
     * Complejidad: O(n) donde n es la cantidad de empleados (para buscar el de menos retrasos)
     */
    @Override
    public void reasignarEmpleadoConMenosRetraso(Integer numero, String titulo) throws Exception {
        Proyecto proyecto = obtenerProyecto(numero);
        
        Empleado empleadoMenosRetrasos = buscarEmpleadoConMenosRetrasos();
        
        if (empleadoMenosRetrasos == null) {
            throw new Exception("No hay empleados disponibles");
        }
        
        proyecto.reasignarEmpleado(titulo, empleadoMenosRetrasos);
    }
    
    // ============================================================
    // CONSULTAS
    // ============================================================
    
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
        
        for (Empleado emp : empleados) {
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
    
    // ============================================================
    // NUEVOS REQUERIMIENTOS (19-22)
    // ============================================================
    
    @Override
    public Object[] tareasProyectoNoAsignadas(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        if (proyecto.estaFinalizado()) {
            throw new IllegalArgumentException("No se pueden consultar tareas no asignadas de un proyecto finalizado");
        }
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
        
        for (Empleado emp : empleados) {
            lista.add(new Tupla<>(emp.getLegajo(), emp.getNombre()));
        }
        
        return lista;
    }
    
    @Override
    public String consultarProyecto(Integer numero) {
        Proyecto proyecto = obtenerProyecto(numero);
        return proyecto.toString();  // Usa el toString del proyecto
    }
    
    // ============================================================
    // MÉTODO toString
    // ============================================================
    
    /**
     * ToString del sistema completo.
     * Usamos StringBuilder como pide el TP.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SISTEMA HOMESOLUTION ===\n");
        sb.append("Total de proyectos: ").append(proyectos.tamanio()).append("\n");
        sb.append("Total de empleados: ").append(empleados.tamanio()).append("\n\n");
        
        // Iterar proyectos usando foreach
        for (Proyecto p : proyectos) {
            sb.append(p.toString()).append("\n");
            sb.append("----------------------------\n");
        }
        
        return sb.toString();
    }
    
    // ============================================================
    // MÉTODOS AUXILIARES PRIVADOS
    // ============================================================
    
    /**
     * Obtiene un proyecto del diccionario validando su existencia.
     * Complejidad: O(1) por acceso directo en diccionario.
     */
    private Proyecto obtenerProyecto(Integer numero) {
        if (numero == null) {
            throw new IllegalArgumentException("El número de proyecto no puede ser nulo");
        }
        Proyecto proyecto = proyectos.obtener(numero);
        if (proyecto == null) {
            throw new IllegalArgumentException("Proyecto no encontrado: " + numero);
        }
        return proyecto;
    }
    
    /**
     * Busca el primer empleado disponible en el sistema.
     * Complejidad: O(n) donde n es la cantidad de empleados.
     */
    private Empleado buscarPrimerEmpleadoDisponible() {
        // Usamos foreach con iterator implícito
        for (Empleado emp : empleados) {
            if (emp.estaDisponible()) {
                return emp;
            }
        }
        return null;
    }
    
    /**
     * Busca el empleado disponible con menos retrasos acumulados.
     * Prioriza empleados sin retrasos, luego agarra el de menor cantidad.
     * Complejidad: O(n) donde n es la cantidad de empleados.
     */
    private Empleado buscarEmpleadoConMenosRetrasos() {
        Empleado mejor = null;
        int menorRetrasos = Integer.MAX_VALUE;
        
        // Primero buscar empleados sin retrasos
        for (Empleado emp : empleados) {
            if (emp.estaDisponible() && consultarCantidadRetrasosEmpleado(emp.getLegajo()) == 0) {
                return emp;  // Retorna inmediatamente el primero sin retrasos
            }
        }
        
        // Si no hay sin retrasos, buscar el de menos retrasos
        for (Empleado emp : empleados) {
            if (emp.estaDisponible()) {
                int retrasos = consultarCantidadRetrasosEmpleado(emp.getLegajo());
                if (retrasos < menorRetrasos) {
                    menorRetrasos = retrasos;
                    mejor = emp;
                }
            }
        }
        
        return mejor;
    }
    
    /**
     * Incrementa el contador de retrasos de un empleado.
     * Complejidad: O(1) por acceso directo en diccionario.
     */
    private void incrementarRetrasosEmpleado(int legajo) {
        if (empleadosConRetrasos.pertenece(legajo)) {
            int actual = empleadosConRetrasos.obtener(legajo);
            empleadosConRetrasos.eliminar(legajo);
            empleadosConRetrasos.agregar(legajo, actual + 1);
        } else {
            empleadosConRetrasos.agregar(legajo, 1);
        }
    }
    
    /**
     * Filtra proyectos por estado específico.
     * Complejidad: O(p) donde p es la cantidad de proyectos.
     */
    private List<Tupla<Integer, String>> filtrarProyectosPorEstado(String estado) {
        List<Tupla<Integer, String>> lista = new ArrayList<>();
        
        // Usar foreach para recorrer (usa iterator)
        for (Proyecto p : proyectos) {
            if (p.getEstado().equals(estado)) {
                lista.add(new Tupla<>(p.getId(), p.getDomicilio()));
            }
        }
        
        return lista;
    }
    
    // ============================================================
    // MÉTODOS DE VALIDACIÓN PRIVADOS
    // ============================================================
    
    /**
     * Valida que el nombre no sea nulo ni vacío.
     */
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser vacío");
        }
    }
    
    /**
     * Valida que el valor sea positivo.
     */
    private void validarValor(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El valor debe ser positivo");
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
    
    /**
     * Valida que los arreglos tengan el mismo tamaño y no sean nulos.
     */
    private void validarArreglos(String[] titulos, String[] desc, double[] dias) {
        if (titulos == null || desc == null || dias == null) {
            throw new IllegalArgumentException("Los arreglos no pueden ser nulos");
        }
        if (titulos.length == 0) {
            throw new IllegalArgumentException("Debe haber al menos una tarea");
        }
        if (titulos.length != desc.length || titulos.length != dias.length) {
            throw new IllegalArgumentException("Los arreglos deben tener el mismo tamaño");
        }
        // Validar que los días sean positivos
        for (int i = 0; i < dias.length; i++) {
            if (dias[i] <= 0) {
                throw new IllegalArgumentException("Los días de la tarea deben ser positivos");
            }
        }
    }
    
    /**
     * Valida que el domicilio no sea nulo ni vacío.
     */
    private void validarDomicilio(String domicilio) {
        if (domicilio == null || domicilio.trim().isEmpty()) {
            throw new IllegalArgumentException("El domicilio no puede ser vacío");
        }
    }
    
    /**
     * Valida que los datos del cliente sean correctos.
     */
    private void validarCliente(String[] cliente) {
        if (cliente == null || cliente.length < 3) {
            throw new IllegalArgumentException("Datos de cliente inválidos");
        }
        if (cliente[0] == null || cliente[0].trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede ser vacío");
        }
        // email y teléfono pueden estar vacíos
    }
    
    /**
     * Valida que las fechas sean válidas y coherentes.
     */
    private void validarFechas(String inicio, String fin) {
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("Las fechas no pueden ser nulas");
        }
        
        Fecha fechaInicio = new Fecha(inicio);
        Fecha fechaFin = new Fecha(fin);
        
        if (fechaFin.esMenorQue(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior o igual a la de inicio");
        }
    }
}