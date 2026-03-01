package red;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class GrafoRed {

	private final HashMap<String, NodoRed> sedesPorCodigo;
	private final HashMap<String, List<Arista>> adyacencia;

	public GrafoRed() {
		this.sedesPorCodigo = new HashMap<>();
		this.adyacencia = new HashMap<>();
	}

	private static String normalizarCodigo(String s) {
		return (s == null) ? "" : s.trim().toUpperCase();
	}

	public boolean registrarSede(String codigoSede, String nombreSede) {
		final String codigo = normalizarCodigo(codigoSede);
		if (codigo.isEmpty())
			return false;
		if (sedesPorCodigo.containsKey(codigo))
			return false;

		final String nombre = (nombreSede == null || nombreSede.trim().isEmpty()) ? codigo : nombreSede.trim();

		NodoRed sede = new NodoRed(codigo, nombre);
		sedesPorCodigo.put(codigo, sede);
		adyacencia.put(codigo, new ArrayList<>());
		return true;
	}

	public boolean eliminarSede(String codigoSede) {
		final String codigo = normalizarCodigo(codigoSede);
		if (!sedesPorCodigo.containsKey(codigo))
			return false;

		sedesPorCodigo.remove(codigo);
		adyacencia.remove(codigo);

		for (String k : adyacencia.keySet()) {
			adyacencia.get(k).removeIf(a -> a.getCodigoDestino().equals(codigo));
		}
		return true;
	}

	public List<String> listarSedesOrdenadas() {
		List<String> codigos = new ArrayList<>(sedesPorCodigo.keySet());
		Collections.sort(codigos);
		return codigos;
	}

	public boolean registrarRuta(String sedeOrigen, String sedeDestino, int distanciaKm) {
		final String o = normalizarCodigo(sedeOrigen);
		final String d = normalizarCodigo(sedeDestino);

		if (!validarRuta(o, d, distanciaKm))
			return false;

		upsertArista(o, d, distanciaKm);
		upsertArista(d, o, distanciaKm);

		return true;
	}

	public boolean eliminarRuta(String sedeOrigen, String sedeDestino) {
		final String o = normalizarCodigo(sedeOrigen);
		final String d = normalizarCodigo(sedeDestino);

		if (!sedesPorCodigo.containsKey(o) || !sedesPorCodigo.containsKey(d))
			return false;

		boolean a = adyacencia.get(o).removeIf(ar -> ar.getCodigoDestino().equals(d));
		boolean b = adyacencia.get(d).removeIf(ar -> ar.getCodigoDestino().equals(o));
		return a || b;
	}

	private boolean validarRuta(String o, String d, int distanciaKm) {
		if (o.isEmpty() || d.isEmpty())
			return false;
		if (o.equals(d))
			return false;
		if (distanciaKm <= 0)
			return false;
		return sedesPorCodigo.containsKey(o) && sedesPorCodigo.containsKey(d);
	}

	private void upsertArista(String origen, String destino, int distanciaKm) {
		List<Arista> lista = adyacencia.get(origen);

		for (Arista a : lista) {
			if (a.getCodigoDestino().equals(destino)) {
				a.setDistanciaKm(distanciaKm);
				return;
			}
		}

		lista.add(new Arista(destino, distanciaKm));
	}

	public ResultadoRuta rutaMasCortaDijkstra(String sedeOrigen, String sedeDestino) {
		final String o = normalizarCodigo(sedeOrigen);
		final String d = normalizarCodigo(sedeDestino);

		if (!sedesPorCodigo.containsKey(o) || !sedesPorCodigo.containsKey(d)) {

			return new ResultadoRuta(false, 0, new ArrayList<>());

		}

		HashMap<String, Integer> dist = new HashMap<>();
		HashMap<String, String> prev = new HashMap<>();
		HashMap<String, Boolean> visit = new HashMap<>();

		for (String id : sedesPorCodigo.keySet()) {
			dist.put(id, Integer.MAX_VALUE);
			prev.put(id, null);
			visit.put(id, false);

		}
		dist.put(o, 0);

		for (int i = 0; i < sedesPorCodigo.size(); i++) {
			String u = seleccionarNoVisitadoMenor(dist, visit);
			if (u == null)
				break;
			visit.put(u, true);

			if (u.equals(d))
				break;

			for (Arista ar : adyacencia.get(u)) {
				String v = ar.getCodigoDestino();
				if (visit.get(v))
					continue;

				int du = dist.get(u);
				if (du == Integer.MAX_VALUE)
					continue;

				int alt = du + ar.getDistanciaKm();
				if (alt < dist.get(v)) {
					dist.put(v, alt);
					prev.put(v, u);
				}
			}
		}

		if (dist.get(d) == Integer.MAX_VALUE) {

			return new ResultadoRuta(false, 0, new ArrayList<>());

		}

		List<String> camino = reconstruirCamino(prev, o, d);
		return new ResultadoRuta(true, dist.get(d), camino);

	}

	private String seleccionarNoVisitadoMenor(HashMap<String, Integer> dist, HashMap<String, Boolean> visit) {

		String mejor = null;
		int mejorDist = Integer.MAX_VALUE;

		for (String id : dist.keySet()) {
			if (!visit.get(id) && dist.get(id) < mejorDist) {
				mejorDist = dist.get(id);
				mejor = id;

			}
		}
		return mejor;

	}

	private List<String> reconstruirCamino(HashMap<String, String> prev, String origen, String destino) {
		List<String> camino = new ArrayList<>();
		String actual = destino;

		while (actual != null) {
			camino.add(actual);
			if (actual.equals(origen))
				break;
			actual = prev.get(actual);
		}

		Collections.reverse(camino);
		if (camino.isEmpty() || !camino.get(0).equals(origen))
			return new ArrayList<>();
		return camino;
	}

	public HashMap<String, NodoRed> getSedesPorCodigo() {
		return sedesPorCodigo;
	}

	public HashMap<String, List<Arista>> getAdyacencia() {
		return adyacencia;
	}

}