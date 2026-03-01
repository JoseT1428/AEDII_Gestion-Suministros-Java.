package inventario;

public class Producto {

	private int sku;
	private String nombre;
	private String categoria;
	private int stock;

	public Producto(int sku, String nombre, String categoria, int stock) {
		this.sku = sku;
		this.nombre = nombre;
		this.categoria = categoria;
		this.stock = stock;
	}

	public int getSku() {
		return sku;
	}

	public void setSku(int sku) {
		this.sku = sku;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int stock) {
		this.stock = stock;
	}

}