public class QuacksRunner {

	public static void main(String[] args) {
		GameState game = new GameState();
		QuacksFrame frame = new QuacksFrame("Quacks of Quedlinburg", game);
		game.setFrame(frame);
	}
}
