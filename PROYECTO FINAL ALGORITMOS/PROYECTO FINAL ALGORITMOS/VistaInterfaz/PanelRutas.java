package VistaInterfaz;

import app.SistemaLogistica;
import red.ResultadoRuta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PanelRutas extends JPanel {

	private final SistemaLogistica sistema;
	private final PanelGrafoVisual grafoEnEstaVista;
	private final PanelGrafoVisual grafoEnRed;

	private final JComboBox<String> comboSedeOrigen = new JComboBox<>();
	private final JComboBox<String> comboSedeDestino = new JComboBox<>();
	private final JTextArea areaResultado = new JTextArea();

	public PanelRutas(SistemaLogistica sistema, PanelGrafoVisual grafoEnEstaVista, PanelGrafoVisual grafoEnRed) {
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
				BorderFactory.createTitledBorder("Buscador de rutas")));
		card.setPreferredSize(new Dimension(380, 220));

		card.add(fila("Sede origen:", comboSedeOrigen));
		card.add(fila("Sede destino:", comboSedeDestino));

		JButton btnCalcular = new JButton("Calcular ruta óptima");
		card.add(Box.createVerticalStrut(8));
		card.add(btnCalcular);

		add(card, BorderLayout.WEST);

		areaResultado.setEditable(false);
		areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
		JScrollPane spResultado = new JScrollPane(areaResultado);
		spResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));

		grafoEnEstaVista.setBorder(BorderFactory.createTitledBorder("Red"));

		JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spResultado, grafoEnEstaVista);
		split.setResizeWeight(0.35);
		add(split, BorderLayout.CENTER);

		refrescar();

		btnCalcular.addActionListener(e -> {
			String origen = (String) comboSedeOrigen.getSelectedItem();
			String destino = (String) comboSedeDestino.getSelectedItem();
			if (origen == null || destino == null)
				return;

			if (origen.equals(destino)) {
				msg("Origen y destino no pueden ser iguales.");
				return;
			}

			ResultadoRuta ruta = sistema.calcularRutaOptima(origen, destino);

			if (ruta == null || !ruta.encontrada()) {
				areaResultado.setText("No existe ruta entre " + origen + " y " + destino + ".");
				resaltarCamino(null);
				return;
			}

			List<String> camino = ruta.getCamino();

			String texto = "" + "Ruta óptima encontrada\n" + "Distancia total: " + ruta.getDistanciaTotalKm() + " km\n"
					+ "Camino: " + String.join(" -> ", camino) + "\n";

			areaResultado.setText(texto);
			resaltarCamino(camino);
		});

	}

	public void refrescar() {
		String selO = (String) comboSedeOrigen.getSelectedItem();
		String selD = (String) comboSedeDestino.getSelectedItem();

		comboSedeOrigen.removeAllItems();
		comboSedeDestino.removeAllItems();

		for (String sede : sistema.getRedDistribucion().listarSedesOrdenadas()) {
			comboSedeOrigen.addItem(sede);
			comboSedeDestino.addItem(sede);
		}

		if (selO != null)
			comboSedeOrigen.setSelectedItem(selO);
		if (selD != null)
			comboSedeDestino.setSelectedItem(selD);
	}

	private void resaltarCamino(List<String> camino) {
		grafoEnEstaVista.setCaminoResaltado(camino);
		grafoEnRed.setCaminoResaltado(camino);

	}

	private JPanel fila(String et, JComponent c) {
		JPanel p = new JPanel(new BorderLayout(6, 6));
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(8, 8, 8, 8));
		JLabel l = new JLabel(et);
		l.setPreferredSize(new Dimension(110, 24));
		p.add(l, BorderLayout.WEST);
		p.add(c, BorderLayout.CENTER);
		return p;

	}

	private void msg(String s) {
		JOptionPane.showMessageDialog(this, s);

	}

}