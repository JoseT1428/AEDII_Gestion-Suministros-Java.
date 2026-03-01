package app;

import javax.swing.SwingUtilities;
import VistaInterfaz.VentanaPrincipal;

public class App {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			SistemaLogistica sistema = new SistemaLogistica();
			VentanaPrincipal ventana = new VentanaPrincipal(sistema);
			ventana.setVisible(true);
		});
	}

}