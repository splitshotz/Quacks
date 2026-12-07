import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// Draws chips and player drops the same way on every screen
public class ChipPainter {

	private static BufferedImage[] drops;

	public static void drawChip(Graphics2D g, Chip chip, int centerX, int centerY, int radius) {
		g.setColor(Theme.chipColor(chip.getColor()));
		g.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
		g.setColor(Color.BLACK);
		g.setStroke(new BasicStroke(2));
		g.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
		g.setStroke(new BasicStroke(1));

		boolean dark = chip.getColor() == ChipColor.BLACK || chip.getColor() == ChipColor.BLUE || chip.getColor() == ChipColor.PURPLE;
		g.setColor(dark ? Color.WHITE : Color.BLACK);
		Theme.centered(g, "" + chip.getValue(), centerX, centerY + radius / 2, radius + 2);
	}

	// The colored drop icons are cut out of the player setup art so they match the Figma screens
	public static void drawDrop(Graphics2D g, PlayerColor color, int x, int y, int size) {
		if (drops == null) {
			BufferedImage setup = Theme.image("playerSetup.png");
			int[] tops = { 195, 278, 362, 445 };
			drops = new BufferedImage[4];
			for (int i = 0; i < 4; i++) {
				drops[i] = cutOut(setup.getSubimage(198, tops[i], 67, 66));
			}
		}
		g.drawImage(drops[color.ordinal()], x, y, size, size, null);
	}

	// The icons sit on the yellow setup background, so we make every yellow background pixel see-through
	private static BufferedImage cutOut(BufferedImage icon) {
		BufferedImage result = new BufferedImage(icon.getWidth(), icon.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Color background = Theme.YELLOW;
		for (int x = 0; x < icon.getWidth(); x++) {
			for (int y = 0; y < icon.getHeight(); y++) {
				Color c = new Color(icon.getRGB(x, y));
				int difference = Math.abs(c.getRed() - background.getRed()) + Math.abs(c.getGreen() - background.getGreen())
						+ Math.abs(c.getBlue() - background.getBlue());
				if (difference > 40) {
					result.setRGB(x, y, icon.getRGB(x, y));
				}
			}
		}
		return result;
	}
}
