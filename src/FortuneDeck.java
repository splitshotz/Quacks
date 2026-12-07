import java.util.ArrayList;
import java.util.Random;

public class FortuneDeck {

	private ArrayList<FortuneCard> cards = new ArrayList<>();
	private Random rand;

	public FortuneDeck(Random rand) {
		this.rand = rand;
		for (FortuneCard card : FortuneCard.values()) {
			cards.add(card);
		}
	}

	public FortuneCard draw() {
		int pick = rand.nextInt(cards.size());
		int last = cards.size() - 1;
		FortuneCard card = cards.get(pick);
		cards.set(pick, cards.get(last));
		cards.set(last, card);
		return cards.remove(last);
	}

	public int size() {
		return cards.size();
	}
}
