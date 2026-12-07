import java.awt.Graphics2D;

// The tutorial. Everything on it is part of the picture, so it only needs the back button.
public class Help extends GameScreen {

	private Button backButton = new Button(866, 1092, 626, 699);

	public Help(GameState game) {
		super(game, "help.png");
		buttonList.add(backButton);
	}

	protected void drawScreen(Graphics2D g) {
	}

	protected boolean showsDecisions() {
		return false;
	}

	protected void clicked(int x, int y) {
		if (backButton.wasClicked(x, y)) {
			game.closeHelp();
		}
	}
}
