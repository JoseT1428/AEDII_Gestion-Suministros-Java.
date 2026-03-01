package historial;

import java.util.ArrayList;
import java.util.List;

public class ListaDobleHistorial {
	private NodoDobleHistorial primero;
	private NodoDobleHistorial ultimo;
	private NodoDobleHistorial cursor;

	public void agregarRegistro(RegistroOperacion r) {
		NodoDobleHistorial nuevo = new NodoDobleHistorial(r);

		if (primero == null) {
			primero = ultimo = nuevo;
		} else {
			ultimo.setSiguiente(nuevo);
			nuevo.setAnterior(ultimo);
			ultimo = nuevo;
		}
		cursor = ultimo;
	}

	public RegistroOperacion getRegistroActual() {
		return (cursor == null) ? null : cursor.getRegistro();
	}

	public RegistroOperacion registroSiguiente() {
		if (cursor != null && cursor.getSiguiente() != null) {
			cursor = cursor.getSiguiente();
		}
		return getRegistroActual();
	}

	public RegistroOperacion registroAnterior() {
		if (cursor != null && cursor.getAnterior() != null) {
			cursor = cursor.getAnterior();
		}
		return getRegistroActual();
	}

	public void irAlPrimero() {
		cursor = primero;
	}

	public void irAlUltimo() {
		cursor = ultimo;
	}

	public List<RegistroOperacion> listarRegistros() {
		List<RegistroOperacion> lista = new ArrayList<>();
		NodoDobleHistorial it = primero;

		while (it != null) {
			lista.add(it.getRegistro());
			it = it.getSiguiente();
		}

		return lista;

	}

}