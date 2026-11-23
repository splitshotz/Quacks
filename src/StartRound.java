

import java.awt.*;
import java.awt.event.MouseEvent;
import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
public class StartRound extends gameScreen {
	
	private Button helpButton = new Button(1193, 1262, 5, 74);
	
	private Button startBrewingButton = new Button(774, 1252, 617, 699);
	
	public StartRound() throws IOException {
		super("/images/roundStart.png"); 
		buttonList.add(helpButton);
		
		buttonList.add(startBrewingButton);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (helpButton.wasClicked(clickX, clickY)) {
        	System.out.println("HELP BUTTON CLICKED!");
        }
        
        if (startBrewingButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("Brewing");
        }
        
        repaint();
    }
}
