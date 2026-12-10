package IHM;

import java.awt.BorderLayout;

import javax.swing.JSplitPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class PanelGraphique extends JPanel
{
	private Frame             frameMere;
	private PanelDiagramme    panelDiagramme;
	private PanelModification panelModification;
	private PanelOutils       panelOutils;
	private JSplitPane        splitDiagrammeOutils;

	public PanelGraphique(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new BorderLayout());

		this.panelDiagramme    = new PanelDiagramme   (frameMere);
		this.panelModification = new PanelModification(frameMere, -1);
		this.panelOutils       = new PanelOutils      (frameMere);

		JPanel panelCentre = new JPanel(new BorderLayout());

		this.splitDiagrammeOutils = new JSplitPane(JSplitPane.VERTICAL_SPLIT, this.panelDiagramme, this.panelOutils);
		this.splitDiagrammeOutils.setContinuousLayout(true);
		this.splitDiagrammeOutils.setResizeWeight(1);
		panelCentre.add(this.splitDiagrammeOutils, BorderLayout.CENTER);

		this.add(panelCentre            , BorderLayout.CENTER);
		this.add(this.panelModification , BorderLayout.EAST  );
	}

	void initPosSplit()
	{
		SwingUtilities.invokeLater(() ->
			this.splitDiagrammeOutils.setDividerLocation(
				this.splitDiagrammeOutils.getHeight()
				- this.panelOutils.getPreferredSize().height
				- this.splitDiagrammeOutils.getDividerSize()
			)
		);
	}

	public void centrer()
	{
		this.panelDiagramme.centrer();
	}

	public void actualiser()
	{
		this.panelDiagramme.actualiser();
	}

	public void afficherModification(int indiceClasse)
	{
		this.remove(this.panelModification);

		this.panelModification = new PanelModification(this.frameMere, indiceClasse);

		this.add(this.panelModification, BorderLayout.EAST);
		this.revalidate();
		this.repaint();
	}

	public void afficherModificationLien(int indiceLien)
	{
		this.remove(this.panelModification);

		this.panelModification = new PanelModification(this.frameMere, -1);

		if(indiceLien != -1)
			this.panelModification.afficherLien(indiceLien);

		this.add(this.panelModification, BorderLayout.EAST);
		this.revalidate();
		this.repaint();
	}

	public PanelDiagramme    getPanelDiagramme   () { return this.panelDiagramme;    }
	public PanelModification getPanelModification() { return this.panelModification; }
	public PanelOutils       getPanelOutils      () { return this.panelOutils;       }
}