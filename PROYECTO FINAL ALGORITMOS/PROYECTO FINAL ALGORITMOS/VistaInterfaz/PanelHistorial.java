package VistaInterfaz;

import app.SistemaLogistica;
import historial.ListaDobleHistorial;
import historial.RegistroOperacion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelHistorial extends JPanel {

	private final ListaDobleHistorial inventario;

	private final DefaultTableModel modelo;
	private final JTable tablaInventario;

	private final JLabel lblRegistroActual = new JLabel("Registro actual: (sin datos)");

	public PanelHistorial(SistemaLogistica sistema) {
		this.inventario = sistema.getInventario();

		setLayout(new BorderLayout(10, 10));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(new Color(250, 250, 250));

		JPanel top = new JPanel(new BorderLayout(8, 8));
		top.setBackground(new Color(250, 250, 250));

		JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		acciones.setBackground(new Color(250, 250, 250));

		JButton btnInicio = new JButton("⏮ Inicio");
		JButton btnAnterior = new JButton("◀ Anterior");
		JButton btnSiguiente = new JButton("Siguiente ▶");
		JButton btnFinal = new JButton("Final ⏭");

		acciones.add(btnInicio);
		acciones.add(btnAnterior);
		acciones.add(btnSiguiente);
		acciones.add(btnFinal);

		lblRegistroActual.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblRegistroActual.setForeground(new Color(40, 40, 40));

		top.add(acciones, BorderLayout.WEST);
		top.add(lblRegistroActual, BorderLayout.CENTER);
		add(top, BorderLayout.NORTH);

		modelo = new DefaultTableModel(new String[] { "Fecha/Hora", "Tipo", "Detalle", "SKU", "Cantidad", "Origen",
				"Destino", "Distancia (km)" }, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};

		tablaInventario = new JTable(modelo);
		tablaInventario.setRowHeight(24);

		JScrollPane sp = new JScrollPane(tablaInventario);
		sp.setBorder(BorderFactory.createTitledBorder("Inventario"));
		add(sp, BorderLayout.CENTER);

		refrescar();

		btnInicio.addActionListener(e -> {
			inventario.irAlPrimero();
			actualizarRegistroActual();
		});

		btnFinal.addActionListener(e -> {
			inventario.irAlUltimo();
			actualizarRegistroActual();
		});

		btnAnterior.addActionListener(e -> {
			inventario.registroAnterior();
			actualizarRegistroActual();
		});

		btnSiguiente.addActionListener(e -> {
			inventario.registroSiguiente();
			actualizarRegistroActual();
		});

	}

	public void refrescar() {
		modelo.setRowCount(0);

		List<RegistroOperacion> lista = inventario.listarRegistros();
		for (RegistroOperacion r : lista) {
			modelo.addRow(new Object[] { r.getFechaHora(), r.getTipo(), r.getDetalle(), r.getSku(), r.getCantidad(),
					r.getOrigen(), r.getDestino(), r.getDistanciaKm() });
		}

		actualizarRegistroActual();
	}

	private void actualizarRegistroActual() {
		RegistroOperacion r = inventario.getRegistroActual();
		if (r == null) {
			lblRegistroActual.setText("Registro actual: (sin datos)");
			return;
		}

		lblRegistroActual
				.setText("Registro actual → [" + r.getFechaHora() + "] " + r.getTipo() + " | " + r.getDetalle());
	}

}