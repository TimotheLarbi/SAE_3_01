package IHM;

import java.awt.BorderLayout;

import javax.swing.JPanel;

public class PanelGraphique extends JPanel
{
	private Frame          frameMere;
	private PanelDiagramme panelDiagramme;
	private PanelModification   panelOptions;
	private PanelOutils    panelOutils;

	public PanelGraphique(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());

		this.panelDiagramme = new PanelDiagramme(frameMere);
		this.panelOptions   = new PanelModification  (frameMere);
		this.panelOutils    = new PanelOutils   (frameMere);

		JPanel panelCentre = new JPanel(new BorderLayout());

		panelCentre.add(this.panelDiagramme, BorderLayout.CENTER);
		panelCentre.add(this.panelOutils   , BorderLayout.SOUTH );

		this.add(panelCentre      , BorderLayout.CENTER);
		this.add(this.panelOptions, BorderLayout.EAST  );
	}

	public PanelDiagramme getPanelDiagramme() { return this.panelDiagramme; }
	public PanelModification   getPanelOptions  () { return this.panelOptions;   }
	public PanelOutils    getPanelOutils   () { return this.panelOutils;    }
}