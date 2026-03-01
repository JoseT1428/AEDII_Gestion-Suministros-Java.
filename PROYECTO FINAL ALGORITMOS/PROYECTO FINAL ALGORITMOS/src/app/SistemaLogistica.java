package app;

import java.util.ArrayList;
import java.util.List;

import historial.ListaDobleHistorial;
import historial.RegistroOperacion;
import inventario.ArbolProductos;
import inventario.Producto;
import red.GrafoRed;
import red.ResultadoRuta;
import util.FechaUtil;

public class SistemaLogistica {

	private final GrafoRed redDistribucion;
	private final ArbolProductos inventarioBST;
	private final ListaDobleHistorial inventario;

	private final List<Runnable> observadoresUI;

	public SistemaLogistica() {
		this.redDistribucion = new GrafoRed();
		this.inventarioBST = new ArbolProductos();
		this.inventario = new ListaDobleHistorial();
		this.observadoresUI = new ArrayList<>();

		cargarDatosDemo();
	}

	public void registrarObservadorUI(Runnable accionRefrescar) {
		if (accionRefrescar != null)
			observadoresUI.add(accionRefrescar);
	}

	private void notificarCambios() {
		for (Runnable r : observadoresUI) {
			try {
				r.run();
			} catch (Exception ignored) {

			}
		}
	}

	private void cargarDatosDemo() {
		redDistribucion.registrarSede("CAJAMARCA", "Almacén Cajamarca");
		redDistribucion.registrarSede("CHICLAYO", "Almacén Chiclayo");
		redDistribucion.registrarSede("TRUJILLO", "Almacén Trujillo");
		redDistribucion.registrarSede("LIMA", "Almacén Lima");
		redDistribucion.registrarSede("AREQUIPA", "Almacén Arequipa");

		redDistribucion.registrarRuta("CAJAMARCA", "CHICLAYO", 230);
		redDistribucion.registrarRuta("CHICLAYO", "LIMA", 700);
		redDistribucion.registrarRuta("CHICLAYO", "TRUJILLO", 200);
		redDistribucion.registrarRuta("LIMA", "AREQUIPA", 1100);

		inventarioBST.insertarProducto(new Producto(1001, "Arroz", "Alimentos", 40));
		inventarioBST.insertarProducto(new Producto(1002, "Agua", "Bebidas", 120));
		inventarioBST.insertarProducto(new Producto(2001, "Jabón", "Limpieza", 25));

		registrarEnKardex("INICIO", "Sistema inicializado", "", 0, "", "", 0);
	}

	public boolean registrarSede(String codigoSede, String nombreSede) {
		boolean ok = redDistribucion.registrarSede(codigoSede, nombreSede);
		if (ok) {
			registrarEnKardex("RED", "Sede registrada", "", 0, codigoSede, "", 0);
			notificarCambios();
		}
		return ok;
	}

	public boolean eliminarSede(String codigoSede) {
		boolean ok = redDistribucion.eliminarSede(codigoSede);
		if (ok) {
			registrarEnKardex("RED", "Sede eliminada", "", 0, codigoSede, "", 0);
			notificarCambios();
		}
		return ok;
	}

	public boolean registrarRuta(String sedeOrigen, String sedeDestino, int distanciaKm) {
		boolean ok = redDistribucion.registrarRuta(sedeOrigen, sedeDestino, distanciaKm);
		if (ok) {
			registrarEnKardex("RUTA", "Ruta creada/actualizada", "", 0, sedeOrigen, sedeDestino, distanciaKm);
			notificarCambios();
		}
		return ok;
	}

	public boolean eliminarRuta(String sedeOrigen, String sedeDestino) {
		boolean ok = redDistribucion.eliminarRuta(sedeOrigen, sedeDestino);
		if (ok) {
			registrarEnKardex("RUTA", "Ruta eliminada", "", 0, sedeOrigen, sedeDestino, 0);
			notificarCambios();
		}
		return ok;
	}

	public ResultadoRuta calcularRutaOptima(String sedeOrigen, String sedeDestino) {
		ResultadoRuta r = redDistribucion.rutaMasCortaDijkstra(sedeOrigen, sedeDestino);
		if (r != null && r.encontrada()) {
			registrarEnKardex("DIJKSTRA", "Ruta óptima calculada", "", 0, sedeOrigen, sedeDestino,
					r.getDistanciaTotalKm());
		} else {
			registrarEnKardex("DIJKSTRA", "No existe ruta entre sedes", "", 0, sedeOrigen, sedeDestino, 0);
		}
		notificarCambios();
		return r;
	}

