package quacks;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class QuacksGame extends JFrame {
	static final int N = 4, LAST = 33;
	static final int[] VP = { 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 6, 6, 7, 8, 9,
			10, 11, 12, 15 };
	static final Set<Integer> RUBY = new HashSet<>(Arrays.asList(5, 9, 13, 16, 20, 24, 28, 32));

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
			bag.addAll(Arrays.asList(new Chip(C.WHITE, 3), new Chip(C.ORANGE, 1), new Chip(C.GREEN, 1)));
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
		for (C c : new C[] { C.GREEN, C.BLUE, C.RED, C.YELLOW }) {
			int[] costs = { 8, 12, 18 };
			if (c == C.GREEN)
				costs = new int[] { 4, 8, 14 };
			else if (c == C.BLUE)
				costs = new int[] { 5, 10, 20 };
			else if (c == C.RED)
				costs = new int[] { 7, 11, 17 };
			for (int j = 0; j < 3; j++)
				market.add(new Item(c, new int[] { 1, 2, 4 }[j], costs[j]));
		}
		market.add(new Item(C.PURPLE, 1, 11));
	}

	void setupDeck() {
		deck.clear();
		deck.addAll(Arrays.asList(new Card("Each player rolls the bonus die", 0),
				new Card("All droplets move forward one step", 2),
				new Card("Choose black 1, a legal 2-chip, or three rubies", 7),
				new Card("Take four points or discard a white 1", 8), new Card("Rat tails are doubled this round", 9),
				new Card("Ruby spaces award an extra ruby", 13),
				new Card("Return your first white chip to your bag", 14),
				new Card("Refill every flask after evaluation", 18),
				new Card("The explosion threshold is nine this round", 19)));
		Collections.shuffle(deck, rng);
	}

	static BufferedImage image(String name) {
		try {
			return ImageIO.read(new File("src/assets/" + name));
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
		final BufferedImage picture;
		final JButton play = button("", () -> QuacksGame.this.show("setup"));
		final JButton quit = button("", () -> dispose());

		ImageMenu() {
			setLayout(null);
			setBackground(Color.BLACK);
			picture = image("main-menu.png");
			transparent(this, play, quit);
		}

		int[] imageBounds() {
			return fit(this, 361, 202);
		}

		public void doLayout() {
			int[] a = imageBounds();
			play.setBounds(a[0] + a[2] * 44 / 361, a[1] + a[3] * 161 / 202, a[2] * 70 / 361, a[3] * 37 / 202);
			quit.setBounds(a[0] + a[2] * 247 / 361, a[1] + a[3] * 160 / 202, a[2] * 75 / 361, a[3] * 38 / 202);
		}

		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			int[] a = imageBounds();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.drawImage(picture, a[0], a[1], a[2], a[3], null);
			g2.dispose();
		}
	}

	class ImagePlayerSetup extends JPanel {
		final BufferedImage picture;
		final JButton back = button("", () -> QuacksGame.this.show("menu")),
				start = button("", QuacksGame.this::newGame);

		ImagePlayerSetup() {
			setLayout(null);
			setBackground(Color.BLACK);
			picture = image("player-setup.png");
			for (int i = 0; i < N; i++) {
				names[i] = new JTextField("Player " + (i + 1));
				names[i].setFont(new Font("SansSerif", Font.BOLD, 28));
				names[i].setBackground(Color.WHITE);
				names[i].setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
				add(names[i]);
			}
			transparent(this, back, start);
		}

		int[] setupImageBounds() {
			return fit(this, 1920, 1080);
		}

		Rectangle imageRect(int x, int y, int w, int h) {
			return hitbox(setupImageBounds(), 1920, 1080, x, y, w, h);
		}

		public void doLayout() {
			for (int i = 0; i < N; i++) {
				names[i].setBounds(imageRect(446, 309 + i * 125, 678, 60));
				float size = Math.max(12f, setupImageBounds()[2] * 29f / 1920f);
				names[i].setFont(names[i].getFont().deriveFont(size));
			}
			back.setBounds(imageRect(255, 920, 370, 140));
			start.setBounds(imageRect(1290, 920, 375, 140));
		}

		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			int[] a = setupImageBounds();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.drawImage(picture, a[0], a[1], a[2], a[3], null);
			Rectangle cover = imageRect(1150, 248, 460, 510);
			g2.setColor(new Color(242, 205, 55));
			g2.fillRect(cover.x, cover.y, cover.width, cover.height);
			g2.dispose();
		}
	}

	class RoundStartImage extends JPanel {
		final BufferedImage picture;
		final JButton begin = button("", QuacksGame.this::beginBrewing);

		RoundStartImage() {
			setLayout(null);
			setBackground(new Color(77, 51, 32));
			picture = image("round-start.png");
			transparent(this, begin);
		}

		int[] fitBounds() {
			return fit(this, 1920, 1080);
		}

		public void doLayout() {
			int[] b = fitBounds();
			begin.setBounds(b[0] + b[2] * 1157 / 1920, b[1] + b[3] * 917 / 1080, b[2] * 729 / 1920, b[3] * 140 / 1080);
		}

		void lines(Graphics2D g, String text, int x, int y, int width, int fontSize, int maxLines) {
			g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
			g.setColor(Color.BLACK);
			int line = 0;
			StringBuilder row = new StringBuilder();
			for (String word : text.split("\\s+")) {
				String next = row.length() == 0 ? word : row + " " + word;
				if (g.getFontMetrics().stringWidth(next) > width && row.length() > 0) {
					g.drawString(row.toString(), x, y + line * (fontSize + 7));
					line++;
					row.setLength(0);
					row.append(word);
					if (line >= maxLines)
						return;
				} else {
					row.setLength(0);
					row.append(next);
				}
			}
			if (line < maxLines)
				g.drawString(row.toString(), x, y + line * (fontSize + 7));
		}

		static Point scorePosition(int score, int player) {
			if (score <= 0)
				return new Point(310 + (player % 2) * 70, 612 + (player / 2) * 68);
			int s = Math.min(50, score);
			if (s == 1)
				return new Point(188, 755);
			if (s <= 11)
				return new Point(188, 755 - (s - 1) * 51);
			if (s <= 26)
				return new Point(188 + (s - 12) * 56, 210);
			if (s <= 37)
				return new Point(975, 260 + (s - 27) * 49);
			return new Point(922 - (s - 38) * 56, 751);
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fitBounds();
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
				g.drawString(String.valueOf(ps[i].score), scoreX[i], 972);
			}
			Map<Integer, Integer> ties = new HashMap<>();
			for (int i = 0; i < N; i++)
				if (ps[i] != null) {
					P pl = ps[i];
					Point at = scorePosition(pl.score, i);
					int count = ties.getOrDefault(pl.score, 0);
					ties.put(pl.score, count + 1);
					int x = at.x + (pl.score == 0 ? 0 : (count % 2) * 21) - 15;
					int y = at.y + (pl.score == 0 ? 0 : (count / 2) * 21) - 15;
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
		final BufferedImage picture;
		final JButton drawB = button("", QuacksGame.this::draw), stopB = button("", QuacksGame.this::stop),
				flaskB = button("", QuacksGame.this::flask);
		static final Point[] POT_SPACES = { new Point(565, 550), new Point(645, 576), new Point(705, 511),
				new Point(663, 433), new Point(574, 424), new Point(488, 461), new Point(439, 526), new Point(452, 600),
				new Point(530, 639), new Point(615, 651), new Point(704, 635), new Point(776, 576), new Point(812, 513),
				new Point(788, 440), new Point(741, 369), new Point(658, 329), new Point(562, 331), new Point(479, 343),
				new Point(400, 390), new Point(362, 463), new Point(353, 540), new Point(352, 614), new Point(416, 679),
				new Point(494, 733), new Point(581, 748), new Point(680, 749), new Point(764, 730), new Point(829, 677),
				new Point(898, 605), new Point(912, 520), new Point(899, 449), new Point(864, 361), new Point(795, 293),
				new Point(703, 256) };

		BrewingImage() {
			setLayout(null);
			setBackground(new Color(153, 110, 70));
			picture = image("brewing-screen.png");
			transparent(this, drawB, stopB, flaskB);
		}

		int[] fitBounds() {
			return fit(this, 1920, 1080);
		}

		Rectangle r(int x, int y, int w, int h) {
			return hitbox(fitBounds(), 1920, 1080, x, y, w, h);
		}

		public void doLayout() {
			drawB.setBounds(r(1070, 645, 690, 150));
			stopB.setBounds(r(1072, 819, 335, 155));
			flaskB.setBounds(r(1430, 819, 335, 155));
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fitBounds();
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.drawImage(picture, 0, 0, 1920, 1080, null);
			if (ps[active] != null) {
				P p = ps[active];
				g.setColor(Color.BLACK);
				String title = p.name.toUpperCase();
				int fontSize = 82;
				g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
				while (fontSize > 34 && g.getFontMetrics().stringWidth(title) > 580) {
					fontSize -= 4;
					g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
				}
				g.drawString(title, 1070, 219);
				g.setColor(Color.BLACK);
				g.setFont(new Font("SansSerif", Font.BOLD, 57));
				g.drawString(String.valueOf(p.droplet), 1215, 399);
				g.setFont(new Font("SansSerif", Font.BOLD, 81));
				g.drawString(p.white + "/" + (cardEffect == 19 ? 9 : 7), 1500, 447);
				g.setFont(new Font("SansSerif", Font.BOLD, 54));
				g.drawString(p.flask ? "FULL" : "EMPTY", 1225, 548);
				g.setFont(new Font("SansSerif", Font.BOLD, 35));
				g.drawString("BAG: " + p.left.size(), 1496, 543);

				Point start = POT_SPACES[Math.max(0, Math.min(p.start(), POT_SPACES.length - 1))];
				g.setColor(new Color(35, 113, 222));
				g.fillOval(start.x - 26, start.y - 26, 52, 52);
				g.setColor(Color.BLACK);
				g.setStroke(new BasicStroke(3));
				g.drawOval(start.x - 26, start.y - 26, 52, 52);
				if (p.rats > 0) {
					g.setColor(new Color(125, 55, 147));
					g.fillOval(start.x + 16, start.y - 24, 17, 17);
				}

				Map<Integer, Integer> seen = new HashMap<>();
				for (int i = 0; i < p.spaces.size(); i++) {
					int s = Math.max(0, Math.min(p.spaces.get(i), POT_SPACES.length - 1));
					Point pt = POT_SPACES[s];
					int n = seen.getOrDefault(s, 0);
					seen.put(s, n + 1);
					int dx = (n % 3) * 10 - 10, dy = (n / 3) * 10 - 10;
					Chip chip = p.laid.get(i);
					g.setColor(color(chip.color()));
					g.fillOval(pt.x - 24 + dx, pt.y - 24 + dy, 48, 48);
					g.setColor(Color.BLACK);
					g.setStroke(new BasicStroke(3));
					g.drawOval(pt.x - 24 + dx, pt.y - 24 + dy, 48, 48);
					g.setFont(new Font("SansSerif", Font.BOLD, 22));
					String v = Integer.toString(chip.value());
					g.drawString(v, pt.x - g.getFontMetrics().stringWidth(v) / 2 + dx, pt.y + 8 + dy);
				}
				g.setColor(Color.BLACK);
				g.setFont(new Font("SansSerif", Font.BOLD, 24));
				String bag = bagSummary(p.left);
				if (bag.length() > 88)
					bag = bag.substring(0, 88) + "...";
				g.drawString("Remaining: " + bag, 96, 1016);
				if (round == 9 && p.turnRevealed && !p.done) {
					g.setColor(Color.BLACK);
					g.setFont(new Font("SansSerif", Font.BOLD, 72));
					g.drawString("NEXT PLAYER", 1194, 744);
				}
			}
			g.dispose();
		}
	}

	class FinalResultsImage extends JPanel {
		final BufferedImage picture;
		final JButton playAgain = button("", QuacksGame.this::newGame);
		final JButton menu = button("", () -> QuacksGame.this.show("menu"));
		final JButton quit = button("", QuacksGame.this::dispose);
		final Color[] colors = { new Color(246, 48, 48), new Color(0, 144, 255), new Color(255, 218, 35),
				new Color(0, 231, 109) };

		FinalResultsImage() {
			setLayout(null);
			setBackground(Color.BLACK);
			picture = image("final-results.png");
			transparent(this, playAgain, menu, quit);
		}

		int[] fitBounds() {
			return fit(this, 1920, 1080);
		}

		Rectangle r(int x, int y, int w, int h) {
			return hitbox(fitBounds(), 1920, 1080, x, y, w, h);
		}

		int indexOf(P p) {
			for (int i = 0; i < N; i++)
				if (ps[i] == p)
					return i;
			return 0;
		}

		void disc(Graphics2D g, int x, int y, int diameter, Color col) {
			g.setColor(col);
			g.fillOval(x - diameter / 2, y - diameter / 2, diameter, diameter);
			g.setColor(Color.BLACK);
			g.setStroke(new BasicStroke(5));
			g.drawOval(x - diameter / 2, y - diameter / 2, diameter, diameter);
		}

		public void doLayout() {
			playAgain.setBounds(r(1178, 369, 485, 336));
			menu.setBounds(r(1178, 734, 485, 151));
			quit.setBounds(r(1178, 897, 485, 148));
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			int[] b = fitBounds();
			Graphics2D g = (Graphics2D) gg.create();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
				int sw = g.getFontMetrics().stringWidth(score);
				g.drawString(score, 1115 - sw, y + 8);
			}
			g.dispose();
		}
	}

	class EvaluationImage extends JPanel {
		final BufferedImage picture;
		final JButton next = button("", () -> {
			active = 0;
			shop();
		});

		EvaluationImage() {
			setLayout(null);
			setBackground(new Color(143, 99, 65));
			picture = image("evaluation-background.png");
			transparent(this, next);
		}

		int[] fitBounds() {
			return fit(this, 1920, 1080);
		}

		public void doLayout() {
			int[] b = fitBounds();
			next.setBounds(b[0] + b[2] * 700 / 1920, b[1] + b[3] * 972 / 1080, Math.max(1, b[2] * 520 / 1920),
					Math.max(1, b[3] * 107 / 1080));
		}

		void text(Graphics2D g, String value, int x, int y, int size) {
			g.setFont(new Font("SansSerif", Font.BOLD, size));
			g.setColor(new Color(24, 16, 12));
			g.drawString(value, x, y);
		}

		String shortName(String name) {
			return name.length() > 17 ? name.substring(0, 16) + "..." : name;
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			Graphics2D g = (Graphics2D) gg.create();
			int[] b = fitBounds();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (picture != null)
				g.drawImage(picture, 0, 0, 1920, 1080, null);
			else {
				g.setColor(new Color(177, 128, 82));
				g.fillRect(0, 0, 1920, 1080);
			}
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
				g.setStroke(new BasicStroke(4));
				g.drawOval(x, 235, 56, 56);
				text(g, shortName(p.name).toUpperCase(), x + 72, 280, 38);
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
			g.setStroke(new BasicStroke(5));
			g.drawRoundRect(680, 968, 570, 90, 45, 45);
			text(g, "GO TO SHOP", 802, 1030, 49);
			g.dispose();
		}
	}

	class ShopImage extends JPanel {
		final BufferedImage picture;
		final JButton dropletButton = button("", () -> spendRuby(false));
		final JButton refillButton = button("", () -> spendRuby(true));
		final JButton finishButton = button("", QuacksGame.this::nextShop);

		ShopImage() {
			setLayout(null);
			setBackground(new Color(143, 99, 65));
			picture = image("evaluation-background.png");
			itemBox.setFont(new Font("SansSerif", Font.BOLD, 25));
			add(itemBox);
			buyButton.setText("");
			transparent(this, buyButton, dropletButton, refillButton, finishButton);
		}

		int[] fitBounds() {
			return fit(this, 1920, 1080);
		}

		Rectangle rect(int x, int y, int w, int h) {
			return hitbox(fitBounds(), 1920, 1080, x, y, w, h);
		}

		public void doLayout() {
			itemBox.setBounds(rect(1090, 590, 660, 70));
			buyButton.setBounds(rect(1090, 684, 660, 110));
			dropletButton.setBounds(rect(88, 874, 388, 104));
			refillButton.setBounds(rect(516, 874, 388, 104));
			finishButton.setBounds(rect(1025, 875, 725, 130));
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
			g.setColor(Color.BLACK);
			int tw = g.getFontMetrics().stringWidth(title);
			g.drawString(title, x + (w - tw) / 2, y + (h + g.getFontMetrics().getAscent()) / 2 - 10);
		}

		protected void paintComponent(Graphics gg) {
			super.paintComponent(gg);
			Graphics2D g = (Graphics2D) gg.create();
			int[] b = fitBounds();
			g.translate(b[0], b[1]);
			g.scale(b[2] / 1920.0, b[3] / 1080.0);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (picture != null)
				g.drawImage(picture, 0, 0, 1920, 1080, null);
			else {
				g.setColor(new Color(177, 128, 82));
				g.fillRect(0, 0, 1920, 1080);
			}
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
				g.setStroke(new BasicStroke(4));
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
				Map<String, Integer> counts = new LinkedHashMap<>();
				for (Chip c : p.bag) {
					String key = c.toString();
					int count = counts.containsKey(key) ? counts.get(key) : 0;
					counts.put(key, count + 1);
				}
				int line = 0;
				StringBuilder lineText = new StringBuilder();
				for (Map.Entry<String, Integer> e : counts.entrySet()) {
					String token = e.getKey() + " x" + e.getValue() + "    ";
					if (lineText.length() + token.length() > 43) {
						label(g, lineText.toString(), 90, 734 + line * 34, 24);
						line++;
						lineText.setLength(0);
					}
					if (line > 2)
						break;
					lineText.append(token);
				}
				if (line <= 2)
					label(g, lineText.toString(), 90, 734 + line * 34, 24);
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

	void buildUI() {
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
		show("menu");
	}

	QuacksGame() {
		super("Quacks of Quedlinburg");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1100, 760);
		setMinimumSize(new Dimension(920, 630));
		setLocationRelativeTo(null);
		setupMarket();
		buildUI();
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

	int tails(int from, int to) {
		return ratTails(from, to);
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
			p.rats = round == 1 ? 0 : tails(p.score, best) * (cardEffect == 9 ? 2 : 1);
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
		int i = choose(prompt, labels);
		return legal.get(Math.max(0, i));
	}

	void chooseIngredient(P p, int value) {
		C c = pickColor(p.name + ": choose ingredient value " + value, value == 1);
		give(p, c, value);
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
					chooseIngredient(p, 2);
				else
					p.rubies += 3;
			} else if (cardEffect == 8) {
				if (choose(p.name + ": choose reward", "4 points", "Remove white 1") == 0)
					p.score += 4;
				else if (!p.bag.remove(new Chip(C.WHITE, 1)))
					p.score += 4;
			}
		}
	}

	String bagSummary(List<Chip> chips) {
		Map<String, Integer> counts = new LinkedHashMap<>();
		for (Chip chip : chips) {
			String key = chip.toString();
			int count = counts.containsKey(key) ? counts.get(key) : 0;
			counts.put(key, count + 1);
		}
		if (counts.isEmpty())
			return "(empty)";
		String result = "";
		for (String name : counts.keySet()) {
			if (!result.isEmpty())
				result += ", ";
			result += name + " x" + counts.get(name);
		}
		return result;
	}

	void brew() {
		P p = ps[active];
		show("brew");
		brewingScreen.drawB.setEnabled(!advancingBrew && !p.done);
		brewingScreen.stopB.setEnabled(!advancingBrew && !p.done);
		brewingScreen.flaskB.setEnabled(!advancingBrew && p.flask && !p.exploded && !p.laid.isEmpty()
				&& p.laid.get(p.laid.size() - 1).color() == C.WHITE);
		brewingScreen.repaint();
	}

	Chip randomDraw(P p) {
		return p.left.remove(rng.nextInt(p.left.size()));
	}

	void draw() {
		if (advancingBrew)
			return;
		P p = ps[active];
		if (p.done)
			return;
		if (round == 9 && p.turnRevealed) {
			nextBrewer();
			return;
		}
		if (p.left.isEmpty()) {
			stop();
			return;
		}
		place(p, randomDraw(p));
		if (round == 9)
			p.turnRevealed = true;
		boolean finished = p.exploded || p.position >= LAST || p.left.isEmpty();
		if (finished) {
			p.done = true;
			advancingBrew = true;
			brew();
			javax.swing.Timer pause = new javax.swing.Timer(700, e -> {
				advancingBrew = false;
				nextBrewer();
			});
			pause.setRepeats(false);
			pause.start();
		} else
			brew();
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
		if (c.color() == C.BLUE && RUBY.contains(p.position)) {
			p.score += c.value();
			p.brewBonus += c.value();
		}
		if (p.white > (cardEffect == 19 ? 9 : 7))
			p.exploded = true;
	}

	void flask() {
		P p = ps[active];
		if (!p.flask || p.laid.isEmpty() || p.exploded) {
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
		brew();
	}

	void stop() {
		if (advancingBrew)
			return;
		P p = ps[active];
		p.done = true;
		nextBrewer();
	}

	void nextBrewer() {
		if (round != 9) {
			if (active < 3) {
				active++;
				brew();
			} else
				evaluate();
			return;
		}
		for (int offset = 1; offset <= N; offset++) {
			int candidate = (active + offset) % N;
			if (!ps[candidate].done) {
				active = candidate;
				ps[active].turnRevealed = false;
				brew();
				return;
			}
		}
		evaluate();
	}

	int scored(P p) {
		return VP[p.rewardSpace()];
	}

	int budget(P p) {
		return p.rewardSpace() == LAST ? 35 : p.rewardSpace();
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
		for (P player : ps) {
			if (!player.exploded && player.rewardSpace() > farthest)
				farthest = player.rewardSpace();
		}
		for (P p : ps)
			if (!p.exploded && p.rewardSpace() == farthest)
				bonusDie(p);
		for (int i = 0; i < N; i++) {
			P p = ps[i];
			int n = p.laid.size();
			for (int j = Math.max(0, n - 2); j < n; j++)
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
			if (RUBY.contains(p.rewardSpace()))
				p.rubies += cardEffect == 13 ? 2 : 1;
			if (cardEffect == 18)
				p.flask = true;
			p.roundVP = scored(p);
			p.coins = budget(p);
			if (p.exploded) {
				int choice = choose(p.name + " exploded at space " + p.rewardSpace() + ". Choose:",
						"Take " + p.roundVP + " points", "Take " + p.coins + " shopping coins");
				if (choice != 1) {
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

	boolean available(Item x) {
		return (x.color() != C.YELLOW || round >= 2) && (x.color() != C.PURPLE || round >= 3);
	}

	void shop() {
		itemBox.removeAllItems();
		for (Item x : market)
			if (available(x))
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
		if (x == null || p.purchases >= 2 || !p.canShop || x.color() == p.bought)
			return;
		int cost = x.price();
		if (p.coins < cost)
			return;
		p.coins -= cost;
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
		finalOrder = new ArrayList<>(order);
		show("end");
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new QuacksGame().setVisible(true));
	}
}
