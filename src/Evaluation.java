
import java.awt.*;
import java.awt.event.MouseEvent;

import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
public class Evaluation extends gameScreen {
	
	private Button helpButton = new Button(1193, 1262, 5, 74);
	
	private Button bonusDieTab = new Button(27, 252, 102, 148);
	private Button chipActionsTab = new Button(274, 499, 102, 148);
	private Button rubiesTab = new Button(520, 745, 102, 148);
	private Button pointsTab = new Button(767, 992, 102, 148);
	
	private Button pickPointsButton = new Button(674, 925, 400, 452);
	private Button pickCoinsButton = new Button(674, 925, 467, 519);
	
	private Button rollButton = new Button(467, 619, 600, 665);
	private Button goToShopButton = new Button(667, 1252, 574, 692);
	
	public Evaluation() throws IOException {
		super("/images/evaluation.png"); 
		buttonList.add(helpButton);
		
		buttonList.add(bonusDieTab);
		buttonList.add(chipActionsTab);
		buttonList.add(rubiesTab);
		buttonList.add(pointsTab);
		
		buttonList.add(pickPointsButton);
		buttonList.add(pickCoinsButton);
		
		buttonList.add(rollButton);
		buttonList.add(goToShopButton);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (helpButton.wasClicked(clickX, clickY)) {
        	System.out.println("HELP BUTTON CLICKED!");
        }
        
        if (bonusDieTab.wasClicked(clickX, clickY)) {
        	System.out.println("BONUS DIE TAB CLICKED!");
        }
        
        if (chipActionsTab.wasClicked(clickX, clickY)) {
        	System.out.println("CHIP ACTIONS TAB CLICKED!");
        }
        
        if (rubiesTab.wasClicked(clickX, clickY)) {
        	System.out.println("RUBIES TAB CLICKED!");
        }
        
        if (pointsTab.wasClicked(clickX, clickY)) {
        	System.out.println("POINTS TAB CLICKED!");
        }
        
        if (pickPointsButton.wasClicked(clickX, clickY)) {
        	System.out.println("PICK POINTS BUTTON CLICKED!");
        }
        
        if (pickCoinsButton.wasClicked(clickX, clickY)) {
        	System.out.println("PICK COINS BUTTON CLICKED!");
        }
        
        if (rollButton.wasClicked(clickX, clickY)) {
        	System.out.println("ROLL BUTTON CLICKED!");
        }
        
        if (goToShopButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("Shop");
        }
        
        repaint();
    }
}
