import java.util.ArrayList;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class TurnOrder implements Iterable<Player> {

	private ArrayList<Player> players;
	private int start;

	public TurnOrder(ArrayList<Player> players, int start) {
		this.players = players;
		this.start = start;
	}

	public Iterator<Player> iterator() {
		return new TurnIterator();
	}

	private class TurnIterator implements Iterator<Player> {

		private int count = 0;

		public boolean hasNext() {
			return count < players.size();
		}

		public Player next() {
			if (!hasNext()) {
				throw new NoSuchElementException();
			}
			Player p = players.get((start + count) % players.size());
			count++;
			return p;
		}
	}
}
