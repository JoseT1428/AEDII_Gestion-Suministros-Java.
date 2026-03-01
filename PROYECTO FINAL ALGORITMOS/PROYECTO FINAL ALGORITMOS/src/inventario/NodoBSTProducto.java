package inventario;

public class NodoBSTProducto {

	private Producto producto;
	private NodoBSTProducto izquierda;
	private NodoBSTProducto derecha;

	public NodoBSTProducto(Producto producto) {
		this.producto = producto;
	}

	public Producto getProducto() {
		return producto;
	}

	public void setProducto(Producto producto) {
		this.producto = producto;
	}

	public NodoBSTProducto getIzquierda() {
		return izquierda;
	}

	public void setIzquierda(NodoBSTProducto izquierda) {
		this.izquierda = izquierda;
	}

	public NodoBSTProducto getDerecha() {
		return derecha;
	}

	public void setDerecha(NodoBSTProducto derecha) {
		this.derecha = derecha;
	}

}