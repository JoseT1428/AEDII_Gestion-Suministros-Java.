package VistaInterfaz;

import app.SistemaLogistica;
import inventario.Producto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelInventario extends JPanel {

	private final SistemaLogistica sistema;

	private final JTextField campoSku = new JTextField();
	private final JTextField campoNombreProducto = new JTextField();
	private final JTextField campoCategoria = new JTextField();
	private final JTextField campoStock = new JTextField();

	private final DefaultTableModel modeloTabla;
	private final JTable tablaProductos;

	public PanelInventario(SistemaLogistica sistema) {
		this.sistema = sistema;

		setLayout(new BorderLayout(10, 10));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(new Color(250, 250, 250));

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(Color.WHITE);
		card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 220, 230)),
				BorderFactory.createTitledBorder("Inventario")));
		card.setPreferredSize(new Dimension(380, 320));

		card.add(fila("SKU:", campoSku));
		card.add(fila("Producto:", campoNombreProducto));
		card.add(fila("Categoría:", campoCategoria));
		card.add(fila("Stock:", campoStock));

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelBotones.setBackground(Color.WHITE);

		JButton btnRegistrar = new JButton("Registrar");
		JButton btnBuscar = new JButton("Buscar");
		JButton btnActualizar = new JButton("Actualizar");
		JButton btnEliminar = new JButton("Eliminar");

		panelBotones.add(btnRegistrar);
		panelBotones.add(btnBuscar);
		panelBotones.add(btnActualizar);
		panelBotones.add(btnEliminar);

		card.add(panelBotones);

		add(card, BorderLayout.WEST);

		modeloTabla = new DefaultTableModel(new String[] { "SKU", "Producto", "Categoría", "Stock" }, 0) {

			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		tablaProductos = new JTable(modeloTabla);
		tablaProductos.setRowHeight(24);

		JScrollPane sp = new JScrollPane(tablaProductos);
		sp.setBorder(BorderFactory.createTitledBorder("Listado de productos"));
		add(sp, BorderLayout.CENTER);

		refrescar();

		btnRegistrar.addActionListener(e -> {
			Producto p = leerProductoDeFormulario();
			if (p == null)
				return;

			boolean ok = sistema.registrarProducto(p);
			if (!ok)
				msg("No se pudo registrar. ¿SKU repetido o inválido?");
			limpiarFormulario();
		});

		btnBuscar.addActionListener(e -> {
			Integer sku = leerSku();
			if (sku == null)
				return;

			Producto p = sistema.buscarProductoPorSku(sku);
			if (p == null) {
				msg("No existe producto con ese SKU.");
				return;
			}

			campoNombreProducto.setText(p.getNombre());
			campoCategoria.setText(p.getCategoria());
			campoStock.setText(String.valueOf(p.getStock()));
		});

		btnActualizar.addActionListener(e -> {
			Producto p = leerProductoDeFormulario();
			if (p == null)
				return;

			boolean ok = sistema.actualizarProducto(p);
			if (!ok)
				msg("No se pudo actualizar. Primero busca el producto o regístralo.");
			limpiarFormulario();
		});

		btnEliminar.addActionListener(e -> {
			Integer sku = leerSku();
			if (sku == null)
				return;

			boolean ok = sistema.eliminarProductoPorSku(sku);
			if (!ok)
				msg("No se pudo eliminar (quizá no existe).");
			limpiarFormulario();
		});

	}

	public void refrescar() {
		modeloTabla.setRowCount(0);
		List<Producto> lista = sistema.listarProductosOrdenados();
		for (Producto p : lista) {
			modeloTabla.addRow(new Object[] { p.getSku(), p.getNombre(), p.getCategoria(), p.getStock() });

		}

	}

	private JPanel fila(String etiqueta, JComponent campo) {
		JPanel p = new JPanel(new BorderLayout(6, 6));
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(6, 8, 6, 8));

		JLabel l = new JLabel(etiqueta);
		l.setPreferredSize(new Dimension(90, 24));
		p.add(l, BorderLayout.WEST);
		p.add(campo, BorderLayout.CENTER);

		return p;

	}

	private Integer leerSku() {
		try {
			int sku = Integer.parseInt(campoSku.getText().trim());
			if (sku <= 0)
				throw new RuntimeException();
			return sku;
		} catch (Exception e) {
			msg("SKU inválido.");
			return null;
		}

	}

	private Producto leerProductoDeFormulario() {
		Integer sku = leerSku();
		if (sku == null)
			return null;

		String nombre = campoNombreProducto.getText().trim();
		String categoria = campoCategoria.getText().trim();
		if (nombre.isEmpty() || categoria.isEmpty()) {
			msg("Producto y categoría son obligatorios.");
			return null;
		}

		int stock;
		try {
			stock = Integer.parseInt(campoStock.getText().trim());
			if (stock < 0)
				throw new RuntimeException();
		} catch (Exception e) {
			msg("Stock inválido.");
			return null;
		}

		return new Producto(sku, nombre, categoria, stock);

	}

	private void limpiarFormulario() {
		campoSku.setText("");
		campoNombreProducto.setText("");
		campoCategoria.setText("");
		campoStock.setText("");

	}

	private void msg(String s) {
		JOptionPane.showMessageDialog(this, s);

	}

}