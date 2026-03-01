package VistaInterfaz;

import app.SistemaLogistica;
import inventario.Producto;
import red.ResultadoRuta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PanelDespachos extends JPanel {

	private final SistemaLogistica sistema;
	private final PanelGrafoVisual grafoEnEstaVista;
	private final PanelGrafoVisual grafoEnRed;

	private final JComboBox<Integer> comboSku = new JComboBox<>();
	private final JLabel lblProducto = new JLabel("-");
	private final JLabel lblCategoria = new JLabel("-");
	private final JLabel lblStock = new JLabel("-");

	private final JComboBox<String> comboOperacion = new JComboBox<>(new String[] { "Ingreso", "Salida", "Despacho" });
	private final JTextField campoCantidad = new JTextField();

	private final JComboBox<String> comboOrigen = new JComboBox<>();
	private final JComboBox<String> comboDestino = new JComboBox<>();

	private final JTextArea areaSalida = new JTextArea();

	public PanelDespachos(SistemaLogistica sistema, PanelGrafoVisual grafoEnEstaVista, PanelGrafoVisual grafoEnRed) {
		this.sistema = sistema;
		this.grafoEnEstaVista = grafoEnEstaVista;
		this.grafoEnRed = grafoEnRed;

		setLayout(new BorderLayout(10, 10));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(new Color(250, 250, 250));

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(Color.WHITE);
		card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 220, 230)),
				BorderFactory.createTitledBorder("Despachos y movimientos")));
		card.setPreferredSize(new Dimension(440, 460));

		card.add(fila("SKU:", comboSku));
		card.add(fila("Producto:", lblProducto));
		card.add(fila("Categoría:", lblCategoria));
		card.add(fila("Stock actual:", lblStock));

		card.add(Box.createVerticalStrut(10));
		card.add(fila("Operación:", comboOperacion));
		card.add(fila("Cantidad:", campoCantidad));

		JPanel cardRuta = new JPanel();
		cardRuta.setLayout(new BoxLayout(cardRuta, BoxLayout.Y_AXIS));
		cardRuta.setBackground(Color.WHITE);
		cardRuta.setBorder(BorderFactory.createTitledBorder("Datos de despacho"));

		cardRuta.add(fila("Origen:", comboOrigen));
		cardRuta.add(fila("Destino:", comboDestino));

		card.add(Box.createVerticalStrut(10));
		card.add(cardRuta);

		JButton btnProcesar = new JButton("Procesar");
		btnProcesar.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(Box.createVerticalStrut(10));
		card.add(btnProcesar);

		add(card, BorderLayout.WEST);

		areaSalida.setEditable(false);
		areaSalida.setFont(new Font("Monospaced", Font.PLAIN, 13));
		JScrollPane sp = new JScrollPane(areaSalida);
		sp.setBorder(BorderFactory.createTitledBorder("Salida"));

		grafoEnEstaVista.setBorder(BorderFactory.createTitledBorder("Red"));

		JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, sp, grafoEnEstaVista);
		split.setResizeWeight(0.35);
		add(split, BorderLayout.CENTER);

		refrescar();

		comboSku.addActionListener(e -> actualizarFichaProducto());
		comboOperacion.addActionListener(e -> actualizarHabilitadoRuta());

		btnProcesar.addActionListener(e -> procesarOperacion());

		actualizarFichaProducto();
		actualizarHabilitadoRuta();
	}

	public void refrescar() {
		Integer skuSel = (Integer) comboSku.getSelectedItem();
		String origenSel = (String) comboOrigen.getSelectedItem();
		String destinoSel = (String) comboDestino.getSelectedItem();

		comboSku.removeAllItems();
		for (Producto p : sistema.listarProductosOrdenados()) {
			comboSku.addItem(p.getSku());
		}
		if (skuSel != null)
			comboSku.setSelectedItem(skuSel);

		comboOrigen.removeAllItems();
		comboDestino.removeAllItems();
		for (String sede : sistema.getRedDistribucion().listarSedesOrdenadas()) {
			comboOrigen.addItem(sede);
			comboDestino.addItem(sede);
		}
		if (origenSel != null)
			comboOrigen.setSelectedItem(origenSel);
		if (destinoSel != null)
			comboDestino.setSelectedItem(destinoSel);

		actualizarFichaProducto();
		actualizarHabilitadoRuta();

	}

	private void procesarOperacion() {
		Integer sku = (Integer) comboSku.getSelectedItem();
		if (sku == null) {
			msg("No hay productos. Registra un producto en Inventario.");
			return;
		}

		int cantidad;
		try {
			cantidad = Integer.parseInt(campoCantidad.getText().trim());
			if (cantidad <= 0)
				throw new RuntimeException();
		} catch (Exception ex) {
			msg("Cantidad inválida.");
			return;
		}

		String operacion = (String) comboOperacion.getSelectedItem();
		if (operacion == null)
			return;

		if (!operacion.equals("Despacho")) {
			resaltarCamino(null);
		}

		if (operacion.equals("Ingreso")) {
			boolean ok = sistema.registrarIngresoStock(sku, cantidad);
			areaSalida.setText(ok ? "Ingreso registrado\nSKU: " + sku + "\nCantidad: " + cantidad
					: "No se pudo registrar el ingreso");
			return;
		}

		if (operacion.equals("Salida")) {
			boolean ok = sistema.registrarSalidaStock(sku, cantidad);
			areaSalida.setText(ok ? "Salida registrada\nSKU: " + sku + "\nCantidad: " + cantidad
					: "Salida rechazada (stock insuficiente o SKU inválido)");
			return;
		}

		String origen = (String) comboOrigen.getSelectedItem();
		String destino = (String) comboDestino.getSelectedItem();

		if (origen == null || destino == null) {
			msg("Selecciona origen y destino.");
			return;
		}
		if (origen.equals(destino)) {
			msg("Origen y destino no pueden ser iguales.");
			return;
		}

		Producto antes = sistema.buscarProductoPorSku(sku);
		int stockAntes = (antes == null) ? -1 : antes.getStock();

		ResultadoRuta ruta = sistema.registrarDespacho(sku, cantidad, origen, destino);

		Producto despues = sistema.buscarProductoPorSku(sku);
		int stockDespues = (despues == null) ? -1 : despues.getStock();

		if (ruta == null || !ruta.encontrada()) {
			areaSalida.setText("Despacho rechazado\nNo hay ruta disponible entre " + origen + " y " + destino + ".");
			resaltarCamino(null);

			return;
		}

		boolean despachoAprobado = (stockAntes >= 0 && stockDespues == stockAntes - cantidad);

		StringBuilder sb = new StringBuilder();
		sb.append(despachoAprobado ? "Despacho realizado\n"
				: "Ruta encontrada, pero despacho rechazado (stock insuficiente)\n");
		sb.append("SKU: ").append(sku).append(" | Cantidad: ").append(cantidad).append("\n");
		sb.append("Origen: ").append(origen).append(" -> Destino: ").append(destino).append("\n");
		sb.append("Distancia total: ").append(ruta.getDistanciaTotalKm()).append(" km\n");
		sb.append("Camino: ").append(String.join(" -> ", ruta.getCamino())).append("\n");

		areaSalida.setText(sb.toString());
		resaltarCamino(ruta.getCamino());

	}

	private void actualizarFichaProducto() {
		Integer sku = (Integer) comboSku.getSelectedItem();
		if (sku == null) {
			lblProducto.setText("-");
			lblCategoria.setText("-");
			lblStock.setText("-");
			return;
		}

		Producto p = sistema.buscarProductoPorSku(sku);
		if (p == null) {
			lblProducto.setText("-");
			lblCategoria.setText("-");
			lblStock.setText("-");
			return;
		}

		lblProducto.setText(p.getNombre());
		lblCategoria.setText(p.getCategoria());
		lblStock.setText(String.valueOf(p.getStock()));
	}

	private void actualizarHabilitadoRuta() {
		String op = (String) comboOperacion.getSelectedItem();
		boolean esDespacho = "Despacho".equals(op);

		comboOrigen.setEnabled(esDespacho);
		comboDestino.setEnabled(esDespacho);
	}

	private void resaltarCamino(List<String> camino) {
		grafoEnEstaVista.setCaminoResaltado(camino);
		grafoEnRed.setCaminoResaltado(camino);
	}

	private JPanel fila(String et, JComponent c) {
		JPanel p = new JPanel(new BorderLayout(6, 6));
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(6, 8, 6, 8));
		JLabel l = new JLabel(et);
		l.setPreferredSize(new Dimension(120, 24));
		p.add(l, BorderLayout.WEST);
		p.add(c, BorderLayout.CENTER);
		return p;
	}

	private JPanel fila(String et, JLabel c) {
		JPanel p = new JPanel(new BorderLayout(6, 6));
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(6, 8, 6, 8));
		JLabel l = new JLabel(et);
		l.setPreferredSize(new Dimension(120, 24));
		p.add(l, BorderLayout.WEST);
		p.add(c, BorderLayout.CENTER);
		return p;
	}

	private void msg(String s) {
		JOptionPane.showMessageDialog(this, s);
	}

}