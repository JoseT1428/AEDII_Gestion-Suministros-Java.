package historial;

public class RegistroOperacion {
	private final String fechaHora;
	private final String tipo;
	private final String detalle;
	private final String sku;
	private final int cantidad;
	private final String origen;
	private final String destino;
	private final int distanciaKm;

	public RegistroOperacion(String fechaHora, String tipo, String detalle, String sku, int cantidad, String origen,
			String destino, int distanciaKm) {
		this.fechaHora = fechaHora;
		this.tipo = tipo;
		this.detalle = detalle;
		this.sku = sku;
		this.cantidad = cantidad;
		this.origen = origen;
		this.destino = destino;
		this.distanciaKm = distanciaKm;
	}

	public String getFechaHora() {
		return fechaHora;
	}

	public String getTipo() {
		return tipo;
	}

	public String getDetalle() {
		return detalle;
	}

	public String getSku() {
		return sku;
	}

	public int getCantidad() {
		return cantidad;
	}

	public String getOrigen() {
		return origen;
	}

	public String getDestino() {
		return destino;
	}

	public int getDistanciaKm() {
		return distanciaKm;
	}

}