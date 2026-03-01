package VistaInterfaz;

import app.SistemaLogistica;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PanelRed extends JPanel {

	private final SistemaLogistica sistema;
	private final PanelGrafoVisual grafoEnEstaVista;
	private final PanelGrafoVisual grafoEnRutas;

	private final JComboBox<String> comboOrigen = new JComboBox<>();
	private final JComboBox<String> comboDestino = new JComboBox<>();
	private final JComboBox<String> comboEliminarSede = new JComboBox<>();
	private final JComboBox<String> comboOrigenEliminarRuta = new JComboBox<>();
	private final JComboBox<String> comboDestinoEliminarRuta = new JComboBox<>();

	public PanelRed(SistemaLogistica sistema, PanelGrafoVisual grafoEnEstaVista, PanelGrafoVisual grafoEnRutas) {
		this.sistema = sistema;
		this.grafoEnEstaVista = grafoEnEstaVista;
		this.grafoEnRutas = grafoEnRutas;

		setLayout(new BorderLayout(10, 10));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(new Color(250, 250, 250));

		JPanel panelIzquierdo = new JPanel();
		panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));
		panelIzquierdo.setBackground(new Color(250, 250, 250));

		JPanel cardSedes = crearCard("Sedes");
		JTextField campoProvincia = new JTextField();
		JTextField campoNombreAlmacen = new JTextField();

		JButton btnRegistrarSede = new JButton("Registrar sede");
		JButton btnEliminarSede = new JButton("Eliminar sede");

		cardSedes.add(crearFila("Provincia/Sede:", campoProvincia));
		cardSedes.add(crearFila("Nombre almacén:", campoNombreAlmacen));
		cardSedes.add(Box.createVerticalStrut(6));
		cardSedes.add(btnRegistrarSede);

		cardSedes.add(Box.createVerticalStrut(10));
		cardSedes.add(new JLabel("Eliminar sede:"));
		cardSedes.add(comboEliminarSede);
		cardSedes.add(Box.createVerticalStrut(6));
		cardSedes.add(btnEliminarSede);

		JPanel cardRutas = crearCard("Rutas");
		JTextField campoDistancia = new JTextField();

		JPanel panelDistancia = new JPanel(new BorderLayout(6, 0));
		panelDistancia.setBackground(Color.WHITE);
		JLabel lblKm = new JLabel("km");
		lblKm.setBorder(new EmptyBorder(0, 6, 0, 0));
		panelDistancia.add(campoDistancia, BorderLayout.CENTER);
		panelDistancia.add(lblKm, BorderLayout.EAST);

		JButton btnRegistrarRuta = new JButton("Registrar ruta");
		JButton btnEliminarRuta = new JButton("Eliminar ruta");

		cardRutas.add(crearFila("Origen:", comboOrigen));
		cardRutas.add(crearFila("Destino:", comboDestino));
		cardRutas.add(crearFila("Distancia:", panelDistancia));
		cardRutas.add(Box.createVerticalStrut(6));
		cardRutas.add(btnRegistrarRuta);

		cardRutas.add(Box.createVerticalStrut(12));
		JLabel lblEliminarRuta = new JLabel("Eliminar ruta:");
		lblEliminarRuta.setFont(new Font("SansSerif", Font.BOLD, 12));
		cardRutas.add(lblEliminarRuta);

		cardRutas.add(crearFila("Origen:", comboOrigenEliminarRuta));
		cardRutas.add(crearFila("Destino:", comboDestinoEliminarRuta));
		cardRutas.add(Box.createVerticalStrut(6));
		cardRutas.add(btnEliminarRuta);

		panelIzquierdo.add(cardSedes);
		panelIzquierdo.add(Box.createVerticalStrut(10));
		panelIzquierdo.add(cardRutas);

		add(panelIzquierdo, BorderLayout.WEST);

		grafoEnEstaVista.setBorder(BorderFactory.createTitledBorder("Red"));
		add(grafoEnEstaVista, BorderLayout.CENTER);
		refrescar();

		btnRegistrarSede.addActionListener(e -> {
			String provincia = campoProvincia.getText().trim().toUpperCase();

			if (provincia.isEmpty()) {
				msg("Ingresa la provincia/sede.");
				return;
			}
			if (provincia.length() < 3) {
				msg("Escribe un nombre válido.");
				return;
			}

			String nombreAlmacen = campoNombreAlmacen.getText().trim();
			if (nombreAlmacen.isEmpty()) {
				nombreAlmacen = "Almacén " + formatearTitulo(provincia);
			}

			boolean ok = sistema.registrarSede(provincia, nombreAlmacen);
			if (!ok)
				msg("No se pudo registrar.");

			campoProvincia.setText("");
			campoNombreAlmacen.setText("");
			limpiarResaltado();

		});

		btnEliminarSede.addActionListener(e -> {
			String provincia = (String) comboEliminarSede.getSelectedItem();
			if (provincia == null)
				return;

			boolean ok = sistema.eliminarSede(provincia);
			if (!ok)
				msg("No se pudo eliminar la sede.");

			limpiarResaltado();

		});

		btnRegistrarRuta.addActionListener(e -> {
			String origen = (String) comboOrigen.getSelectedItem();
			String destino = (String) comboDestino.getSelectedItem();
			if (origen == null || destino == null)
				return;

			if (origen.equals(destino)) {
				msg("Origen y destino no pueden ser iguales.");
				return;
			}

			int distanciaKm;
			try {
				distanciaKm = Integer.parseInt(campoDistancia.getText().trim());
				if (distanciaKm <= 0)
					throw new RuntimeException();

			} catch (Exception ex) {
				msg("Distancia inválida (entero > 0).");
				return;

			}

			boolean ok = sistema.registrarRuta(origen, destino, distanciaKm);
			if (!ok)
				msg("No se pudo registrar la ruta.");

			campoDistancia.setText("");
			limpiarResaltado();

		});

		btnEliminarRuta.addActionListener(e -> {
			String origen = (String) comboOrigenEliminarRuta.getSelectedItem();
			String destino = (String) comboDestinoEliminarRuta.getSelectedItem();
			if (origen == null || destino == null)
				return;

			if (origen.equals(destino)) {
				msg("Origen y destino no pueden ser iguales.");
				return;
			}

			boolean ok = sistema.eliminarRuta(origen, destino);
			if (!ok)
				msg("No se pudo eliminar (quizá no existe).");

			limpiarResaltado();
		});

	}

	public void refrescar() {
		List<String> sedes = sistema.getRedDistribucion().listarSedesOrdenadas();

		String selO = (String) comboOrigen.getSelectedItem();
		String selD = (String) comboDestino.getSelectedItem();
		String selE = (String) comboEliminarSede.getSelectedItem();
		String selOE = (String) comboOrigenEliminarRuta.getSelectedItem();
		String selDE = (String) comboDestinoEliminarRuta.getSelectedItem();

		comboOrigen.removeAllItems();
		comboDestino.removeAllItems();
		comboEliminarSede.removeAllItems();
		comboOrigenEliminarRuta.removeAllItems();
		comboDestinoEliminarRuta.removeAllItems();

		for (String s : sedes) {
			comboOrigen.addItem(s);
			comboDestino.addItem(s);
			comboEliminarSede.addItem(s);
			comboOrigenEliminarRuta.addItem(s);
			comboDestinoEliminarRuta.addItem(s);
		}

		if (selO != null)
			comboOrigen.setSelectedItem(selO);
		if (selD != null)
			comboDestino.setSelectedItem(selD);
		if (selE != null)
			comboEliminarSede.setSelectedItem(selE);
		if (selOE != null)
			comboOrigenEliminarRuta.setSelectedItem(selOE);
		if (selDE != null)
			comboDestinoEliminarRuta.setSelectedItem(selDE);

	}

	private JPanel crearCard(String titulo) {
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(Color.WHITE);
		p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 220, 230)),
				BorderFactory.createTitledBorder(titulo)));

		p.setMaximumSize(new Dimension(390, 1200));
		p.setPreferredSize(new Dimension(390, 340));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		return p;

	}

	private JPanel crearFila(String etiqueta, JComponent campo) {
		JPanel fila = new JPanel(new BorderLayout(6, 6));
		fila.setBackground(Color.WHITE);
		fila.setBorder(new EmptyBorder(6, 8, 6, 8));

		JLabel l = new JLabel(etiqueta);
		l.setPreferredSize(new Dimension(120, 24));
		fila.add(l, BorderLayout.WEST);
		fila.add(campo, BorderLayout.CENTER);
		return fila;

	}

	private void limpiarResaltado() {
		grafoEnEstaVista.setCaminoResaltado(null);
		grafoEnRutas.setCaminoResaltado(null);
		grafoEnEstaVista.repaint();
		grafoEnRutas.repaint();

	}

	private String formatearTitulo(String texto) {
		String[] partes = texto.toLowerCase().split("\\s+");
		StringBuilder sb = new StringBuilder();
		for (String p : partes) {
			if (p.isEmpty())
				continue;
			sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
		}
		return sb.toString().trim();

	}

	private void msg(String s) {
		JOptionPane.showMessageDialog(this, s);

	}

}