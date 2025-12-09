package entidades;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Diccionario implementado con HashMap para lograr eficiencia O(1).
 */
public class Diccionario<C, V> implements Iterable<V> {

    // Usamos HashMap en lugar de LinkedList
    private Map<C, V> mapa;

    public Diccionario() {
        this.mapa = new HashMap<>();
    }

    /**
     * Agrega un par clave-valor.
     * Complejidad: O(1)
     */
    public boolean agregar(C c, V v) {
        if (mapa.containsKey(c)) {
            return false;
        }
        mapa.put(c, v);
        return true;
    }

    /**
     * Obtiene el valor asociado a una clave.
     * Complejidad: O(1)
     */
    public V obtener(C c) {
        return mapa.get(c);
    }

    /**
     * Verifica pertenencia.
     * Complejidad: O(1)
     */
    public boolean pertenece(C c) {
        return mapa.containsKey(c);
    }

    /**
     * Elimina una entrada.
     * Complejidad: O(1)
     */
    public boolean eliminar(C c) {
        if (mapa.containsKey(c)) {
            mapa.remove(c);
            return true;
        }
        return false;
    }

    public Integer tamanio() {
        return mapa.size();
    }

    public boolean estaVacio() {
        return mapa.isEmpty();
    }
    
    public List<V> valores() {
        return new ArrayList<>(mapa.values());
    }
    
    public List<C> obtenerClaves() {
        return new ArrayList<>(mapa.keySet());
    }
    
    public List<C> claves() {
        return obtenerClaves();
    }
    
    @Override
    public Iterator<V> iterator() {
        return mapa.values().iterator();
    }
    
    @Override
    public String toString() {
        return mapa.toString();
    }
}