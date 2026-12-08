package SAE_3_01.IHM;

import java.awt.BorderLayout;
import java.util.FormatFlagsConversionMismatchException;

import javax.swing.JPanel;

import SAE_3_01.Controleur;

public class PanelGraphique extends JPanel
{
	private Frame frameMere;

	public PanelGraphique(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());
	
	}
}