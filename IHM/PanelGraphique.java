package IHM;

import java.awt.BorderLayout;

import javax.swing.JPanel;

public class PanelGraphique extends JPanel
{
	private Frame             frameMere;
	private PanelDiagramme    panelDiagramme;
	private PanelModification panelModification;
	private PanelOutils       panelOutils;

	public PanelGraphique(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());

		this.panelDiagramme    = new PanelDiagramme   (frameMere);
		this.panelModification = new PanelModification(frameMere, -1);
		this.panelOutils       = new PanelOutils      (frameMere);

		JPanel panelCentre = new JPanel(new BorderLayout());

		panelCentre.add(this.panelDiagramme, BorderLayout.CENTER);
		panelCentre.add(this.panelOutils   , BorderLayout.SOUTH );

		this.add(panelCentre            , BorderLayout.CENTER);
		this.add(this.panelModification , BorderLayout.EAST  );
	}

	public void actualiser()
	{
		this.panelDiagramme.actualiser();
	}

	public PanelDiagramme    getPanelDiagramme   () { return this.panelDiagramme;    }
	public PanelModification getPanelModification() { return this.panelModification; }
	public PanelOutils       getPanelOutils      () { return this.panelOutils;       }
}