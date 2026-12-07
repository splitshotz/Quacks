public class Chip {

	private final ChipColor color;
	private final int value;

	public Chip(ChipColor color, int value) {
		this.color = color;
		this.value = value;
	}

	public ChipColor getColor() {
		return color;
	}

	public int getValue() {
		return value;
	}

	public boolean is(ChipColor c, int v) {
		return color == c && value == v;
	}

	public String toString() {
		return color.getLabel() + " " + value;
	}
}
