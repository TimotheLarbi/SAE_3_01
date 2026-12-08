package SAE_3_01.IHM;

import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import SAE_3_01.controleur.Controleur;

import javax.swing.JLabel;


public class PanelArbre extends JPanel 
{
	private Frame frameMere;

	public PanelArbre(Frame frameMere)
	{
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.setOpaque(false);

		this.frameMere = frameMere;

		for (List<String> classe : frameMere.getControleur.getArbre())
		{
			for (String ligne : classe)
				this.add(new JLabel(ligne));

			this.add(Box.createVerticalGlue());
		}
	}
}