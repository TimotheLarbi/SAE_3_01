package IHM;

import javax.swing.BoxLayout;
import javax.swing.JPanel;

import Controleur.Controleur;


public class PanelArbre extends JPanel 
{
	private Controleur ctrl;


	public PanelArbre(Controleur ctrl)
	{
		this.ctrl            = ctrl;
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.setOpaque(false);
	}
}
