import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.JPanel;

// Parent of every screen. Draws the Figma image, the buttons and any pop-up,
// and sends clicks to the screen unless a pop-up is open.
public abstract class GameScreen extends JPanel implements MouseListener, MouseMotionListener {

	public static final int WIDTH = 1280;
	public static final int HEIGHT = 720;

	private static final String RULES = "Everyone brews at the same time. Press Draw to pull a random chip from your bag. "
			+ "It goes that many spaces past your last chip (or past your droplet / rat for the first chip).\n"
			+ "If your white chips add up to more than 7 your pot explodes and you have to stop. "
			+ "The flask puts your last white chip back, once, until you refill it.\n"
			+ "After brewing: the furthest safe pot rolls the bonus die, then green, purple and black chips act, "
			+ "you get a ruby if your scoring space has one, then points and coins. Exploded pots pick points OR coins.\n"
			+ "Buy up to 2 chips of different colors. 2 rubies move your droplet or refill your flask.\n"
			+ "After 9 rounds, every 5 coins and 2 rubies are worth a point. Most points wins.";

	protected GameState game;
	protected ArrayList<Button> buttonList = new ArrayList<Button>();
	private BufferedImage background;

	private Popup notice;
	private Popup decisionPopup;
	private PendingDecision shownDecision;

	public GameScreen(GameState game, String imageName) {
		this.game = game;
		background = Theme.image(imageName);
		setPreferredSize(new Dimension(WIDTH, HEIGHT));
		addMouseListener(this);
		addMouseMotionListener(this);
	}

	protected abstract void drawScreen(Graphics2D g);

	protected abstract void clicked(int x, int y);

	// screens turn their buttons on and off here, based on the game state
	protected void updateButtons() {
	}

	public void onShow() {
	}

	protected void paintComponent(Graphics graphics) {
		super.paintComponent(graphics);
		Graphics2D g = (Graphics2D) graphics;
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.drawImage(background, 0, 0, null);

		updateButtons();
		for (Button b : buttonList) {
			b.draw(g);
		}
		drawScreen(g);

		Popup popup = currentPopup();
		if (popup != null) {
			popup.draw(g);
		}
	}

	private Popup currentPopup() {
		if (notice != null) {
			return notice;
		}
		PendingDecision d = game.peekDecision();
		if (d == null) {
			return null;
		}
		if (d != shownDecision) {
			shownDecision = d;
			PlayerColor color = d.getPlayer() == null ? null : d.getPlayer().getColor();
			String title = d.getPlayer() == null ? d.getTitle() : d.getPlayer().getName() + ": " + d.getTitle();
			decisionPopup = new Popup(title, d.getMessage(), d.getOptions(), color);
		}
		return decisionPopup;
	}

	protected void showNotice(String title, String message) {
		notice = Popup.message(title, message);
		repaint();
	}

	protected void showRules() {
		showNotice("How to Play", RULES);
	}

	public void mousePressed(MouseEvent e) {
		int x = e.getX();
		int y = e.getY();
		Popup popup = currentPopup();
		if (popup != null) {
			int choice = popup.clicked(x, y);
			if (choice >= 0) {
				if (popup == notice) {
					notice = null;
				} else {
					game.resolveDecision(choice);
				}
			}
		} else {
			updateButtons();
			clicked(x, y);
		}
		repaint();
	}

	public void mouseMoved(MouseEvent e) {
		boolean overButton = false;
		Popup popup = currentPopup();
		if (popup != null) {
			overButton = popup.isOverButton(e.getX(), e.getY());
		} else {
			for (Button b : buttonList) {
				if (b.wasClicked(e.getX(), e.getY())) {
					overButton = true;
				}
			}
		}
		setCursor(Cursor.getPredefinedCursor(overButton ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
	}

	public void mouseClicked(MouseEvent e) {
	}

	public void mouseReleased(MouseEvent e) {
	}

	public void mouseEntered(MouseEvent e) {
	}

	public void mouseExited(MouseEvent e) {
	}

	public void mouseDragged(MouseEvent e) {
	}
}
