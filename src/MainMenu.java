import java.awt.Graphics2D;

public class MainMenu extends GameScreen {

	private Button playButton = new Button(167, 394, 590, 680);
	private Button exitButton = new Button(910, 1138, 590, 680);
	private CircleButton helpButton = new CircleButton(49, 44, 37);

	public MainMenu(GameState game) {
		super(game, "TitleScreen.png");
		buttonList.add(playButton);
		buttonList.add(exitButton);
		buttonList.add(helpButton);
	}

	protected void drawScreen(Graphics2D g) {
	}

	protected void clicked(int x, int y) {
		if (playButton.wasClicked(x, y)) {
			game.setScreen("PlayerSetup");
		}
		if (helpButton.wasClicked(x, y)) {
			game.openHelp();
		}
		if (exitButton.wasClicked(x, y)) {
			System.exit(0);
		}
	}
}
