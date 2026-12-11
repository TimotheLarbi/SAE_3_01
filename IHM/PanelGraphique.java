package IHM;

import java.awt.BorderLayout;

import javax.swing.JSplitPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.io.File;
import java.io.IOException;

public class PanelGraphique extends JPanel
{
	private Frame             frameMere;
	private PanelDiagramme    panelDiagramme;
	private PanelModification panelModification;
	private PanelOutils       panelOutils;

	private static final int  LARGEUR_MODIF_DEFAUT = 280;
	private static final int  LARGEUR_MODIF_MIN    =  60;

	private JSplitPane        splitModification;
	private JSplitPane        splitDiagrammeOutils;
	private int               tailleDiviseur;
	private int               largeurModification = LARGEUR_MODIF_DEFAUT;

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

		this.splitModification = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelCentre, this.panelModification);
		this.splitModification.setContinuousLayout(true);
		this.splitModification.setResizeWeight(1);

		this.add(this.splitModification, BorderLayout.CENTER);

		this.tailleDiviseur = this.splitModification.getDividerSize();
		this.fermerModification();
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
		if(indiceClasse == -1)
		{
			this.fermerModification();
			return;
		}

		this.ouvrirModification(new PanelModification(this.frameMere, indiceClasse));
	}

	public void afficherModificationLien(int indiceLien)
	{
		if(indiceLien == -1)
		{
			this.fermerModification();
			return;
		}

		PanelModification panel = new PanelModification(this.frameMere, -1);
		panel.afficherLien(indiceLien);

		this.ouvrirModification(panel);
	}

	private void ouvrirModification(PanelModification nouveau)
	{
		this.memoriserLargeur();

		this.panelModification = nouveau;
		this.splitModification.setRightComponent(nouveau);
		nouveau.setVisible(true);
		this.splitModification.setDividerSize(this.tailleDiviseur);

		this.splitModification.revalidate();
		this.splitModification.repaint();
		this.splitModification.setDividerLocation(this.splitModification.getWidth() - this.largeurModification - this.tailleDiviseur);
	}

	private void fermerModification()
	{
		this.memoriserLargeur();

		this.panelModification.setVisible(false);
		this.splitModification.setDividerSize(0);
		this.splitModification.revalidate();
		this.splitModification.repaint();
	}

	private void memoriserLargeur()
	{
		if(!this.panelModification.isVisible()) return;

		int largeur = this.splitModification.getWidth() - this.splitModification.getDividerLocation() - this.splitModification.getDividerSize();

		if(largeur >= LARGEUR_MODIF_MIN)
			this.largeurModification = largeur;
	}

	private void remplacerPanelModification(PanelModification nouveau)
	{
		int largeur = this.splitModification.getWidth() - this.splitModification.getDividerLocation() - this.splitModification.getDividerSize();

		this.panelModification = nouveau;
		this.splitModification.setRightComponent(nouveau);
		this.splitModification.revalidate();
		this.splitModification.repaint();

		if(this.splitModification.getWidth() <= 0) return;

		if(largeur < LARGEUR_MODIF_MIN) largeur = LARGEUR_MODIF_DEFAUT;

		this.splitModification.setDividerLocation(this.splitModification.getWidth() - largeur - this.splitModification.getDividerSize());
	}
  
  	public void exporterPDF(File fichier) throws IOException
	{
		this.panelDiagramme.exporterPDF(fichier);
	}

	public PanelDiagramme    getPanelDiagramme   () { return this.panelDiagramme;    }
	public PanelModification getPanelModification() { return this.panelModification; }
	public PanelOutils       getPanelOutils      () { return this.panelOutils;       }
}