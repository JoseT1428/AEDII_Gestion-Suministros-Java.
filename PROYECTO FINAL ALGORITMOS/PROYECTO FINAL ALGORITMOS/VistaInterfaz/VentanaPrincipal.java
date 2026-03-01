package VistaInterfaz;

import javax.swing.*;
import java.awt.*;
import app.SistemaLogistica;

public class VentanaPrincipal extends JFrame {

	public VentanaPrincipal(SistemaLogistica sistema) {
		setTitle("Gestión de Red de Suministros");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1200, 760);
		setLocationRelativeTo(null);

		try {
			for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
				if ("Nimbus".equals(info.getName())) {
					UIManager.setLookAndFeel(info.getClassName());
					break;

				}
			}

		} catch (Exception ignored) {

		}

		JTabbedPane pestañas = new JTabbedPane();

		PanelGrafoVisual grafoEnRed = new PanelGrafoVisual(sistema.getRedDistribucion());
		PanelGrafoVisual grafoEnRutas = new PanelGrafoVisual(sistema.getRedDistribucion());

		PanelRed panelRed = new PanelRed(sistema, grafoEnRed, grafoEnRutas);
		PanelInventario panelInventario = new PanelInventario(sistema);
		PanelRutas panelRutas = new PanelRutas(sistema, grafoEnRutas, grafoEnRed);
		PanelDespachos panelDespachos = new PanelDespachos(sistema, grafoEnRutas, grafoEnRed);
		PanelHistorial panelHistorial = new PanelHistorial(sistema);

		pestañas.addTab("Configuración de Red", panelRed);
		pestañas.addTab("Inventario", panelInventario);
		pestañas.addTab("Buscador de Rutas", panelRutas);
		pestañas.addTab("Despachos y Movimientos", panelDespachos);
		pestañas.addTab("Historial de Operaciones realizadas", panelHistorial);

		sistema.registrarObservadorUI(() -> {
			panelRed.refrescar();
			panelInventario.refrescar();
			panelRutas.refrescar();
			panelDespachos.refrescar();
			panelHistorial.refrescar();
			grafoEnRed.repaint();
			grafoEnRutas.repaint();

		});

		getContentPane().setLayout(new BorderLayout());
		getContentPane().add(pestañas, BorderLayout.CENTER);

	}

}