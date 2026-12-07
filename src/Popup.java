import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

// The choice pop-up from the mockups. It covers the screen so nothing behind it can be clicked.
public class Popup {

	private static final int WIDTH = 660;
	private static final int BUTTON_HEIGHT = 50;

	private String title;
	private String message;
	private ArrayList<String> options;
	private PlayerColor color;
	private ArrayList<TextButton> buttons = new ArrayList<>();
	private ArrayList<String> lines;
	private int x, y, height;

	public Popup(String title, String message, ArrayList<String> options, PlayerColor color) {
		this.title = title;
		this.message = message;
		this.options = options;
		this.color = color;
	}

	public static Popup message(String title, String message) {
		ArrayList<String> ok = new ArrayList<>();
		ok.add("OK");
		return new Popup(title, message, ok, null);
	}

	// needs the Graphics to measure the text, so it runs the first time we draw
	private void layout(Graphics2D g) {
		lines = new ArrayList<>();
		for (String paragraph : message.split("\n")) {
			lines.addAll(Theme.wrap(g, paragraph, WIDTH - 60, 20));
		}
		int columns = options.size() > 2 ? 2 : options.size();
		int rows = (options.size() + columns - 1) / columns;
		height = 90 + lines.size() * 26 + 20 + rows * (BUTTON_HEIGHT + 12) + 10;
		x = (GameScreen.WIDTH - WIDTH) / 2;
		y = (GameScreen.HEIGHT - height) / 2;

		int buttonWidth = (WIDTH - 60 - (columns - 1) * 16) / columns;
		int buttonTop = y + 90 + lines.size() * 26 + 20;
		for (int i = 0; i < options.size(); i++) {
			int bx = x + 30 + (i % columns) * (buttonWidth + 16);
			int by = buttonTop + (i / columns) * (BUTTON_HEIGHT + 12);
			Color c = Theme.GREEN;
			if (options.size() > 1 && i == options.size() - 1) {
				c = Theme.BLUE;
			}
			buttons.add(new TextButton(bx, bx + buttonWidth, by, by + BUTTON_HEIGHT, options.get(i), c));
		}
	}

	public void draw(Graphics2D g) {
		if (lines == null) {
			layout(g);
		}
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRect(0, 0, GameScreen.WIDTH, GameScreen.HEIGHT);

		g.setColor(Color.BLACK);
		g.fillRect(x + 6, y + 6, WIDTH, height);
		g.setColor(Theme.YELLOW);
		g.fillRect(x, y, WIDTH, height);
		g.setColor(Color.BLACK);
		g.setStroke(new BasicStroke(3));
		g.drawRect(x, y, WIDTH, height);
		g.setStroke(new BasicStroke(1));

		int titleX = x + 30;
		if (color != null) {
			ChipPainter.drawDrop(g, color, x + 24, y + 22, 48);
			titleX = x + 84;
		}
		g.setColor(Color.BLACK);
		Theme.fitted(g, title.toUpperCase(), titleX, y + 60, 34, WIDTH - (titleX - x) - 20);

		g.setFont(Theme.font(20));
		for (int i = 0; i < lines.size(); i++) {
			g.drawString(lines.get(i), x + 30, y + 105 + i * 26);
		}
		for (TextButton b : buttons) {
			b.draw(g);
		}
	}

	// which option was clicked, or -1
	public int clicked(int mx, int my) {
		for (int i = 0; i < buttons.size(); i++) {
			if (buttons.get(i).wasClicked(mx, my)) {
				return i;
			}
		}
		return -1;
	}

	public boolean isOverButton(int mx, int my) {
		return clicked(mx, my) >= 0;
	}
}
