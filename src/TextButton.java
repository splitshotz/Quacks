import java.awt.Color;
import java.awt.Graphics2D;

// A button that isn't in the background image, so it draws itself (used by pop-ups)
public class TextButton extends Button {

	private String label;
	private Color color;

	public TextButton(int left, int right, int top, int bottom, String label, Color color) {
		super(left, right, top, bottom);
		this.label = label;
		this.color = color;
	}

	public void draw(Graphics2D g) {
		Theme.pill(g, left, top, getWidth() - 4, getHeight() - 4, isEnabled() ? color : Theme.GRAY, label, 20);
	}
}
