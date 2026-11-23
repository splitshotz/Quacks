

import java.awt.*;
import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.awt.event.MouseEvent;
public class Brewing extends gameScreen {
	
	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button scoresButton = new Button(980, 1172, 12, 67);
	private Button doneButton = new Button(767, 959, 12, 67);
	
	private Button redDrawButton = new Button(364, 622, 277, 329);
	private Button redStopButton = new Button(364, 485, 340, 384);
	private Button redFlaskButton = new Button(500, 622, 340, 384);
	
	private Button blueDrawButton = new Button(1004, 1262, 277, 329);
	private Button blueStopButton = new Button(1004, 1125, 340, 384);
	private Button blueFlaskButton = new Button(1140, 1262, 340, 384);
	
	private Button yellowDrawButton = new Button(364, 622, 598, 650);
	private Button yellowStopButton = new Button(364, 485, 661, 705);
	private Button yellowFlaskButton = new Button(500, 622, 662, 705);
	
	private Button greenDrawButton = new Button(1004, 1262, 598, 650);
	private Button greenStopButton = new Button(1004, 1125, 661, 705);
	private Button greenFlaskButton = new Button(1140, 1262, 662, 705);
	
	public Brewing() throws IOException {
		super("/images/brewing.png"); 
		buttonList.add(helpButton);
		buttonList.add(scoresButton);
		buttonList.add(doneButton);
		
		buttonList.add(redDrawButton);
		buttonList.add(redStopButton);
		buttonList.add(redFlaskButton);
		
		buttonList.add(blueDrawButton);
		buttonList.add(blueStopButton);
		buttonList.add(blueFlaskButton);
		
		buttonList.add(yellowDrawButton);
		buttonList.add(yellowStopButton);
		buttonList.add(yellowFlaskButton);
		
		buttonList.add(greenDrawButton);
		buttonList.add(greenStopButton);
		buttonList.add(greenFlaskButton);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (helpButton.wasClicked(clickX, clickY)) {
        	System.out.println("HELP BUTTON CLICKED!");
        }
        
        if (scoresButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("ScoreBoard");
        }
        
        if (doneButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("Evaluation");
        }
        
        if (redDrawButton.wasClicked(clickX, clickY)) {
        	System.out.println("RED DRAW BUTTON CLICKED!");
        }
        
        if (redStopButton.wasClicked(clickX, clickY)) {
        	System.out.println("RED STOP BUTTON CLICKED!");
        }
        
        if (redFlaskButton.wasClicked(clickX, clickY)) {
        	System.out.println("RED FLASK BUTTON CLICKED!");
        }
        
        if (blueDrawButton.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE DRAW BUTTON CLICKED!");
        }
        
        if (blueStopButton.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE STOP BUTTON CLICKED!");
        }
        
        if (blueFlaskButton.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE FLASK BUTTON CLICKED!");
        }
        
        if (yellowDrawButton.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW DRAW BUTTON CLICKED!");
        }
        
        if (yellowStopButton.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW STOP BUTTON CLICKED!");
        }
        
        if (yellowFlaskButton.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW FLASK BUTTON CLICKED!");
        }
        
        if (greenDrawButton.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN DRAW BUTTON CLICKED!");
        }
        
        if (greenStopButton.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN STOP BUTTON CLICKED!");
        }
        
        if (greenFlaskButton.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN FLASK BUTTON CLICKED!");
        }
        
        repaint();
    }
}
