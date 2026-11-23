
import java.awt.*;
import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.awt.event.MouseEvent;
public class GameOver extends gameScreen {
	
	private Button playAgainButton = new Button(787, 1105, 247, 465);
	private Button menuButton = new Button(787, 1105, 490, 582);
	private Button quitButton = new Button(787, 1105, 600, 692);
	
	public GameOver() throws IOException {
		super("/images/gameOver.png"); 
		buttonList.add(playAgainButton);
		buttonList.add(menuButton);
		buttonList.add(quitButton);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (playAgainButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("PlayerSetup");
        }
        
        if (menuButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("MainMenu");
        }
        
        if (quitButton.wasClicked(clickX, clickY)) {
        	System.exit(0);
        }
        
        repaint();
    }
}
