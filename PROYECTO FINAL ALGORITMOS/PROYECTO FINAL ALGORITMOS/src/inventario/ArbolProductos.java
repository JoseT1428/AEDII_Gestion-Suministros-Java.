package inventario;

import java.util.ArrayList;
import java.util.List;

public class ArbolProductos {
	private NodoBSTProducto raiz;

	public boolean insertarProducto(Producto p) {
		if (p == null)
			return false;
		if (p.getSku() <= 0)
			return false;
		if (buscarProducto(p.getSku()) != null)
			return false;

		raiz = insertarRec(raiz, p);
		return true;
	}

	private NodoBSTProducto insertarRec(NodoBSTProducto actual, Producto p) {
		if (actual == null)
			return new NodoBSTProducto(p);

		if (p.getSku() < actual.getProducto().getSku()) {
			actual.setIzquierda(insertarRec(actual.getIzquierda(), p));
		} else {
			actual.setDerecha(insertarRec(actual.getDerecha(), p));
		}
		return actual;
	}

	public Producto buscarProducto(int sku) {
		NodoBSTProducto n = buscarRec(raiz, sku);
		return (n == null) ? null : n.getProducto();
	}

	private NodoBSTProducto buscarRec(NodoBSTProducto actual, int sku) {
		if (actual == null)
			return null;
		int clave = actual.getProducto().getSku();
		if (sku == clave)
			return actual;
		if (sku < clave)
			return buscarRec(actual.getIzquierda(), sku);
		return buscarRec(actual.getDerecha(), sku);
	}

	public boolean eliminarProducto(int sku) {
		if (buscarProducto(sku) == null)
			return false;
		raiz = eliminarRec(raiz, sku);
		return true;
	}

	private NodoBSTProducto eliminarRec(NodoBSTProducto actual, int sku) {
		if (actual == null)
			return null;

		int clave = actual.getProducto().getSku();
		if (sku < clave) {
			actual.setIzquierda(eliminarRec(actual.getIzquierda(), sku));

		} else if (sku > clave) {
			actual.setDerecha(eliminarRec(actual.getDerecha(), sku));

		} else {
			if (actual.getIzquierda() == null && actual.getDerecha() == null)
				return null;
			if (actual.getIzquierda() == null)
				return actual.getDerecha();
			if (actual.getDerecha() == null)
				return actual.getIzquierda();

			NodoBSTProducto sucesor = minimo(actual.getDerecha());
			actual.setProducto(sucesor.getProducto());
			actual.setDerecha(eliminarRec(actual.getDerecha(), sucesor.getProducto().getSku()));

		}
		return actual;
	}

	private NodoBSTProducto minimo(NodoBSTProducto n) {

		NodoBSTProducto actual = n;
		while (actual != null && actual.getIzquierda() != null) {
			actual = actual.getIzquierda();

		}
		return actual;
	}

	public List<Producto> listarProductosInOrden() {

		List<Producto> lista = new ArrayList<>();
		inOrdenRec(raiz, lista);
		return lista;
	}

	private void inOrdenRec(NodoBSTProducto n, List<Producto> lista) {
		if (n == null)
			return;
		inOrdenRec(n.getIzquierda(), lista);
		lista.add(n.getProducto());
		inOrdenRec(n.getDerecha(), lista);
	}

}