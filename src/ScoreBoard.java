
import java.awt.*;
import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.awt.event.MouseEvent;
public class ScoreBoard extends gameScreen {
	
	private Button backButton = new Button(5, 143, 653, 699);
	
	public ScoreBoard() throws IOException {
		super("/images/Scoreboard.png"); 
		buttonList.add(backButton);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (backButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("Brewing");
        }
        
        repaint();
    }
}
