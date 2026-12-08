package IHM;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class PanelModification extends JPanel
{
	private Frame frameMere;

	public PanelModification(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());
		this.setPreferredSize(new Dimension(220, 0));
		this.setBorder(BorderFactory.createTitledBorder("Modification"));
	}
}
