package red;

public class Arista {

	private final String codigoDestino;
	private int distanciaKm;

	public Arista(String codigoDestino, int distanciaKm) {
		this.codigoDestino = codigoDestino;
		this.distanciaKm = distanciaKm;
	}

	public String getCodigoDestino() {
		return codigoDestino;
	}

	public int getDistanciaKm() {
		return distanciaKm;
	}

	public void setDistanciaKm(int distanciaKm) {
		this.distanciaKm = distanciaKm;
	}

}