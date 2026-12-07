import java.util.ArrayList;

public class Pot {

	// Chips stop on space 52. Scoring past it means the spoon, space 53.
	public static final int LAST_SPACE = 52;
	public static final int SPOON = 53;

	private ArrayList<Chip> chips = new ArrayList<>();
	private ArrayList<Integer> spaces = new ArrayList<>();
	private int droplet;
	private int rats;

	public int place(Chip chip, int move) {
		int space = Math.min(getLastSpace() + move, LAST_SPACE);
		chips.add(chip);
		spaces.add(space);
		return space;
	}

	public Chip removeLast() {
		if (chips.isEmpty()) {
			return null;
		}
		spaces.remove(spaces.size() - 1);
		return chips.remove(chips.size() - 1);
	}

	public Chip removeChip(ChipColor color, int value) {
		for (int i = 0; i < chips.size(); i++) {
			if (chips.get(i).is(color, value)) {
				spaces.remove(i);
				return chips.remove(i);
			}
		}
		return null;
	}

	public void emptyInto(Bag bag) {
		returnChips(bag);
		rats = 0;
	}

	// puts the chips back but leaves the droplet and rat where they are
	public void returnChips(Bag bag) {
		bag.addAll(chips);
		chips.clear();
		spaces.clear();
	}

	public int getStart() {
		return Math.min(droplet + rats, LAST_SPACE);
	}

	public int getLastSpace() {
		if (spaces.isEmpty()) {
			return getStart();
		}
		return spaces.get(spaces.size() - 1);
	}

	public int getScoringSpace() {
		return Math.min(getLastSpace() + 1, SPOON);
	}

	public boolean isFull() {
		return !chips.isEmpty() && getLastSpace() >= LAST_SPACE;
	}

	public int getWhiteTotal() {
		int total = 0;
		for (Chip c : chips) {
			if (c.getColor() == ChipColor.WHITE) {
				total += c.getValue();
			}
		}
		return total;
	}

	public int count(ChipColor color) {
		int total = 0;
		for (Chip c : chips) {
			if (c.getColor() == color) {
				total++;
			}
		}
		return total;
	}

	public Chip getLastChip() {
		return chips.isEmpty() ? null : chips.get(chips.size() - 1);
	}

	public ArrayList<Chip> getChips() {
		return chips;
	}

	public ArrayList<Integer> getSpaces() {
		return spaces;
	}

	public int getDroplet() {
		return droplet;
	}

	public void moveDroplet(int amount) {
		droplet = Math.min(droplet + amount, LAST_SPACE);
	}

	public int getRats() {
		return rats;
	}

	public void setRats(int rats) {
		this.rats = Math.max(0, rats);
	}
}
