package IHM;

import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class PanelOutils extends JPanel
{
	private Frame frameMere;

	public PanelOutils(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
		this.setPreferredSize(new Dimension(0, 60));
		this.setBorder(BorderFactory.createTitledBorder("Outils"));
	}
}
