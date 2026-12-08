package IHM;

import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import controleur.Controleur;

import javax.swing.JLabel;


public class PanelArbre extends JPanel 
{
	private Controleur ctrl;


	public PanelArbre(Controleur ctrl)
	{
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.setOpaque(false);

		this.ctrl = ctrl;

		for (List<String> classe : ctrl.getArbre())
		{
			for (String ligne : classe)
				this.add(new JLabel(ligne));

			this.add(Box.createVerticalGlue());
		}
	}
}