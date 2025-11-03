package entidades;

import java.util.LinkedList;

public class Diccionario<C, V> {

	private LinkedList<Tupla<C, V>> entradas;
	private Conjunto<C> claves; // para que no se repitan claves
	
	Diccionario() {
		entradas = new LinkedList<>();
		claves = new Conjunto<>();
	}
	
	boolean agregar (C c, V v) {
		if (!claves.pertenece(c)) {
			entradas.add(new Tupla<>(c, v)); //creamos tupla
			claves.agregar(c); //agregamos clave para que no se repitan
			return true;
		}
		return false;
	}
	
	V obtener(C c) {
		for (Tupla<C, V> t : entradas) {
			if(t.getValor1().equals(c)) {
				return t.getValor2(); //obtenemos el valor
			}
		}
		return null;
	}
	
	boolean pertenece(C n) {
		return claves.pertenece(n);
	}
	
	boolean eliminar(C c) {
		for (Tupla<C, V> t : entradas) {
			if(t.getValor1().equals(c)) {
				entradas.remove(t);
				claves.quitar(c);
				return true;
			}
		}
		return false;
	}

	V definicion(C c) {
		return obtener(c);
	}
	
	Integer tamanio() { 
		return entradas.size();
	}
	
	boolean estaVacio() {
		return entradas.isEmpty();
	}
}