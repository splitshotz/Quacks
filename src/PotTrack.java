// Coins, victory points and rubies printed on each space of the pot (space 53 is the spoon)
public class PotTrack {

	private static final int[] COINS = {
		0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 15, 16, 16, 17,
		17, 18, 18, 19, 19, 20, 20, 21, 21, 22, 22, 23, 23, 24, 24, 25, 25, 26, 26, 27,
		27, 28, 28, 29, 29, 30, 30, 31, 31, 32, 32, 33, 33, 35
	};

	private static final int[] POINTS = {
		0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4,
		4, 4, 5, 5, 5, 5, 6, 6, 6, 7, 7, 7, 8, 8, 8, 9, 9, 9, 10, 10,
		10, 11, 11, 11, 12, 12, 12, 13, 13, 13, 14, 14, 14, 15
	};

	private static final int[] RUBY_SPACES = { 5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52 };

	public static int getCoins(int space) {
		return COINS[clamp(space)];
	}

	public static int getPoints(int space) {
		return POINTS[clamp(space)];
	}

	public static boolean hasRuby(int space) {
		for (int s : RUBY_SPACES) {
			if (s == space) {
				return true;
			}
		}
		return false;
	}

	private static int clamp(int space) {
		return Math.max(0, Math.min(space, Pot.SPOON));
	}
}
