public class ScoringTrack {

	// A rat tail sits between space s and s + 1 for each s here (the track repeats after 50)
	private static final int[] TAILS = { 1, 4, 7, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 38, 40, 42, 44, 46, 48 };

	public static int countRatTails(int from, int to) {
		int count = 0;
		for (int s = from; s < to; s++) {
			if (hasTailAfter(s % 50)) {
				count++;
			}
		}
		return count;
	}

	private static boolean hasTailAfter(int space) {
		for (int t : TAILS) {
			if (t == space) {
				return true;
			}
		}
		return false;
	}
}
