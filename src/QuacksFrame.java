import java.awt.CardLayout;
import java.util.HashMap;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class QuacksFrame extends JFrame {

	private CardLayout cardLayout = new CardLayout();
	private JPanel mainPanel = new JPanel(cardLayout);
	private HashMap<String, GameScreen> screens = new HashMap<>();

	public QuacksFrame(String title, GameState game) {
		super(title);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		addScreen("MainMenu", new MainMenu(game));
		addScreen("PlayerSetup", new PlayerSetup(game));
		addScreen("StartRound", new StartRound(game));
		addScreen("Brewing", new Brewing(game));
		addScreen("ScoreBoard", new ScoreBoard(game));
		addScreen("Evaluation", new Evaluation(game));
		addScreen("Shop", new Shop(game));
		addScreen("GameOver", new GameOver(game));
		addScreen("Help", new Help(game));

		add(mainPanel);
		pack();
		setLocationRelativeTo(null);
		setVisible(true);
		setScreen("MainMenu");
	}

	private void addScreen(String name, GameScreen screen) {
		screens.put(name, screen);
		mainPanel.add(screen, name);
	}

	// Only GameState should call this
	public void setScreen(String name) {
		cardLayout.show(mainPanel, name);
		GameScreen screen = screens.get(name);
		screen.onShow();
		screen.requestFocusInWindow();
		screen.repaint();
	}
}
