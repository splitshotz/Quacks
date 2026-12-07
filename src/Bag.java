import java.util.ArrayList;
import java.util.Random;

public class Bag {

	private ArrayList<Chip> chips = new ArrayList<>();
	private Random rand;

	public Bag(Random rand) {
		this.rand = rand;
	}

	// Pick a random index, swap it with the last chip, then remove the last one
	public Chip draw() {
		if (chips.isEmpty()) {
			return null;
		}
		int pick = rand.nextInt(chips.size());
		int last = chips.size() - 1;
		Chip chip = chips.get(pick);
		chips.set(pick, chips.get(last));
		chips.set(last, chip);
		return chips.remove(last);
	}

	public ArrayList<Chip> draw(int amount) {
		ArrayList<Chip> drawn = new ArrayList<>();
		while (drawn.size() < amount && !chips.isEmpty()) {
			drawn.add(draw());
		}
		return drawn;
	}

	public void add(Chip chip) {
		chips.add(chip);
	}

	public void addAll(ArrayList<Chip> list) {
		chips.addAll(list);
	}

	public Chip remove(ChipColor color, int value) {
		for (int i = 0; i < chips.size(); i++) {
			if (chips.get(i).is(color, value)) {
				return chips.remove(i);
			}
		}
		return null;
	}

	public boolean contains(ChipColor color, int value) {
		for (Chip c : chips) {
			if (c.is(color, value)) {
				return true;
			}
		}
		return false;
	}

	public int size() {
		return chips.size();
	}

	public ArrayList<Chip> getChips() {
		return chips;
	}
}
