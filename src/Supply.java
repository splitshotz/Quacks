// The chips left in the box. Counts come from the rulebook contents page.
public class Supply {

	private int[][] counts = new int[ChipColor.values().length][5];

	public Supply() {
		set(ChipColor.WHITE, 20, 8, 4);
		set(ChipColor.ORANGE, 20, 0, 0);
		set(ChipColor.GREEN, 15, 10, 13);
		set(ChipColor.BLUE, 14, 10, 10);
		set(ChipColor.RED, 12, 8, 10);
		set(ChipColor.YELLOW, 13, 6, 10);
		set(ChipColor.PURPLE, 15, 0, 0);
		set(ChipColor.BLACK, 18, 0, 0);
	}

	// white chips come in 1, 2 and 3, everything else in 1, 2 and 4
	private void set(ChipColor color, int ones, int twos, int bigs) {
		counts[color.ordinal()][1] = ones;
		counts[color.ordinal()][2] = twos;
		counts[color.ordinal()][color == ChipColor.WHITE ? 3 : 4] = bigs;
	}

	public int count(ChipColor color, int value) {
		if (value < 1 || value > 4) {
			return 0;
		}
		return counts[color.ordinal()][value];
	}

	public boolean has(ChipColor color, int value) {
		return count(color, value) > 0;
	}

	public Chip take(ChipColor color, int value) {
		if (!has(color, value)) {
			return null;
		}
		counts[color.ordinal()][value]--;
		return new Chip(color, value);
	}

	public void giveBack(Chip chip) {
		counts[chip.getColor().ordinal()][chip.getValue()]++;
	}
}
