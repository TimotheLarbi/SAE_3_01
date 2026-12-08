package IHM;

import java.awt.BorderLayout;
import java.awt.event.*;

import javax.swing.JPanel;
import javax.swing.JButton;

public class PanelGraphique extends JPanel implements ActionListener
{
	private Frame          frameMere;
	private PanelDiagramme panelDiagramme;
	private PanelModification   panelOptions;
	private PanelOutils    panelOutils;

	private JButton ouvrePanelOutil;

	public PanelGraphique(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());

		this.panelDiagramme = new PanelDiagramme(frameMere);
		this.panelOptions   = new PanelModification  (frameMere);
		this.panelOutils    = new PanelOutils   (frameMere,-1);

		JPanel panelCentre = new JPanel(new BorderLayout());

		this.ouvrePanelOutil = new JButton("OuvrirPanelOutils");
		this.ouvrePanelOutil.addActionListener(this);

		
		panelCentre.add(this.panelDiagramme, BorderLayout.CENTER);
		panelCentre.add(this.panelOutils   , BorderLayout.SOUTH );
		panelCentre.add(this.ouvrePanelOutil);
		

		this.add(panelCentre      , BorderLayout.CENTER);
		this.add(this.panelOptions, BorderLayout.EAST  );
	}

	public PanelDiagramme getPanelDiagramme() { return this.panelDiagramme; }
	public PanelModification   getPanelOptions  () { return this.panelOptions;   }
	public PanelOutils    getPanelOutils   () { return this.panelOutils;    }


	public void actionPerformed(ActionEvent e)
	{
		if (e.getSource() == this.ouvrePanelOutil)
		{
			this.panelOutils = new PanelOutils(this.frameMere, 0);
			this.add(this.panelOutils, BorderLayout.EAST);
			this.repaint();
		}
	}
}