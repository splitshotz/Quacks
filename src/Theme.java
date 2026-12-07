import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import javax.imageio.ImageIO;

// Colors, fonts and the drawing helpers every screen uses, so the whole game looks like the Figma mockups
public class Theme {

	public static final Color YELLOW = new Color(242, 205, 55);
	public static final Color CREAM = new Color(255, 244, 210);
	public static final Color GREEN = new Color(0, 255, 98);
	public static final Color DARK_GREEN = new Color(0, 184, 74);
	public static final Color RED = new Color(233, 60, 60);
	public static final Color BLUE = new Color(128, 186, 226);
	public static final Color GRAY = new Color(166, 166, 166);
	public static final Color LIGHT_GRAY = new Color(217, 217, 217);

	private static HashMap<String, BufferedImage> images = new HashMap<>();
	private static HashMap<Integer, Font> fonts = new HashMap<>();
	private static Font bungee;

	// Every screen image is 1920x1080, so we shrink it once to the 1280x720 window
	public static BufferedImage image(String name) {
		if (!images.containsKey(name)) {
			try {
				BufferedImage full = ImageIO.read(Theme.class.getResource("/images/" + name));
				BufferedImage small = new BufferedImage(GameScreen.WIDTH, GameScreen.HEIGHT, BufferedImage.TYPE_INT_RGB);
				Graphics2D g = small.createGraphics();
				g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				g.drawImage(full, 0, 0, GameScreen.WIDTH, GameScreen.HEIGHT, null);
				g.dispose();
				images.put(name, small);
			} catch (IOException | IllegalArgumentException e) {
				throw new RuntimeException("Couldn't load image " + name, e);
			}
		}
		return images.get(name);
	}

	// Bungee is the font we used in Figma. If it can't load for some reason we fall back to a normal bold font.
	public static Font font(int size) {
		if (bungee == null) {
			try {
				InputStream in = Theme.class.getResourceAsStream("/fonts/Bungee-Regular.ttf");
				bungee = Font.createFont(Font.TRUETYPE_FONT, in);
				in.close();
			} catch (Exception e) {
				bungee = new Font("SansSerif", Font.BOLD, 12);
			}
		}
		if (!fonts.containsKey(size)) {
			fonts.put(size, bungee.deriveFont((float) size));
		}
		return fonts.get(size);
	}

	public static Color chipColor(ChipColor color) {
		switch (color) {
			case WHITE: return new Color(240, 240, 235);
			case ORANGE: return new Color(255, 140, 30);
			case GREEN: return new Color(30, 170, 70);
			case BLUE: return new Color(20, 120, 240);
			case RED: return new Color(235, 30, 30);
			case YELLOW: return new Color(255, 220, 20);
			case PURPLE: return new Color(190, 90, 240);
			default: return new Color(25, 25, 25);
		}
	}

	public static Color playerColor(PlayerColor color) {
		switch (color) {
			case RED: return new Color(240, 30, 30);
			case BLUE: return new Color(0, 130, 255);
			case YELLOW: return new Color(255, 214, 0);
			default: return new Color(0, 230, 100);
		}
	}

	public static void text(Graphics2D g, String s, int x, int y, int size) {
		g.setFont(font(size));
		g.setColor(Color.BLACK);
		g.drawString(s, x, y);
	}

	public static void centered(Graphics2D g, String s, int centerX, int y, int size) {
		g.setFont(font(size));
		g.drawString(s, centerX - g.getFontMetrics().stringWidth(s) / 2, y);
	}

	// Shrinks the font until the text fits in maxWidth
	public static void fitted(Graphics2D g, String s, int x, int y, int size, int maxWidth) {
		int fontSize = size;
		g.setFont(font(fontSize));
		while (fontSize > 10 && g.getFontMetrics().stringWidth(s) > maxWidth) {
			fontSize--;
			g.setFont(font(fontSize));
		}
		g.drawString(s, x, y);
	}

	public static void rightAligned(Graphics2D g, String s, int rightX, int y, int size) {
		g.setFont(font(size));
		g.drawString(s, rightX - g.getFontMetrics().stringWidth(s), y);
	}

	public static ArrayList<String> wrap(Graphics2D g, String text, int width, int size) {
		g.setFont(font(size));
		FontMetrics fm = g.getFontMetrics();
		ArrayList<String> lines = new ArrayList<>();
		String line = "";
		for (String word : text.split(" ")) {
			String next = line.isEmpty() ? word : line + " " + word;
			if (fm.stringWidth(next) > width && !line.isEmpty()) {
				lines.add(line);
				line = word;
			} else {
				line = next;
			}
		}
		if (!line.isEmpty()) {
			lines.add(line);
		}
		return lines;
	}

	// The rounded buttons from Figma: a black shadow a few pixels down and right, then the button on top
	public static void pill(Graphics2D g, int x, int y, int w, int h, Color color, String label, int size) {
		g.setColor(Color.BLACK);
		g.fillRoundRect(x + 4, y + 4, w, h, h, h);
		g.setColor(color);
		g.fillRoundRect(x, y, w, h, h, h);
		g.setColor(Color.BLACK);
		int fontSize = size;
		g.setFont(font(fontSize));
		while (fontSize > 10 && g.getFontMetrics().stringWidth(label) > w - 16) {
			fontSize--;
			g.setFont(font(fontSize));
		}
		FontMetrics fm = g.getFontMetrics();
		g.drawString(label, x + (w - fm.stringWidth(label)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
	}

	public static void outline(Graphics2D g, int x, int y, int w, int h, Color color, int thickness) {
		g.setColor(color);
		g.setStroke(new BasicStroke(thickness));
		g.drawRect(x, y, w, h);
		g.setStroke(new BasicStroke(1));
	}
}
