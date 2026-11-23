

import java.awt.*;
import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.awt.event.MouseEvent;
public class PlayerSetup extends gameScreen {
	
	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button backButton = new Button(174, 412, 620, 699);
	private Button startButton = new Button(867, 1105, 620, 699);
	
	private Button name1Field = new Button(284, 755, 202, 253);
	private Button name2Field = new Button(284, 755, 286, 336);
	private Button name3Field = new Button(284, 755, 369, 419);
	private Button name4Field = new Button(284, 755, 452, 503);
	
	private Button red1 = new Button(790, 829, 208, 247);
	private Button blue1 = new Button(860, 899, 208, 247);
	private Button yellow1 = new Button(930, 969, 208, 247);
	private Button green1 = new Button(1000, 1039, 208, 247);
	
	private Button red2 = new Button(790, 829, 292, 331);
	private Button blue2 = new Button(860, 899, 292, 331);
	private Button yellow2 = new Button(930, 969, 292, 331);
	private Button green2 = new Button(1000, 1039, 292, 331);
	
	private Button red3 = new Button(790, 829, 375, 414);
	private Button blue3 = new Button(860, 899, 375, 414);
	private Button yellow3 = new Button(930, 969, 375, 414);
	private Button green3 = new Button(1000, 1039, 375, 414);
	
	private Button red4 = new Button(790, 829, 458, 497);
	private Button blue4 = new Button(860, 899, 458, 497);
	private Button yellow4 = new Button(930, 969, 458, 497);
	private Button green4 = new Button(1000, 1039, 458, 497);
	
	public PlayerSetup() throws IOException {
		super("/images/playerSetup.png"); 
		buttonList.add(helpButton);
		buttonList.add(backButton);
		buttonList.add(startButton);
		
		buttonList.add(name1Field);
		buttonList.add(name2Field);
		buttonList.add(name3Field);
		buttonList.add(name4Field);
		
		buttonList.add(red1);
		buttonList.add(blue1);
		buttonList.add(yellow1);
		buttonList.add(green1);
		
		buttonList.add(red2);
		buttonList.add(blue2);
		buttonList.add(yellow2);
		buttonList.add(green2);
		
		buttonList.add(red3);
		buttonList.add(blue3);
		buttonList.add(yellow3);
		buttonList.add(green3);
		
		buttonList.add(red4);
		buttonList.add(blue4);
		buttonList.add(yellow4);
		buttonList.add(green4);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (helpButton.wasClicked(clickX, clickY)) {
        	System.out.println("HELP BUTTON CLICKED!");
        }
        
        if (backButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("MainMenu");
        }
        
        if (startButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("StartRound");
        }
        
        if (name1Field.wasClicked(clickX, clickY)) {
        	System.out.println("NAME 1FIELD CLICKED!");
        }
        
        if (name2Field.wasClicked(clickX, clickY)) {
        	System.out.println("NAME 2FIELD CLICKED!");
        }
        
        if (name3Field.wasClicked(clickX, clickY)) {
        	System.out.println("NAME 3FIELD CLICKED!");
        }
        
        if (name4Field.wasClicked(clickX, clickY)) {
        	System.out.println("NAME 4FIELD CLICKED!");
        }
        
        if (red1.wasClicked(clickX, clickY)) {
        	System.out.println("RED 1 CLICKED!");
        }
        
        if (blue1.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE 1 CLICKED!");
        }
        
        if (yellow1.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW 1 CLICKED!");
        }
        
        if (green1.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN 1 CLICKED!");
        }
        
        if (red2.wasClicked(clickX, clickY)) {
        	System.out.println("RED 2 CLICKED!");
        }
        
        if (blue2.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE 2 CLICKED!");
        }
        
        if (yellow2.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW 2 CLICKED!");
        }
        
        if (green2.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN 2 CLICKED!");
        }
        
        if (red3.wasClicked(clickX, clickY)) {
        	System.out.println("RED 3 CLICKED!");
        }
        
        if (blue3.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE 3 CLICKED!");
        }
        
        if (yellow3.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW 3 CLICKED!");
        }
        
        if (green3.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN 3 CLICKED!");
        }
        
        if (red4.wasClicked(clickX, clickY)) {
        	System.out.println("RED 4 CLICKED!");
        }
        
        if (blue4.wasClicked(clickX, clickY)) {
        	System.out.println("BLUE 4 CLICKED!");
        }
        
        if (yellow4.wasClicked(clickX, clickY)) {
        	System.out.println("YELLOW 4 CLICKED!");
        }
        
        if (green4.wasClicked(clickX, clickY)) {
        	System.out.println("GREEN 4 CLICKED!");
        }
        
        repaint();
    }
}
