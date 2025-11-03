package entidades;

import java.util.LinkedList;

public class Conjunto<T> {
	
	// NO USAR HASHSET ni HASHMAP
	
	// elegir la coleccion a usar para almacenar los elementos.
	// op1) LinkedList
	// op2) ArrayList
	
	// Caracteristicas: 
	//  - Tiene cantidad de elementos dinamica.
	//  - Todos los elementos del mismo tipo.
	// 	- No puede tener elementos repetidos.
	//  - No tienen orden.
		
	private LinkedList<T> elems;
	private int indice;
	
	// Constructor1
	Conjunto(){
		elems = new LinkedList<>();
		indice = 0;
	}

	int tamanio(){
		return elems.size();
	}
	
	// agrega si no existe
	boolean agregar(T n) {
		if(pertenece(n)) {
			return false;
		}
		return elems.add(n);
	}
	
	boolean pertenece(T n) {
		return elems.contains(n);
	}
	
	// quita un elemento del conjunto. 
	// si no está, no hace nada.
	void quitar(T n) {
		elems.remove(n);
	}
	

	// devuelve los elementos de a uno.
	// sin repetir hasta que se hayan devuelto todos.
	// 
	// Si no hay elementos devuelve null
	T dameUno() {
		if (estaVacio()) {
			return null;
		}
		indice++;
		if (indice >= tamanio()) {
			indice = 0;
		}
		return elems.get(indice);
	}
	
	boolean estaVacio() {
		return tamanio() == 0;
	}
	
	// desafios !!
	
	// union1: Destructiva
	void union1(Conjunto<T> c){
		for (T elems : c.elems) {
			this.agregar(elems);
		}
	}
	// union2: No debe tener Aliasing!
	Conjunto<T> union2(Conjunto<T> c){
		Conjunto<T> nuevo = new Conjunto<>();
		for (T elems: this.elems) {
			nuevo.agregar(elems);
		}
		for (T elems : c.elems) {
			nuevo.agregar(elems);
		}
		return nuevo;
	}

	// interseccion1: Destructiva
	void interseccion1(Conjunto<T> c){
		LinkedList<T> comunes = new LinkedList<>();
		for (T elems : this.elems) {
			if (c.pertenece(elems)) {
				comunes.add(elems);
			}
		}
		elems = comunes;
	}
	//interseccion2: No debe tener Aliasing!
	Conjunto<T> interseccion2(Conjunto<T> c){
		Conjunto<T> nuevo = new Conjunto<>();
		for (T elems : this.elems) {
			if (c.pertenece(elems)){
				nuevo.agregar(elems);
			}
		}
		return nuevo;
	}
	
	@Override
	public String toString() {
		return elems.toString();
	}
}