import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class PlayerSetup extends GameScreen implements KeyListener {

	private static final int MAX_NAME = 12;
	private static final int[] ROW_Y = { 228, 311, 394, 477 };
	private static final int[] DOT_X = { 810, 880, 950, 1020 };

	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button backButton = new Button(174, 412, 620, 699);
	private Button startButton = new Button(867, 1105, 620, 699);
	private Button[] nameFields = new Button[4];
	private CircleButton[][] colorDots = new CircleButton[4][4];

	private String[] names = { "", "", "", "" };
	private PlayerColor[] colors = { PlayerColor.RED, PlayerColor.BLUE, PlayerColor.YELLOW, PlayerColor.GREEN };
	private int typingIn = 0;

	public PlayerSetup(GameState game) {
		super(game, "playerSetup.png");
		buttonList.add(helpButton);
		buttonList.add(backButton);
		buttonList.add(startButton);
		for (int row = 0; row < 4; row++) {
			nameFields[row] = new Button(284, 755, ROW_Y[row] - 26, ROW_Y[row] + 25);
			buttonList.add(nameFields[row]);
			for (int c = 0; c < 4; c++) {
				colorDots[row][c] = new CircleButton(DOT_X[c], ROW_Y[row], 20);
				buttonList.add(colorDots[row][c]);
			}
		}
		setFocusable(true);
		setFocusTraversalKeysEnabled(false);
		addKeyListener(this);
	}

	protected void drawScreen(Graphics2D g) {
		for (int row = 0; row < 4; row++) {
			int y = ROW_Y[row];
			ChipPainter.drawDrop(g, colors[row], 198, y - 33, 67);

			if (names[row].isEmpty()) {
				g.setColor(Theme.GRAY);
				g.setFont(Theme.font(24));
				g.drawString("Player " + (row + 1), 298, y + 9);
			} else {
				Theme.text(g, names[row], 298, y + 9, 24);
			}
			if (row == typingIn) {
				g.setFont(Theme.font(24));
				int caretX = 298 + (names[row].isEmpty() ? 0 : g.getFontMetrics().stringWidth(names[row]) + 2);
				g.setColor(Color.BLACK);
				g.fillRect(caretX, y - 14, 3, 28);
			}

			for (int c = 0; c < 4; c++) {
				CircleButton dot = colorDots[row][c];
				if (colors[row].ordinal() == c) {
					g.setColor(Color.BLACK);
					g.setStroke(new BasicStroke(4));
					g.drawOval(dot.getLeft() - 4, dot.getTop() - 4, dot.getWidth() + 8, dot.getHeight() + 8);
					g.setStroke(new BasicStroke(1));
				}
			}
		}
	}

	protected void clicked(int x, int y) {
		requestFocusInWindow();
		if (helpButton.wasClicked(x, y)) {
			showRules();
		}
		if (backButton.wasClicked(x, y)) {
			game.setScreen("MainMenu");
		}
		if (startButton.wasClicked(x, y)) {
			tryToStart();
		}
		for (int row = 0; row < 4; row++) {
			if (nameFields[row].wasClicked(x, y)) {
				typingIn = row;
			}
			for (int c = 0; c < 4; c++) {
				if (colorDots[row][c].wasClicked(x, y)) {
					pickColor(row, PlayerColor.values()[c]);
				}
			}
		}
	}

	// every player needs their own color, so if someone else had it they get ours
	private void pickColor(int row, PlayerColor color) {
		for (int other = 0; other < 4; other++) {
			if (colors[other] == color) {
				colors[other] = colors[row];
			}
		}
		colors[row] = color;
	}

	private void tryToStart() {
		for (int i = 0; i < 4; i++) {
			if (names[i].trim().isEmpty()) {
				showNotice("Missing Name", "Player " + (i + 1) + " needs a name.");
				return;
			}
			for (int j = 0; j < i; j++) {
				if (names[i].trim().equalsIgnoreCase(names[j].trim())) {
					showNotice("Same Name", "Two players can't both be called " + names[i].trim() + ".");
					return;
				}
			}
		}
		String[] trimmed = new String[4];
		for (int i = 0; i < 4; i++) {
			trimmed[i] = names[i].trim();
		}
		game.setupGame(trimmed, colors.clone());
	}

	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !names[typingIn].isEmpty()) {
			names[typingIn] = names[typingIn].substring(0, names[typingIn].length() - 1);
		} else if (e.getKeyCode() == KeyEvent.VK_TAB || e.getKeyCode() == KeyEvent.VK_ENTER) {
			typingIn = (typingIn + 1) % 4;
		}
		repaint();
	}

	public void keyTyped(KeyEvent e) {
		char c = e.getKeyChar();
		if (c >= ' ' && c < 127 && names[typingIn].length() < MAX_NAME) {
			names[typingIn] += c;
			repaint();
		}
	}

	public void keyReleased(KeyEvent e) {
	}
}
