

import java.awt.*;
import javax.swing.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.awt.event.MouseEvent;
public class Shop extends gameScreen {
	
	private Button helpButton = new Button(1193, 1262, 5, 74);
	
	private Button pumpkinCard = new Button(27, 212, 117, 315);
	private Button pumpkin1 = new Button(40, 94, 270, 297);
	
	private Button crowSkullCard = new Button(227, 412, 117, 315);
	private Button crowSkull1 = new Button(240, 294, 270, 297);
	private Button crowSkull2 = new Button(298, 352, 270, 297);
	private Button crowSkull4 = new Button(357, 411, 270, 297);
	
	private Button toadstoolCard = new Button(427, 612, 117, 315);
	private Button toadstool1 = new Button(440, 494, 270, 297);
	private Button toadstool2 = new Button(498, 552, 270, 297);
	private Button toadstool4 = new Button(557, 611, 270, 297);
	
	private Button spiderCard = new Button(627, 812, 117, 315);
	private Button spider1 = new Button(640, 694, 270, 297);
	private Button spider2 = new Button(698, 752, 270, 297);
	private Button spider4 = new Button(757, 811, 270, 297);
	
	private Button mandrakeCard = new Button(27, 212, 337, 535);
	private Button mandrake1 = new Button(40, 94, 490, 517);
	private Button mandrake2 = new Button(98, 152, 490, 517);
	private Button mandrake4 = new Button(157, 211, 490, 517);
	
	private Button ghostCard = new Button(227, 412, 337, 535);
	
	private Button hawkmothCard = new Button(427, 612, 337, 535);
	private Button hawkmoth1 = new Button(440, 494, 490, 517);
	
	private Button moveDropButton = new Button(639, 797, 420, 463);
	private Button fillFlaskButton = new Button(639, 797, 477, 519);
	
	private Button cartSlot1 = new Button(860, 1232, 187, 286);
	private Button cartSlot2 = new Button(860, 1232, 300, 399);
	
	private Button buyButton = new Button(860, 1232, 467, 523);
	private Button clearButton = new Button(27, 399, 613, 699);
	private Button doneButton = new Button(840, 1252, 614, 699);
	
	public Shop() throws IOException {
		super("/images/shop.png"); 
		buttonList.add(helpButton);
		
		buttonList.add(pumpkinCard);
		buttonList.add(pumpkin1);
		
		buttonList.add(crowSkullCard);
		buttonList.add(crowSkull1);
		buttonList.add(crowSkull2);
		buttonList.add(crowSkull4);
		
		buttonList.add(toadstoolCard);
		buttonList.add(toadstool1);
		buttonList.add(toadstool2);
		buttonList.add(toadstool4);
		
		buttonList.add(spiderCard);
		buttonList.add(spider1);
		buttonList.add(spider2);
		buttonList.add(spider4);
		
		buttonList.add(mandrakeCard);
		buttonList.add(mandrake1);
		buttonList.add(mandrake2);
		buttonList.add(mandrake4);
		
		buttonList.add(ghostCard);
		
		buttonList.add(hawkmothCard);
		buttonList.add(hawkmoth1);
		
		buttonList.add(moveDropButton);
		buttonList.add(fillFlaskButton);
		
		buttonList.add(cartSlot1);
		buttonList.add(cartSlot2);
		
		buttonList.add(buyButton);
		buttonList.add(clearButton);
		buttonList.add(doneButton);
	
	}
	
