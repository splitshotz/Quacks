// A round button, like the color dots on the setup screen. Only clicks inside the circle count.
public class CircleButton extends Button {

	private int centerX, centerY, radius;

	public CircleButton(int centerX, int centerY, int radius) {
		super(centerX - radius, centerX + radius, centerY - radius, centerY + radius);
		this.centerX = centerX;
		this.centerY = centerY;
		this.radius = radius;
	}

	public boolean isInside(int x, int y) {
		int dx = x - centerX;
		int dy = y - centerY;
		return dx * dx + dy * dy <= radius * radius;
	}

	public int getCenterX() {
		return centerX;
	}

	public int getCenterY() {
		return centerY;
	}

	public int getRadius() {
		return radius;
	}
}
