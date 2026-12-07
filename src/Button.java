import java.awt.Color;
import java.awt.Graphics2D;

// A clickable area on top of one of our Figma screen images. The button itself is already in the picture,
// so this only remembers where it is. When it's turned off we gray it out.
public class Button {

	protected int left, right, top, bottom;
	private boolean enabled = true;
	private int corner;

	public Button(int left, int right, int top, int bottom) {
		this.left = left;
		this.right = right;
		this.top = top;
		this.bottom = bottom;
		corner = bottom - top;
	}

	public boolean wasClicked(int x, int y) {
		return enabled && isInside(x, y);
	}

	public boolean isInside(int x, int y) {
		return x >= left && x <= right && y >= top && y <= bottom;
	}

	public void draw(Graphics2D g) {
		if (!enabled) {
			g.setColor(new Color(70, 70, 70, 150));
			g.fillRoundRect(left, top, getWidth(), getHeight(), corner, corner);
		}
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isEnabled() {
		return enabled;
	}

	// square-ish buttons like the shop books need a smaller corner than the pill buttons
	public void setCorner(int corner) {
		this.corner = corner;
	}

	public int getLeft() {
		return left;
	}

	public int getTop() {
		return top;
	}

	public int getWidth() {
		return right - left;
	}

	public int getHeight() {
		return bottom - top;
	}
}
