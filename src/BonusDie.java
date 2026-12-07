import java.util.Random;

public class BonusDie {

	public static final int ONE_POINT = 0;
	public static final int TWO_POINTS = 2;
	public static final int DROPLET = 3;
	public static final int RUBY = 4;
	public static final int PUMPKIN = 5;

	// faces 0 and 1 are both worth one point
	private static final String[] NAMES = { "+1 POINT", "+1 POINT", "+2 POINTS", "MOVE DROPLET", "+1 RUBY", "PUMPKIN" };

	private Random rand;

	public BonusDie(Random rand) {
		this.rand = rand;
	}

	public int roll() {
		return rand.nextInt(6);
	}

	public static String describe(int face) {
		return NAMES[face];
	}
}
