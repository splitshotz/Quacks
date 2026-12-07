import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class PlayerSetup extends GameScreen implements KeyListener {

	private static final int MAX_NAME = 12;
	private static final int[] ROW_Y = { 228, 311, 394, 477 };

	private CircleButton helpButton = new CircleButton(1227, 39, 35);
	private Button backButton = new Button(174, 412, 620, 699);
	private Button startButton = new Button(867, 1105, 620, 699);
	private Button[] nameFields = new Button[4];

	private String[] names = { "", "", "", "" };
	private int typingIn = 0;

	public PlayerSetup(GameState game) {
		super(game, "playerSetup.png");
		buttonList.add(helpButton);
		buttonList.add(backButton);
		buttonList.add(startButton);
		for (int row = 0; row < 4; row++) {
			nameFields[row] = new Button(284, 755, ROW_Y[row] - 26, ROW_Y[row] + 25);
			buttonList.add(nameFields[row]);
		}
		setFocusable(true);
		setFocusTraversalKeysEnabled(false);
		addKeyListener(this);
	}

	protected void drawScreen(Graphics2D g) {
		for (int row = 0; row < 4; row++) {
			int y = ROW_Y[row];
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
		}
	}

	protected void clicked(int x, int y) {
		requestFocusInWindow();
		if (helpButton.wasClicked(x, y)) {
			game.openHelp();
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
		}
	}

	private void tryToStart() {
		for (int i = 0; i < 4; i++) {
			if (names[i].trim().isEmpty()) {
				showNotice("Missing Name", "Player " + (i + 1) + " needs a name");
				return;
			}
			for (int j = 0; j < i; j++) {
				if (names[i].trim().equalsIgnoreCase(names[j].trim())) {
					showNotice("Same Name", "Names have to be different");
					return;
				}
			}
		}
		String[] trimmed = new String[4];
		for (int i = 0; i < 4; i++) {
			trimmed[i] = names[i].trim();
		}
		game.setupGame(trimmed, PlayerColor.values());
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
