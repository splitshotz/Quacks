package quacks;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class QuacksGame extends JFrame {
	static final int N = 4, LAST = 53;
	static final int[] VP = { 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 6, 6, 6, 7,
			7, 7, 8, 8, 8, 9, 9, 9, 10, 10, 10, 11, 11, 11, 12, 12, 12, 12, 13, 13, 13, 14, 14, 15 };
	static final int[] RUBIES = { 5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52 };
	static final int[] COINS = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 15, 16, 16, 17, 17, 18, 18, 19,
			19, 20, 20, 21, 21, 22, 22, 23, 23, 24, 24, 25, 25, 26, 26, 27, 27, 28, 28, 29, 29, 30, 30, 31, 31, 32, 32,
			33, 33, 35 };

	enum C {
		WHITE, ORANGE, GREEN, BLUE, RED, YELLOW, PURPLE, BLACK
	}

	static class Chip {
		C color;
		int value;

		Chip(C c, int v) {
			color = c;
			value = v;
		}

		C color() {
			return color;
		}

		int value() {
			return value;
		}

		public String toString() {
			return color + " " + value;
		}

		public boolean equals(Object other) {
			if (!(other instanceof Chip))
				return false;
			Chip c = (Chip) other;
			return color == c.color && value == c.value;
		}

		public int hashCode() {
			return color.hashCode() * 31 + value;
		}
	}

	static class Item {
		C color;
		int value, price;

		Item(C c, int v, int p) {
			color = c;
			value = v;
			price = p;
		}

		C color() {
			return color;
		}

		int value() {
			return value;
		}

		int price() {
			return price;
		}

		public String toString() {
			return color + " " + value + " - " + price + " coins";
		}
	}

	static class Card {
		String description;
		int effect;

		Card(String d, int e) {
			description = d;
			effect = e;
		}

		String description() {
			return description;
		}

		int effect() {
			return effect;
		}
	}

	static class P {
		String name;
		List<Chip> bag = new ArrayList<>(), left = new ArrayList<>(), laid = new ArrayList<>();
		List<Integer> spaces = new ArrayList<>();
		int score, rubies = 1, droplet, rats, position, white, coins, roundVP, purchases, lastPos, brewBonus,
				dieFace = -1;
		boolean firstWhiteReturned, turnRevealed;
		C bought = null;
		boolean exploded, done, flask = true, canShop = true;

		P(String n) {
			name = n;
			for (int i = 0; i < 4; i++)
				bag.add(new Chip(C.WHITE, 1));
			for (int i = 0; i < 2; i++)
				bag.add(new Chip(C.WHITE, 2));
			bag.add(new Chip(C.WHITE, 3));
			bag.add(new Chip(C.ORANGE, 1));
			bag.add(new Chip(C.GREEN, 1));
		}

		int count(C color) {
			int total = 0;
			for (Chip chip : laid) {
				if (chip.color() == color)
					total++;
			}
			return total;
		}

		int start() {
			return Math.min(LAST, droplet + rats);
		}

		int rewardSpace() {
			return Math.min(LAST, position + 1);
		}
	}

	final Random rng = new Random();
	final P[] ps = new P[N];
	int round = 1, active = 0, cardEffect = 0;
	boolean advancingBrew = false;

	static boolean isRuby(int space) {
		for (int r : RUBIES)
			if (r == space)
				return true;
		return false;
	}

	static int ratTails(int trailingScore, int leaderScore) {
		return Math.max(0, leaderScore / 2 - trailingScore / 2);
	}

	static final String[] DIE_FACES = { "+1 VP", "+1 VP", "+2 VP", "+1 droplet", "+1 ruby", "+1 pumpkin" };
	final CardLayout layout = new CardLayout();
	final JPanel cards = new JPanel(layout);
	final JTextField[] names = new JTextField[N];
	final JComboBox<Item> itemBox = new JComboBox<>();
	final JButton buyButton = new JButton("Buy ingredient");
	final List<Item> market = new ArrayList<>();
	final List<Card> deck = new ArrayList<>();
	Card event;
	List<P> finalOrder = new ArrayList<>();

	static Color color(C c) {
		if (c == C.WHITE)
			return Color.WHITE;
		if (c == C.ORANGE)
			return Color.ORANGE;
		if (c == C.GREEN)
			return new Color(86, 180, 89);
		if (c == C.BLUE)
			return new Color(77, 152, 235);
		if (c == C.RED)
			return new Color(214, 71, 81);
		if (c == C.YELLOW)
			return Color.YELLOW;
		if (c == C.PURPLE)
			return new Color(171, 99, 191);
		return Color.DARK_GRAY;
	}

	JButton button(String s, Runnable r) {
		JButton b = new JButton(s);
		b.addActionListener(e -> r.run());
		return b;
	}

	void show(String id) {
		layout.show(cards, id);
	}

	void message(String s) {
		JOptionPane.showMessageDialog(this, s);
	}

	int choose(String prompt, String... options) {
		return JOptionPane.showOptionDialog(this, prompt, "Make a choice", JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
	}

	void setupMarket() {
		market.clear();
		market.add(new Item(C.ORANGE, 1, 3));
		market.add(new Item(C.BLACK, 1, 10));
		C[] colors = { C.GREEN, C.BLUE, C.RED, C.YELLOW };
		int[][] allCosts = { { 4, 8, 14 }, { 5, 10, 20 }, { 7, 11, 17 }, { 8, 12, 18 } };
		int[] values = { 1, 2, 4 };
		for (int i = 0; i < colors.length; i++)
			for (int j = 0; j < 3; j++)
				market.add(new Item(colors[i], values[j], allCosts[i][j]));
		market.add(new Item(C.PURPLE, 1, 11));
	}

	void setupDeck() {
		deck.clear();
		deck.add(new Card("Each player rolls the bonus die", 0));
		deck.add(new Card("All droplets move forward one step", 2));
		deck.add(new Card("Choose black 1, a legal 2-chip, or three rubies", 7));
		deck.add(new Card("Take four points or discard a white 1", 8));
		deck.add(new Card("Rat tails are doubled this round", 9));
		deck.add(new Card("Ruby spaces award an extra ruby", 13));
		deck.add(new Card("Return your first white chip to your bag", 14));
		deck.add(new Card("Refill every flask after evaluation", 18));
		deck.add(new Card("The explosion threshold is nine this round", 19));
		Collections.shuffle(deck, rng);
	}

	static BufferedImage image(String name) {
		try {
			return ImageIO.read(QuacksGame.class.getResource("/images/" + name));
		} catch (Exception e) {
		}
		return null;
	}

	static int[] fit(JPanel panel, int width, int height) {
		double scale = Math.min(panel.getWidth() / (double) width, panel.getHeight() / (double) height);
		int w = (int) Math.round(width * scale), h = (int) Math.round(height * scale);
		return new int[] { (panel.getWidth() - w) / 2, (panel.getHeight() - h) / 2, w, h };
	}

	static Rectangle hitbox(int[] b, int imageW, int imageH, int x, int y, int w, int h) {
		return new Rectangle(b[0] + b[2] * x / imageW, b[1] + b[3] * y / imageH, Math.max(1, b[2] * w / imageW),
				Math.max(1, b[3] * h / imageH));
	}

	static void transparent(JPanel panel, JButton... buttons) {
		for (JButton b : buttons) {
			b.setOpaque(false);
			b.setContentAreaFilled(false);
			b.setBorderPainted(false);
			b.setFocusPainted(false);
			b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			panel.add(b);
		}
	}

	class ImageMenu extends JPanel {
		final BufferedImage picture = image("main-menu.png");
		final JButton play = button("", () -> QuacksGame.this.show("setup"));
		final JButton quit = button("", () -> dispose());

		ImageMenu() {
			setLayout(null);
			setBackground(Color.BLACK);
			transparent(this, play, quit);
		}

		public void doLayout() {
			int[] a = fit(this, 361, 202);
			play.setBounds(hitbox(a, 361, 202, 44, 161, 70, 37));
			quit.setBounds(hitbox(a, 361, 202, 247, 160, 75, 38));
		}

		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			int[] a = fit(this, 361, 202);
			g.drawImage(picture, a[0], a[1], a[2], a[3], null);
		}
	}

	class ImagePlayerSetup extends JPanel {
		final BufferedImage picture = image("player-setup.png");
		final JButton back = button("", () -> QuacksGame.this.show("menu")),
				start = button("", QuacksGame.this::newGame);

		ImagePlayerSetup() {
			setLayout(null);
			setBackground(Color.BLACK);
			for (int i = 0; i < N; i++) {
				names[i] = new JTextField("Player " + (i + 1));
				names[i].setBackground(Color.WHITE);
				names[i].setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
				add(names[i]);
			}
			transparent(this, back, start);
		}

		public void doLayout() {
			int[] a = fit(this, 1920, 1080);
			for (int i = 0; i < N; i++) {
				names[i].setBounds(hitbox(a, 1920, 1080, 446, 309 + i * 125, 678, 60));
				names[i].setFont(new Font("SansSerif", Font.BOLD, Math.max(12, a[2] * 29 / 1920)));
			}
			back.setBounds(hitbox(a, 1920, 1080, 255, 920, 370, 140));
			start.setBounds(hitbox(a, 1920, 1080, 1290, 920, 375, 140));
		}

		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			int[] a = fit(this, 1920, 1080);
			g.drawImage(picture, a[0], a[1], a[2], a[3], null);
			Rectangle cover = hitbox(a, 1920, 1080, 1150, 248, 460, 510);
			g.setColor(new Color(242, 205, 55));
			g.fillRect(cover.x, cover.y, cover.width, cover.height);
		}
	}

	class RoundStartImage extends JPanel {
		final BufferedImage picture = image("round-start.png");
		final JButton begin = button("", QuacksGame.this::beginBrewing);

		RoundStartImage() {
			setLayout(null);
			setBackground(new Color(77, 51, 32));
			transparent(this, begin);
		}

		public void doLayout() {
			begin.setBounds(hitbox(fit(this, 1920, 1080), 1920, 1080, 1157, 917, 729, 140));
		}

		void lines(Graphics2D g, String text, int x, int y, int width, int fontSize, int maxLines) {
			g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
			g.setColor(Color.BLACK);
			int line = 0;
			String row = "";
			for (String word : text.split(" ")) {
				String next = row.isEmpty() ? word : row + " " + word;
				if (g.getFontMetrics().stringWidth(next) > width && !row.isEmpty()) {
					g.drawString(row, x, y + line * (fontSize + 7));
					line++;
					row = word;
					if (line >= maxLines)
						return;
				} else
					row = next;
			}
			if (line < maxLines)
				g.drawString(row, x, y + line * (fontSize + 7));
		}

		static Point scorePosition(int score, int player) {
			if (score <= 0)
				return new Point(310 + (player % 2) * 70, 612 + (player / 2) * 68);
			int s = score % 50;
			if (s == 0)
				s = 50;
			if (s <= 11)
				return new Point(188, 755 - (s - 1) * 54);
			if (s <= 26)
				return new Point(236 + (s - 12) * 53, 210);
			if (s <= 37)
				return new Point(975, 256 + (s - 27) * 49);
			return new Point(926 - (s - 38) * 53, 751);
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fit(this, 1920, 1080);
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.drawImage(picture, 0, 0, 1920, 1080, null);
			g.setFont(new Font("SansSerif", Font.BOLD, 72));
			g.setColor(Color.BLACK);
			g.drawString("ROUND " + round, 42, 119);
			g.setColor(new Color(255, 243, 203));
			g.fillRoundRect(1200, 258, 647, 189, 18, 18);
			lines(g, event == null ? "" : event.description(), 1212, 335, 620, 28, 4);
			int leader = 0;
			for (P player : ps)
				if (player != null && player.score > leader)
					leader = player.score;
			Color[] colors = { Color.RED, new Color(0, 140, 255), Color.YELLOW, new Color(0, 220, 85) };
			int[] ratX = { 1640, 1300, 1300, 1640 }, ratY = { 745, 745, 835, 835 };
			int[] scoreX = { 140, 411, 680, 950 };
			for (int i = 0; i < N; i++) {
				if (ps[i] == null)
					continue;
				g.setColor(Color.BLACK);
				g.setFont(new Font("SansSerif", Font.BOLD, 36));
				g.drawString(ps[i].score == leader ? "LEADER" : "+" + ps[i].rats, ratX[i], ratY[i]);
				g.setFont(new Font("SansSerif", Font.BOLD, 46));
				g.drawString("" + ps[i].score, scoreX[i], 972);
			}
			for (int i = 0; i < N; i++) {
				if (ps[i] == null)
					continue;
				P pl = ps[i];
				int count = 0;
				int trackPos = pl.score <= 0 ? 0 : (pl.score % 50 == 0 ? 50 : pl.score % 50);
				for (int j = 0; j < i; j++) {
					if (ps[j] == null)
						continue;
					int otherPos = ps[j].score <= 0 ? 0 : (ps[j].score % 50 == 0 ? 50 : ps[j].score % 50);
					if (otherPos == trackPos)
						count++;
				}
				Point at = scorePosition(pl.score, i);
				int x = at.x + (pl.score <= 0 ? 0 : (count % 2) * 18 - 9) - 15;
				int y = at.y + (pl.score <= 0 ? 0 : (count / 2) * 18 - 9) - 15;
				g.setColor(colors[i]);
				g.fillOval(x, y, 31, 31);
				g.setColor(Color.BLACK);
				g.setStroke(new BasicStroke(3));
				g.drawOval(x, y, 31, 31);
				g.setFont(new Font("SansSerif", Font.BOLD, 15));
				g.drawString("" + (i + 1), x + 10, y + 21);
			}
			g.dispose();
		}
	}

	class BrewingImage extends JPanel {
		final BufferedImage picture = image("brewing-screen.png");
		final JButton[] drawB = new JButton[N], stopB = new JButton[N], flaskB = new JButton[N];

		static final int[][] POT1_SPACES = { { 242, 336 }, { 289, 353 }, { 326, 324 }, { 302, 283 }, { 250, 278 },
				{ 198, 291 }, { 168, 322 }, { 184, 360 }, { 225, 390 }, { 277, 397 }, { 329, 397 }, { 370, 370 },
				{ 385, 326 }, { 372, 280 }, { 346, 241 }, { 296, 220 }, { 242, 220 }, { 193, 235 }, { 158, 265 },
				{ 123, 295 }, { 115, 339 }, { 130, 380 }, { 164, 415 }, { 214, 436 }, { 261, 460 }, { 311, 460 },
				{ 359, 445 }, { 398, 416 }, { 420, 378 }, { 435, 328 }, { 428, 282 }, { 408, 234 }, { 368, 196 },
				{ 322, 178 }, { 274, 173 }, { 221, 177 }, { 172, 193 }, { 126, 215 }, { 92, 247 }, { 70, 285 },
				{ 61, 327 }, { 70, 373 }, { 88, 415 }, { 120, 451 }, { 156, 477 }, { 208, 493 }, { 260, 503 },
				{ 311, 501 }, { 359, 485 }, { 402, 468 }, { 434, 428 }, { 464, 390 }, { 480, 342 }, { 476, 271 } };
		static final int[] POT_OFF_X = { 0, 960, 0, 960 }, POT_OFF_Y = { 0, 0, 482, 482 };
		static final int[] QUAD_X = { 544, 1503, 544, 1503 }, QUAD_Y = { 135, 135, 619, 619 };

		BrewingImage() {
			setLayout(null);
			setBackground(new Color(120, 82, 52));
			for (int i = 0; i < N; i++) {
				int idx = i;
				drawB[i] = button("", () -> drawFor(idx));
				stopB[i] = button("", () -> stopFor(idx));
				flaskB[i] = button("", () -> flaskFor(idx));
				transparent(this, drawB[i], stopB[i], flaskB[i]);
			}
		}

		public void doLayout() {
			int[] b = fit(this, 1920, 1080);
			for (int i = 0; i < N; i++) {
				drawB[i].setBounds(hitbox(b, 1920, 1080, QUAD_X[i], QUAD_Y[i] + 277, 392, 82));
				stopB[i].setBounds(hitbox(b, 1920, 1080, QUAD_X[i], QUAD_Y[i] + 372, 191, 70));
				flaskB[i].setBounds(hitbox(b, 1920, 1080, QUAD_X[i] + 207, QUAD_Y[i] + 373, 186, 68));
			}
		}

		Point spacePoint(int i, int space) {
			int s = Math.max(0, Math.min(space, POT1_SPACES.length - 1));
			return new Point(POT1_SPACES[s][0] + POT_OFF_X[i], POT1_SPACES[s][1] + POT_OFF_Y[i]);
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fit(this, 1920, 1080);
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.drawImage(picture, 0, 0, 1920, 1080, null);

			g.setColor(new Color(255, 243, 203, 230));
			g.fillRoundRect(32, 24, 520, 62, 18, 18);
			g.setColor(Color.BLACK);
			g.setStroke(new BasicStroke(3));
			g.drawRoundRect(32, 24, 520, 62, 18, 18);
			g.setFont(new Font("SansSerif", Font.BOLD, 30));
			g.drawString("ROUND " + round + " / 9" + (round == 9 ? " (1 DRAW EACH)" : ""), 52, 65);

			int threshold = cardEffect == 19 ? 9 : 7;
			for (int i = 0; i < N; i++) {
				P p = ps[i];
				if (p == null)
					continue;
				int qx = QUAD_X[i], qy = QUAD_Y[i];

				g.setColor(Color.WHITE);
				String title = p.name.toUpperCase();
				int fontSize = 34;
				g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
				while (fontSize > 18 && g.getFontMetrics().stringWidth(title) > 310) {
					fontSize -= 2;
					g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
				}
				g.drawString(title, qx + 74, qy + 46);

				g.setColor(Color.BLACK);
				g.setFont(new Font("SansSerif", Font.BOLD, 34));
				g.drawString("" + p.rubies, qx + 76, qy + 132);
				g.setFont(new Font("SansSerif", Font.BOLD, 26));
				g.drawString(p.flask ? "FULL" : "EMPTY", qx + 76, qy + 214);
				g.setFont(new Font("SansSerif", Font.BOLD, 36));
				g.drawString(p.white + "/" + threshold, qx + 266, qy + 168);
				g.setFont(new Font("SansSerif", Font.BOLD, 30));
				g.drawString("" + p.left.size(), qx + 345, qy + 250);

				Point dropPt = spacePoint(i, Math.min(LAST, p.droplet));
				g.setColor(new Color(35, 113, 222));
				g.fillOval(dropPt.x - 16, dropPt.y - 16, 32, 32);
				g.setColor(Color.BLACK);
				g.setStroke(new BasicStroke(2.5f));
				g.drawOval(dropPt.x - 16, dropPt.y - 16, 32, 32);
				if (p.rats > 0) {
					Point ratPt = spacePoint(i, p.start());
					g.setColor(new Color(145, 55, 175));
					g.fillOval(ratPt.x - 12, ratPt.y - 12, 24, 24);
					g.setColor(Color.BLACK);
					g.drawOval(ratPt.x - 12, ratPt.y - 12, 24, 24);
				}

				for (int j = 0; j < p.spaces.size(); j++) {
					int s = p.spaces.get(j);
					int n = 0;
					for (int k = 0; k < j; k++)
						if (p.spaces.get(k) == s)
							n++;
					Point pt = spacePoint(i, s);
					int dx = n == 0 ? 0 : ((n % 3) - 1) * 6;
					int dy = n == 0 ? 0 : ((n / 3) - 1) * 6;
					Chip chip = p.laid.get(j);
					g.setColor(color(chip.color()));
					g.fillOval(pt.x - 16 + dx, pt.y - 16 + dy, 32, 32);
					g.setColor(Color.BLACK);
					g.drawOval(pt.x - 16 + dx, pt.y - 16 + dy, 32, 32);
					g.setFont(new Font("SansSerif", Font.BOLD, 17));
					String v = "" + chip.value();
					g.drawString(v, pt.x - g.getFontMetrics().stringWidth(v) / 2 + dx, pt.y + 6 + dy);
				}
			}
			g.dispose();
		}
	}

	class FinalResultsImage extends JPanel {
		final BufferedImage picture = image("final-results.png");
		final JButton playAgain = button("", QuacksGame.this::newGame),
				menu = button("", () -> QuacksGame.this.show("menu")), quit = button("", QuacksGame.this::dispose);
		final Color[] colors = { new Color(246, 48, 48), new Color(0, 144, 255), new Color(255, 218, 35),
				new Color(0, 231, 109) };

		FinalResultsImage() {
			setLayout(null);
			setBackground(Color.BLACK);
			transparent(this, playAgain, menu, quit);
		}

		int indexOf(P p) {
			for (int i = 0; i < N; i++)
				if (ps[i] == p)
					return i;
			return 0;
		}

		void disc(Graphics2D g, int x, int y, int d, Color col) {
			g.setColor(col);
			g.fillOval(x - d / 2, y - d / 2, d, d);
			g.setColor(Color.BLACK);
			g.setStroke(new BasicStroke(5));
			g.drawOval(x - d / 2, y - d / 2, d, d);
		}

		public void doLayout() {
			int[] b = fit(this, 1920, 1080);
			playAgain.setBounds(hitbox(b, 1920, 1080, 1178, 369, 485, 336));
			menu.setBounds(hitbox(b, 1920, 1080, 1178, 734, 485, 151));
			quit.setBounds(hitbox(b, 1920, 1080, 1178, 897, 485, 148));
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fit(this, 1920, 1080);
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.drawImage(picture, 0, 0, 1920, 1080, null);
			if (finalOrder.isEmpty()) {
				g.dispose();
				return;
			}
			P winner = finalOrder.get(0);
			disc(g, 375, 192, 145, colors[indexOf(winner)]);
			String title = winner.name.toUpperCase() + " WINS!";
			int font = 130;
			g.setColor(Color.BLACK);
			do {
				g.setFont(new Font("SansSerif", Font.BOLD, font));
				font -= 4;
			} while (font > 45 && g.getFontMetrics().stringWidth(title) > 1110);
			g.drawString(title, 480, 245);
			int[] rowY = { 492, 658, 820, 986 };
			for (int rank = 0; rank < Math.min(4, finalOrder.size()); rank++) {
				P p = finalOrder.get(rank);
				int y = rowY[rank];
				g.setColor(Color.BLACK);
				g.setFont(new Font("SansSerif", Font.BOLD, 87));
				g.drawString("" + (rank + 1), 288, y);
				disc(g, 424, y - 25, 98, colors[indexOf(p)]);
				String name = p.name.toUpperCase();
				int nameFont = 42;
				do {
					g.setFont(new Font("SansSerif", Font.BOLD, nameFont));
					nameFont -= 2;
				} while (nameFont > 22 && g.getFontMetrics().stringWidth(name) > 390);
				g.drawString(name, 505, y - 30);
				g.setFont(new Font("SansSerif", Font.BOLD, 30));
				g.drawString("LAST POT: SPACE " + p.position, 505, y + 15);
				String score = "" + p.score;
				g.setFont(new Font("SansSerif", Font.BOLD, 94));
				g.drawString(score, 1115 - g.getFontMetrics().stringWidth(score), y + 8);
			}
			g.dispose();
		}
	}

	class EvaluationImage extends JPanel {
		final BufferedImage picture = image("evaluation-background.png");
		final JButton next = button("", () -> {
			if (round == 9) {
				for (P p : ps) {
					p.score += p.coins / 5;
					p.coins %= 5;
					p.score += p.rubies / 2;
					p.rubies %= 2;
				}
				gameOver();
			} else {
				active = 0;
				shop();
			}
		});

		EvaluationImage() {
			setLayout(null);
			setBackground(new Color(143, 99, 65));
			transparent(this, next);
		}

		public void doLayout() {
			next.setBounds(hitbox(fit(this, 1920, 1080), 1920, 1080, 700, 972, 520, 107));
		}

		void text(Graphics2D g, String value, int x, int y, int size) {
			g.setFont(new Font("SansSerif", Font.BOLD, size));
			g.setColor(new Color(24, 16, 12));
			g.drawString(value, x, y);
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fit(this, 1920, 1080);
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.drawImage(picture, 0, 0, 1920, 1080, null);
			text(g, "ROUND " + round + " RESULTS", 85, 140, 82);
			Color[] colors = { new Color(240, 50, 50), new Color(0, 145, 255), new Color(255, 212, 0),
					new Color(0, 221, 105) };
			for (int i = 0; i < N; i++) {
				P p = ps[i];
				if (p == null)
					continue;
				int x = 85 + i * 460;
				g.setColor(new Color(236, 204, 67));
				g.fillRoundRect(x - 24, 214, 390, 530, 22, 22);
				g.setColor(Color.BLACK);
				g.setStroke(new BasicStroke(5));
				g.drawRoundRect(x - 24, 214, 390, 530, 22, 22);
				g.setColor(colors[i]);
				g.fillOval(x, 235, 56, 56);
				g.setColor(Color.BLACK);
				g.drawOval(x, 235, 56, 56);
				String name = p.name.length() > 17 ? p.name.substring(0, 16) + "..." : p.name;
				text(g, name.toUpperCase(), x + 72, 280, 38);
				text(g, p.exploded ? "EXPLODED" : "SAFE", x, 362, 37);
				text(g, "SPACE  " + p.rewardSpace(), x, 420, 33);
				text(g, "+" + p.roundVP + " POINTS", x, 477, 38);
				text(g, p.coins + " COINS", x, 535, 35);
				text(g, p.rubies + " RUBIES", x, 593, 35);
				text(g, "TOTAL  " + p.score, x, 661, 40);
				if (p.dieFace >= 0)
					text(g, "DIE  " + DIE_FACES[p.dieFace], x, 710, 23);
			}
			text(g, "INGREDIENT BOOKS", 88, 794, 37);
			String available = "ORANGE   BLACK   BLUE   RED   GREEN" + (round >= 2 ? "   YELLOW" : "")
					+ (round >= 3 ? "   PURPLE" : "");
			text(g, available, 88, 839, 29);
			text(g, "BONUS DIE  (6 FACES)", 88, 908, 34);
			text(g, "+1 VP     +1 VP     +2 VP     +1 DROPLET     +1 RUBY     +1 PUMPKIN", 88, 946, 27);
			g.setColor(new Color(13, 239, 86));
			g.fillRoundRect(680, 968, 570, 90, 45, 45);
			g.setColor(Color.BLACK);
			g.drawRoundRect(680, 968, 570, 90, 45, 45);
			text(g, round == 9 ? "FINAL RESULTS" : "GO TO SHOP", round == 9 ? 735 : 802, 1030, 49);
			g.dispose();
		}
	}

	class ShopImage extends JPanel {
		final BufferedImage picture = image("evaluation-background.png");
		final JButton dropletButton = button("", () -> spendRuby(false)),
				refillButton = button("", () -> spendRuby(true)), finishButton = button("", QuacksGame.this::nextShop);

		ShopImage() {
			setLayout(null);
			setBackground(new Color(143, 99, 65));
			itemBox.setFont(new Font("SansSerif", Font.BOLD, 25));
			add(itemBox);
			buyButton.setText("");
			transparent(this, buyButton, dropletButton, refillButton, finishButton);
		}

		public void doLayout() {
			int[] b = fit(this, 1920, 1080);
			itemBox.setBounds(hitbox(b, 1920, 1080, 1090, 590, 660, 70));
			buyButton.setBounds(hitbox(b, 1920, 1080, 1090, 684, 660, 110));
			dropletButton.setBounds(hitbox(b, 1920, 1080, 88, 874, 388, 104));
			refillButton.setBounds(hitbox(b, 1920, 1080, 516, 874, 388, 104));
			finishButton.setBounds(hitbox(b, 1920, 1080, 1025, 875, 725, 130));
		}

		void label(Graphics2D g, String value, int x, int y, int size) {
			g.setColor(new Color(24, 16, 12));
			g.setFont(new Font("SansSerif", Font.BOLD, size));
			g.drawString(value, x, y);
		}

		void card(Graphics2D g, int x, int y, int w, int h) {
			g.setColor(new Color(236, 204, 67));
			g.fillRoundRect(x, y, w, h, 24, 24);
			g.setColor(Color.BLACK);
			g.setStroke(new BasicStroke(5));
			g.drawRoundRect(x, y, w, h, 24, 24);
		}

		void pill(Graphics2D g, int x, int y, int w, int h, Color c, String title, int fontSize) {
			g.setColor(c);
			g.fillRoundRect(x, y, w, h, 60, 60);
			g.setColor(Color.BLACK);
			g.setStroke(new BasicStroke(5));
			g.drawRoundRect(x, y, w, h, 60, 60);
			g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
			g.drawString(title, x + (w - g.getFontMetrics().stringWidth(title)) / 2,
					y + (h + g.getFontMetrics().getAscent()) / 2 - 10);
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fit(this, 1920, 1080);
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.drawImage(picture, 0, 0, 1920, 1080, null);
			label(g, "ROUND " + round + "  SHOP", 85, 137, 83);
			Color[] colors = { new Color(240, 50, 50), new Color(0, 145, 255), new Color(255, 212, 0),
					new Color(0, 221, 105) };
			for (int i = 0; i < N; i++) {
				P p = ps[i];
				if (p == null)
					continue;
				int x = 85 + i * 460;
				card(g, x - 24, 210, 390, 265);
				g.setColor(colors[i]);
				g.fillOval(x, 237, 54, 54);
				g.setColor(Color.BLACK);
				g.drawOval(x, 237, 54, 54);
				String name = p.name.toUpperCase();
				if (name.length() > 12)
					name = name.substring(0, 12);
				label(g, name, x + 68, 278, 32);
				label(g, p.coins + " COINS", x, 347, 35);
				label(g, p.rubies + " RUBIES", x, 402, 34);
				if (i == active)
					label(g, "SHOPPING", x, 455, 31);
			}
			if (ps[active] != null) {
				P p = ps[active];
				card(g, 61, 511, 920, 327);
				label(g, "PLAYER " + (active + 1) + "  BAG", 90, 575, 44);
				label(g, "PURCHASES  " + p.purchases + " / 2", 90, 628, 34);
				label(g, "DROPLET  " + p.droplet + "     FLASK  " + (p.flask ? "FULL" : "EMPTY"), 90, 683, 30);

				List<String> keys = new ArrayList<>();
				List<Integer> counts = new ArrayList<>();
				for (Chip c : p.bag) {
					int idx = keys.indexOf(c.toString());
					if (idx < 0) {
						keys.add(c.toString());
						counts.add(1);
					} else
						counts.set(idx, counts.get(idx) + 1);
				}
				int line = 0;
				String lineText = "";
				for (int i = 0; i < keys.size(); i++) {
					String token = keys.get(i) + " x" + counts.get(i) + "    ";
					if (lineText.length() + token.length() > 43) {
						label(g, lineText, 90, 734 + line * 34, 24);
						line++;
						lineText = "";
					}
					if (line > 2)
						break;
					lineText += token;
				}
				if (line <= 2)
					label(g, lineText, 90, 734 + line * 34, 24);

				card(g, 1010, 511, 812, 327);
				label(g, "INGREDIENTS", 1052, 568, 44);
				Item selected = (Item) itemBox.getSelectedItem();
				if (selected != null)
					label(g, "COST  " + selected.price() + " COINS", 1052, 822, 31);
				pill(g, 1090, 684, 660, 110, buyButton.isEnabled() ? new Color(13, 239, 86) : new Color(166, 168, 166),
						"BUY INGREDIENT", 43);
				pill(g, 88, 874, 388, 104, new Color(126, 188, 229), "MOVE DROPLET", 33);
				pill(g, 516, 874, 388, 104, new Color(126, 188, 229), "REFILL FLASK", 35);
				pill(g, 1025, 875, 725, 130, new Color(13, 239, 86), "FINISH SHOPPING", 53);
			}
			g.dispose();
		}
	}

	final ShopImage shopScreen = new ShopImage();
	final BrewingImage brewingScreen = new BrewingImage();

	QuacksGame() {
		super("Quacks of Quedlinburg");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setupMarket();
		cards.setPreferredSize(new Dimension(1280, 720));
		cards.add(new ImageMenu(), "menu");
		cards.add(new ImagePlayerSetup(), "setup");
		cards.add(new RoundStartImage(), "round");
		cards.add(brewingScreen, "brew");
		cards.add(new EvaluationImage(), "evaluation");
		itemBox.addActionListener(e -> shopRefresh());
		buyButton.addActionListener(e -> buy());
		cards.add(shopScreen, "shop");
		cards.add(new FinalResultsImage(), "end");
		add(cards);
		pack();
		setResizable(false);
		setLocationRelativeTo(null);
		show("menu");
	}

	void beginBrewing() {
		applyStartCard();
		for (P p : ps) {
			p.position = p.start();
			p.lastPos = p.position;
			p.left.clear();
			p.left.addAll(p.bag);
			Collections.shuffle(p.left, rng);
		}
		active = 0;
		advancingBrew = false;
		brew();
	}

	void newGame() {
		for (int i = 0; i < N; i++) {
			String n = names[i].getText().trim();
			ps[i] = new P(n.isEmpty() ? "Player " + (i + 1) : n);
		}
		round = 1;
		setupDeck();
		startRound();
	}

	void startRound() {
		if (round == 6)
			for (P p : ps)
				p.bag.add(new Chip(C.WHITE, 1));
		if (deck.isEmpty())
			setupDeck();
		event = deck.remove(0);
		cardEffect = event.effect();
		int best = 0;
		for (P player : ps)
			if (player.score > best)
				best = player.score;
		for (P p : ps) {
			p.rats = round == 1 ? 0 : ratTails(p.score, best) * (cardEffect == 9 ? 2 : 1);
			p.position = p.start();
			p.lastPos = p.position;
			p.white = 0;
			p.coins = 0;
			p.roundVP = 0;
			p.purchases = 0;
			p.bought = null;
			p.exploded = false;
			p.done = false;
			p.canShop = true;
			p.dieFace = -1;
			p.brewBonus = 0;
			p.firstWhiteReturned = false;
			p.turnRevealed = false;
			p.left.clear();
			p.left.addAll(p.bag);
			p.laid.clear();
			p.spaces.clear();
			Collections.shuffle(p.left, rng);
		}
		show("round");
	}

	void give(P p, C color, int value) {
		if ((color == C.YELLOW && round < 2) || (color == C.PURPLE && round < 3))
			return;
		p.bag.add(new Chip(color, value));
	}

	C pickColor(String prompt, boolean allowPurple) {
		C[] choices = allowPurple ? new C[] { C.GREEN, C.BLUE, C.RED, C.YELLOW, C.PURPLE }
				: new C[] { C.GREEN, C.BLUE, C.RED, C.YELLOW };
		List<C> legal = new ArrayList<>();
		for (C c : choices)
			if (c != C.YELLOW || round >= 2)
				legal.add(c);
		String[] labels = new String[legal.size()];
		for (int j = 0; j < legal.size(); j++)
			labels[j] = legal.get(j).name();
		return legal.get(Math.max(0, choose(prompt, labels)));
	}

	void applyStartCard() {
		for (P p : ps) {
			if (cardEffect == 0)
				bonusDie(p);
			else if (cardEffect == 2)
				p.droplet++;
			else if (cardEffect == 7) {
				int choice = choose(p.name + ": choose reward", "Black 1", "Any 2-chip", "3 rubies");
				if (choice == 0)
					give(p, C.BLACK, 1);
				else if (choice == 1)
					give(p, pickColor(p.name + ": choose ingredient value 2", false), 2);
				else
					p.rubies += 3;
			} else if (cardEffect == 8) {
				if (choose(p.name + ": choose reward", "4 points", "Remove white 1") == 0
						|| !p.bag.remove(new Chip(C.WHITE, 1)))
					p.score += 4;
			}
		}
	}

	boolean allBrewersDone() {
		for (P p : ps)
			if (p != null && !p.done)
				return false;
		return true;
	}

	void brew() {
		show("brew");
		for (int i = 0; i < N; i++) {
			P p = ps[i];
			if (p == null)
				continue;
			boolean locked = (round == 9 && p.turnRevealed);
			brewingScreen.drawB[i].setEnabled(!advancingBrew && !p.done && !locked);
			brewingScreen.stopB[i].setEnabled(!advancingBrew && !p.done);
			brewingScreen.flaskB[i].setEnabled(!advancingBrew && p.flask && !p.done && !p.exploded && !p.laid.isEmpty()
					&& p.laid.get(p.laid.size() - 1).color() == C.WHITE);
		}
		brewingScreen.repaint();
	}

	void checkRoundAdvance() {
		if (!advancingBrew && allBrewersDone()) {
			advancingBrew = true;
			brew();
			javax.swing.Timer pause = new javax.swing.Timer(700, e -> {
				advancingBrew = false;
				evaluate();
			});
			pause.setRepeats(false);
			pause.start();
		} else
			brew();
	}

	void drawFor(int idx) {
		if (advancingBrew)
			return;
		P p = ps[idx];
		if (p == null || p.done)
			return;
		if (round == 9 && p.turnRevealed) {
			message(p.name + " already drew this wave. Wait for other active players.");
			return;
		}
		if (p.left.isEmpty()) {
			stopFor(idx);
			return;
		}
		place(p, p.left.remove(rng.nextInt(p.left.size())));
		if (p.exploded || p.position >= LAST || p.left.isEmpty())
			p.done = true;
		if (round == 9) {
			p.turnRevealed = true;
			checkRound9Wave();
		}
		checkRoundAdvance();
	}

	void stopFor(int idx) {
		if (advancingBrew)
			return;
		P p = ps[idx];
		if (p == null || p.done)
			return;
		p.done = true;
		if (round == 9)
			checkRound9Wave();
		checkRoundAdvance();
	}

	void flaskFor(int idx) {
		if (advancingBrew)
			return;
		P p = ps[idx];
		if (p == null || !p.flask || p.done || p.laid.isEmpty() || p.exploded) {
			message("Flask unavailable.");
			return;
		}
		Chip c = p.laid.get(p.laid.size() - 1);
		if (c.color() != C.WHITE) {
			message("Only the last white chip can be returned.");
			return;
		}
		p.left.add(c);
		p.laid.remove(p.laid.size() - 1);
		p.spaces.remove(p.spaces.size() - 1);
		p.white -= c.value();
		p.position = p.spaces.isEmpty() ? p.start() : p.spaces.get(p.spaces.size() - 1);
		p.flask = false;
		if (round == 9)
			p.turnRevealed = false;
		brew();
	}

	void checkRound9Wave() {
		for (P p : ps)
			if (p != null && !p.done && !p.turnRevealed)
				return;
		for (P p : ps)
			if (p != null && !p.done)
				p.turnRevealed = false;
	}

	void place(P p, Chip c) {
		int move = c.value();
		if (c.color() == C.WHITE && c.value() == 1 && p.count(C.RED) > 0)
			move++;
		if (c.color() == C.YELLOW && p.count(C.YELLOW) < 3)
			move += p.count(C.YELLOW) + 1;
		p.lastPos = p.position;
		p.position = Math.min(LAST, p.position + move);
		p.laid.add(c);
		p.spaces.add(p.position);
		if (c.color() == C.WHITE) {
			p.white += c.value();
			if (cardEffect == 14 && !p.firstWhiteReturned) {
				p.firstWhiteReturned = true;
				p.left.add(c);
				p.laid.remove(p.laid.size() - 1);
				p.spaces.remove(p.spaces.size() - 1);
				p.white -= c.value();
				p.position = p.spaces.isEmpty() ? p.start() : p.spaces.get(p.spaces.size() - 1);
			}
		}
		if (c.color() == C.BLUE && isRuby(p.position)) {
			p.score += c.value();
			p.brewBonus += c.value();
		}
		if (p.white > (cardEffect == 19 ? 9 : 7))
			p.exploded = true;
	}

	void bonusDie(P p) {
		int die = rng.nextInt(6);
		p.dieFace = die;
		if (die == 0 || die == 1)
			p.score++;
		else if (die == 2)
			p.score += 2;
		else if (die == 3)
			p.droplet++;
		else if (die == 4)
			p.rubies++;
		else
			p.bag.add(new Chip(C.ORANGE, 1));
		message(p.name + " rolls the bonus die: " + DIE_FACES[die]);
	}

	void evaluate() {
		int farthest = -1;
		for (P player : ps)
			if (!player.exploded && player.rewardSpace() > farthest)
				farthest = player.rewardSpace();
		for (P p : ps)
			if (!p.exploded && p.rewardSpace() == farthest)
				bonusDie(p);
		for (int i = 0; i < N; i++) {
			P p = ps[i];
			for (int j = Math.max(0, p.laid.size() - 2); j < p.laid.size(); j++)
				if (p.laid.get(j).color() == C.GREEN && p.rubies > 0
						&& choose(p.name + ": spend one ruby for a droplet move?", "Yes", "No") == 0) {
					p.rubies--;
					p.droplet++;
				}
			purpleUpgrade(p);
			int black = p.count(C.BLACK), left = ps[(i + 3) % 4].count(C.BLACK), right = ps[(i + 1) % 4].count(C.BLACK);
			if (black > left || black > right) {
				p.droplet++;
				if (black > left && black > right)
					p.rubies++;
			}
			if (isRuby(p.rewardSpace()))
				p.rubies += cardEffect == 13 ? 2 : 1;
			if (cardEffect == 18)
				p.flask = true;
			p.roundVP = VP[p.rewardSpace()];
			p.coins = COINS[p.rewardSpace()];
			if (p.exploded) {
				if (choose(p.name + " exploded at space " + p.rewardSpace() + ". Choose:",
						"Take " + p.roundVP + " points", "Take " + p.coins + " shopping coins") != 1) {
					p.score += p.roundVP;
					p.coins = 0;
					p.canShop = false;
				} else
					p.roundVP = 0;
			} else
				p.score += p.roundVP;
		}
		show("evaluation");
	}

	void purpleUpgrade(P p) {
		int count = p.count(C.PURPLE);
		if (count == 0)
			return;
		int[] levels = count >= 3 ? new int[] { 1, 2, 3 } : count == 2 ? new int[] { 1, 2 } : new int[] { 1 };
		List<Chip> eligible = new ArrayList<>();
		for (Chip c : p.laid)
			if (c.color() != C.WHITE && c.color() != C.ORANGE && c.color() != C.BLACK && c.color() != C.PURPLE
					&& c.value() <= 2)
				eligible.add(c);
		if (eligible.isEmpty())
			return;
		List<String> labels = new ArrayList<>();
		List<Chip> olds = new ArrayList<>();
		List<Integer> news = new ArrayList<>();
		for (int level : levels)
			for (Chip c : eligible) {
				int want = level == 1 ? 2 : 4;
				if ((level == 1 && c.value() == 1) || (level == 2 && c.value() == 2)
						|| (level == 3 && c.value() == 1)) {
					labels.add(c + " to " + c.color() + " " + want);
					olds.add(c);
					news.add(want);
				}
			}
		labels.add("Skip upgrade");
		int idx = choose(p.name + ": purple recipe upgrade", labels.toArray(new String[0]));
		if (idx >= 0 && idx < olds.size() && p.bag.remove(olds.get(idx)))
			give(p, olds.get(idx).color(), news.get(idx));
	}

	void shop() {
		itemBox.removeAllItems();
		for (Item x : market)
			if ((x.color() != C.YELLOW || round >= 2) && (x.color() != C.PURPLE || round >= 3))
				itemBox.addItem(x);
		shopRefresh();
		show("shop");
	}

	void shopRefresh() {
		if (ps[active] == null)
			return;
		P p = ps[active];
		Item x = (Item) itemBox.getSelectedItem();
		buyButton
				.setEnabled(p.canShop && x != null && p.purchases < 2 && p.bought != x.color() && p.coins >= x.price());
		shopScreen.repaint();
	}

	void buy() {
		P p = ps[active];
		Item x = (Item) itemBox.getSelectedItem();
		if (x == null || p.purchases >= 2 || !p.canShop || x.color() == p.bought || p.coins < x.price())
			return;
		p.coins -= x.price();
		p.bag.add(new Chip(x.color(), x.value()));
		p.bought = x.color();
		p.purchases++;
		shopRefresh();
	}

	void spendRuby(boolean refill) {
		P p = ps[active];
		if (p.rubies < 2 || (refill && p.flask)) {
			message("Not enough rubies or flask already full.");
			return;
		}
		p.rubies -= 2;
		if (refill)
			p.flask = true;
		else
			p.droplet++;
		shopRefresh();
	}

	void nextShop() {
		P p = ps[active];
		if (round == 9) {
			p.score += p.coins / 5;
			p.coins %= 5;
			p.score += p.rubies / 2;
			p.rubies %= 2;
		}
		if (active < 3) {
			active++;
			shop();
		} else if (round < 9) {
			round++;
			startRound();
		} else
			gameOver();
	}

	void gameOver() {
		List<P> order = new ArrayList<>(Arrays.asList(ps));
		for (int i = 0; i < order.size(); i++) {
			int best = i;
			for (int j = i + 1; j < order.size(); j++) {
				P a = order.get(j), b = order.get(best);
				if (a.score > b.score || (a.score == b.score && a.position > b.position))
					best = j;
			}
			P temp = order.get(i);
			order.set(i, order.get(best));
			order.set(best, temp);
		}
		finalOrder = order;
		show("end");
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new QuacksGame().setVisible(true));
	}
}