package IHM;

import java.awt.BorderLayout;

import javax.swing.JPanel;

public class PanelGraphique extends JPanel
{
	private Frame          frameMere;
	private PanelDiagramme panelDiagramme;
	private PanelOptions   panelOptions;
	private PanelOutils    panelOutils;

	public PanelGraphique(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());

		this.panelDiagramme = new PanelDiagramme(frameMere);
		this.panelOptions   = new PanelOptions  (frameMere);
		this.panelOutils    = new PanelOutils   (frameMere);

		this.add(this.panelDiagramme, BorderLayout.CENTER);
		this.add(this.panelOptions  , BorderLayout.EAST  );
		this.add(this.panelOutils   , BorderLayout.SOUTH );
	}

	public PanelDiagramme getPanelDiagramme() { return this.panelDiagramme; }
	public PanelOptions   getPanelOptions  () { return this.panelOptions;   }
	public PanelOutils    getPanelOutils   () { return this.panelOutils;    }
}