	@Override
    public void mouseClicked(MouseEvent e) {
        int clickX = e.getX();
        int clickY = e.getY();

        System.out.println("Clicked at: " + clickX + ", " + clickY);
        
        if (helpButton.wasClicked(clickX, clickY)) {
        	System.out.println("HELP BUTTON CLICKED!");
        }
        
        if (pumpkinCard.wasClicked(clickX, clickY)) {
        	System.out.println("PUMPKIN CARD CLICKED!");
        }
        
        if (pumpkin1.wasClicked(clickX, clickY)) {
        	System.out.println("PUMPKIN 1 CLICKED!");
        }
        
        if (crowSkullCard.wasClicked(clickX, clickY)) {
        	System.out.println("CROW SKULL CARD CLICKED!");
        }
        
        if (crowSkull1.wasClicked(clickX, clickY)) {
        	System.out.println("CROW SKULL 1 CLICKED!");
        }
        
        if (crowSkull2.wasClicked(clickX, clickY)) {
        	System.out.println("CROW SKULL 2 CLICKED!");
        }
        
        if (crowSkull4.wasClicked(clickX, clickY)) {
        	System.out.println("CROW SKULL 4 CLICKED!");
        }
        
        if (toadstoolCard.wasClicked(clickX, clickY)) {
        	System.out.println("TOADSTOOL CARD CLICKED!");
        }
        
        if (toadstool1.wasClicked(clickX, clickY)) {
        	System.out.println("TOADSTOOL 1 CLICKED!");
        }
        
        if (toadstool2.wasClicked(clickX, clickY)) {
        	System.out.println("TOADSTOOL 2 CLICKED!");
        }
        
        if (toadstool4.wasClicked(clickX, clickY)) {
        	System.out.println("TOADSTOOL 4 CLICKED!");
        }
        
        if (spiderCard.wasClicked(clickX, clickY)) {
        	System.out.println("SPIDER CARD CLICKED!");
        }
        
        if (spider1.wasClicked(clickX, clickY)) {
        	System.out.println("SPIDER 1 CLICKED!");
        }
        
        if (spider2.wasClicked(clickX, clickY)) {
        	System.out.println("SPIDER 2 CLICKED!");
        }
        
        if (spider4.wasClicked(clickX, clickY)) {
        	System.out.println("SPIDER 4 CLICKED!");
        }
        
        if (mandrakeCard.wasClicked(clickX, clickY)) {
        	System.out.println("MANDRAKE CARD CLICKED!");
        }
        
        if (mandrake1.wasClicked(clickX, clickY)) {
        	System.out.println("MANDRAKE 1 CLICKED!");
        }
        
        if (mandrake2.wasClicked(clickX, clickY)) {
        	System.out.println("MANDRAKE 2 CLICKED!");
        }
        
        if (mandrake4.wasClicked(clickX, clickY)) {
        	System.out.println("MANDRAKE 4 CLICKED!");
        }
        
        if (ghostCard.wasClicked(clickX, clickY)) {
        	System.out.println("GHOST CARD CLICKED!");
        }
        
        if (hawkmothCard.wasClicked(clickX, clickY)) {
        	System.out.println("HAWKMOTH CARD CLICKED!");
        }
        
        if (hawkmoth1.wasClicked(clickX, clickY)) {
        	System.out.println("HAWKMOTH 1 CLICKED!");
        }
        
        if (moveDropButton.wasClicked(clickX, clickY)) {
        	System.out.println("MOVE DROP BUTTON CLICKED!");
        }
        
        if (fillFlaskButton.wasClicked(clickX, clickY)) {
        	System.out.println("FILL FLASK BUTTON CLICKED!");
        }
        
        if (cartSlot1.wasClicked(clickX, clickY)) {
        	System.out.println("CART SLOT 1 CLICKED!");
        }
        
        if (cartSlot2.wasClicked(clickX, clickY)) {
        	System.out.println("CART SLOT 2 CLICKED!");
        }
        
        if (buyButton.wasClicked(clickX, clickY)) {
        	System.out.println("BUY BUTTON CLICKED!");
        }
        
        if (clearButton.wasClicked(clickX, clickY)) {
        	System.out.println("CLEAR BUTTON CLICKED!");
        }
        
        if (doneButton.wasClicked(clickX, clickY)) {
        	GameState.setScreen("StartRound");
        }
        
        repaint();
    }
}
