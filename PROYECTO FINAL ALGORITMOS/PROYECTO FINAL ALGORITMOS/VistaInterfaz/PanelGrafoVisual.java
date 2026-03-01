package VistaInterfaz;

import red.Arista;
import red.GrafoRed;
import red.NodoRed;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class PanelGrafoVisual extends JPanel {

	private final GrafoRed red;
	private List<String> caminoResaltado;

	public PanelGrafoVisual(GrafoRed red) {
		this.red = red;
		setBackground(new Color(245, 248, 252));
		setBorder(BorderFactory.createTitledBorder("Red"));
	}

	public void setCaminoResaltado(List<String> camino) {
		this.caminoResaltado = camino;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;

		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		List<String> sedes = red.listarSedesOrdenadas();
		int n = sedes.size();
		if (n == 0) {
			g2.setColor(new Color(120, 120, 120));
			g2.drawString("No hay sedes registradas.", 20, 30);
			return;
		}

		int cx = getWidth() / 2;
		int cy = getHeight() / 2;
		int radio = Math.min(getWidth(), getHeight()) / 3;

		for (int i = 0; i < n; i++) {
			String codigo = sedes.get(i);
			NodoRed sede = red.getSedesPorCodigo().get(codigo);

			double ang = 2 * Math.PI * i / n;
			int x = (int) (cx + radio * Math.cos(ang));
			int y = (int) (cy + radio * Math.sin(ang));

			sede.setPosX(x);
			sede.setPosY(y);
		}

		Map<String, List<Arista>> adj = red.getAdyacencia();

		Font fontEtiqueta = new Font("SansSerif", Font.BOLD, 12);
		g2.setFont(fontEtiqueta);
		FontMetrics fmEtiqueta = g2.getFontMetrics();

		for (String u : sedes) {
			NodoRed su = red.getSedesPorCodigo().get(u);

			for (Arista ar : adj.get(u)) {
				String v = ar.getCodigoDestino();
				if (u.compareTo(v) >= 0)
					continue;

				NodoRed sv = red.getSedesPorCodigo().get(v);
				boolean resaltada = esAristaDelCamino(u, v);

				if (resaltada) {
					g2.setStroke(new BasicStroke(3.2f));
					g2.setColor(new Color(0, 102, 204));
				} else {
					g2.setStroke(new BasicStroke(1.6f));
					g2.setColor(new Color(120, 140, 160));
				}

				g2.drawLine(su.getPosX(), su.getPosY(), sv.getPosX(), sv.getPosY());

				int mx = (su.getPosX() + sv.getPosX()) / 2;
				int my = (su.getPosY() + sv.getPosY()) / 2;

				String label = ar.getDistanciaKm() + " km";

				int padX = 8;
				int padY = 4;
				int textW = fmEtiqueta.stringWidth(label);
				int boxW = textW + padX * 2;
				int boxH = fmEtiqueta.getHeight() + padY;

				int boxX = mx - boxW / 2;
				int boxY = my - boxH / 2;

				g2.setColor(new Color(30, 30, 30, 210));
				g2.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);

				g2.setColor(Color.WHITE);
				int textX = boxX + padX;
				int textY = boxY + padY + fmEtiqueta.getAscent() - 1;
				g2.drawString(label, textX, textY);
			}
		}

		for (String codigo : sedes) {
			NodoRed sede = red.getSedesPorCodigo().get(codigo);

			int r = 26;
			int x = sede.getPosX();
			int y = sede.getPosY();
			int diam = r * 2;

			g2.setColor(new Color(30, 144, 255));
			g2.fillOval(x - r, y - r, diam, diam);

			g2.setColor(new Color(10, 60, 120));
			g2.setStroke(new BasicStroke(2f));
			g2.drawOval(x - r, y - r, diam, diam);

			String texto = codigo;
			boolean abreviado = false;

			int maxW = diam - 10;
			Font font = ajustarFuenteParaTexto(g2, texto, maxW, 14, 8);

			if (g2.getFontMetrics(font).stringWidth(texto) > maxW) {
				texto = abreviarCodigo(codigo);
				abreviado = true;
				font = ajustarFuenteParaTexto(g2, texto, maxW, 14, 8);
			}

			g2.setFont(font);
			FontMetrics fm = g2.getFontMetrics();

			int tx = x - fm.stringWidth(texto) / 2;
			int ty = y + (fm.getAscent() - fm.getDescent()) / 2;
			g2.setColor(Color.WHITE);
			g2.drawString(texto, tx, ty);

			g2.setColor(new Color(40, 40, 40));
			Font fontAbajo = new Font("SansSerif", Font.PLAIN, 12);
			g2.setFont(fontAbajo);
			FontMetrics fmB = g2.getFontMetrics();

			int y1 = y + r + 18;

			if (abreviado) {
				String provinciaCompleta = codigo;
				int px = x - fmB.stringWidth(provinciaCompleta) / 2;
				g2.drawString(provinciaCompleta, px, y1);

				String nombre = sede.getNombreSede();
				int y2 = y1 + 16;
				int nx = x - fmB.stringWidth(nombre) / 2;
				g2.drawString(nombre, nx, y2);
			} else {
				String nombre = sede.getNombreSede();
				int nx = x - fmB.stringWidth(nombre) / 2;
				g2.drawString(nombre, nx, y1);
			}
		}
	}

	private Font ajustarFuenteParaTexto(Graphics2D g2, String texto, int maxWidth, int sizeMax, int sizeMin) {
		for (int s = sizeMax; s >= sizeMin; s--) {
			Font f = new Font("SansSerif", Font.BOLD, s);
			if (g2.getFontMetrics(f).stringWidth(texto) <= maxWidth)
				return f;
		}

		return new Font("SansSerif", Font.BOLD, sizeMin);

	}

	private String abreviarCodigo(String codigo) {
		String[] partes = codigo.trim().split("\\s+");
		if (partes.length > 1) {
			StringBuilder sb = new StringBuilder();
			for (String p : partes) {
				if (!p.isEmpty())
					sb.append(p.charAt(0));
				if (sb.length() == 4)
					break;
			}

			return sb.toString().toUpperCase();

		}

		return (codigo.length() <= 4) ? codigo : codigo.substring(0, 4);
	}

	private boolean esAristaDelCamino(String a, String b) {
		if (caminoResaltado == null || caminoResaltado.size() < 2)
			return false;
		for (int i = 0; i < caminoResaltado.size() - 1; i++) {
			String u = caminoResaltado.get(i);
			String v = caminoResaltado.get(i + 1);
			if ((u.equals(a) && v.equals(b)) || (u.equals(b) && v.equals(a)))
				return true;
		}

		return false;
	}

}