	public boolean registrarProducto(Producto producto) {
		boolean ok = inventarioBST.insertarProducto(producto);
		if (ok) {
			registrarEnKardex("INVENTARIO", "Alta de producto", String.valueOf(producto.getSku()), producto.getStock(),
					"", "", 0);
			notificarCambios();
		}
		return ok;
	}

	public Producto buscarProductoPorSku(int sku) {
		return inventarioBST.buscarProducto(sku);
	}

	public boolean actualizarProducto(Producto productoActualizado) {
		Producto actual = inventarioBST.buscarProducto(productoActualizado.getSku());
		if (actual == null)
			return false;

		inventarioBST.eliminarProducto(productoActualizado.getSku());
		boolean ok = inventarioBST.insertarProducto(productoActualizado);

		if (ok) {
			registrarEnKardex("INVENTARIO", "Producto actualizado", String.valueOf(productoActualizado.getSku()),
					productoActualizado.getStock(), "", "", 0);
			notificarCambios();
		}
		return ok;
	}

	public boolean eliminarProductoPorSku(int sku) {
		Producto existe = inventarioBST.buscarProducto(sku);
		boolean ok = inventarioBST.eliminarProducto(sku);
		if (ok && existe != null) {
			registrarEnKardex("INVENTARIO", "Producto eliminado", String.valueOf(sku), existe.getStock(), "", "", 0);
			notificarCambios();
		}
		return ok;
	}

	public List<Producto> listarProductosOrdenados() {
		return inventarioBST.listarProductosInOrden();
	}

	public boolean registrarIngresoStock(int sku, int cantidad) {
		if (cantidad <= 0)
			return false;

		Producto p = inventarioBST.buscarProducto(sku);
		if (p == null)
			return false;

		p.setStock(p.getStock() + cantidad);
		registrarEnKardex("MOVIMIENTO", "Ingreso de stock", String.valueOf(sku), cantidad, "", "", 0);
		notificarCambios();
		return true;
	}

	public boolean registrarSalidaStock(int sku, int cantidad) {
		if (cantidad <= 0)
			return false;

		Producto p = inventarioBST.buscarProducto(sku);
		if (p == null)
			return false;

		if (p.getStock() < cantidad) {
			registrarEnKardex("MOVIMIENTO", "Salida rechazada (stock insuficiente)", String.valueOf(sku), cantidad, "",
					"", 0);
			notificarCambios();
			return false;
		}

		p.setStock(p.getStock() - cantidad);
		registrarEnKardex("MOVIMIENTO", "Salida de stock", String.valueOf(sku), cantidad, "", "", 0);
		notificarCambios();
		return true;
	}

	public ResultadoRuta registrarDespacho(int sku, int cantidad, String sedeOrigen, String sedeDestino) {
		if (cantidad <= 0)
			return new ResultadoRuta(false, 0, new ArrayList<>());

		Producto p = inventarioBST.buscarProducto(sku);
		if (p == null) {
			registrarEnKardex("DESPACHO", "Despacho rechazado (SKU no existe)", String.valueOf(sku), cantidad,
					sedeOrigen, sedeDestino, 0);
			notificarCambios();
			return new ResultadoRuta(false, 0, new ArrayList<>());
		}

		ResultadoRuta ruta = redDistribucion.rutaMasCortaDijkstra(sedeOrigen, sedeDestino);
		if (ruta == null || !ruta.encontrada()) {
			registrarEnKardex("DESPACHO", "Despacho rechazado (sin ruta disponible)", String.valueOf(sku), cantidad,
					sedeOrigen, sedeDestino, 0);
			notificarCambios();
			return new ResultadoRuta(false, 0, new ArrayList<>());
		}

		if (p.getStock() < cantidad) {
			registrarEnKardex("DESPACHO", "Despacho rechazado (stock insuficiente)", String.valueOf(sku), cantidad,
					sedeOrigen, sedeDestino, ruta.getDistanciaTotalKm());
			notificarCambios();
			return ruta;
		}

		p.setStock(p.getStock() - cantidad);
		registrarEnKardex("DESPACHO", "Despacho realizado", String.valueOf(sku), cantidad, sedeOrigen, sedeDestino,
				ruta.getDistanciaTotalKm());
		notificarCambios();
		return ruta;
	}

	private void registrarEnKardex(String tipo, String detalle, String sku, int cantidad, String origen, String destino,
			int distanciaKm) {
		RegistroOperacion reg = new RegistroOperacion(FechaUtil.ahoraTexto(), tipo, detalle, sku, cantidad, origen,
				destino, distanciaKm);
		inventario.agregarRegistro(reg);
	}

	public GrafoRed getRedDistribucion() {
		return redDistribucion;

	}

	public ListaDobleHistorial getInventario() {
		return inventario;

	}

}