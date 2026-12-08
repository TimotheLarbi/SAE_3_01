package IHM;

import Controleur.Controleur;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

public class PanelDiagramme extends JPanel
{
    private static final int LARGEUR_MIN = 80;
    private static final int MARGE_TEXTE =  6;
    private static final int MARGE_HAUT  =  2;

    private Controleur ctrl;

	public PanelDiagramme(Frame frameMere)
	{
        this.ctrl = frameMere.getControleur();

		this.setBackground(Color.WHITE);
	}

    public void actualiser()
    {
        for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
			this.ctrl.setLargeurClasse(cpt, this.mesurerLargeur(cpt));
        this.repaint();
    }

    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON     );
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
            this.dessinerClasse(g2, cpt);
    }

    private void dessinerClasse(Graphics2D g2, int indice)
    {
        int    x          = this.ctrl.getXClasse(indice);
        int    y          = this.ctrl.getYClasse(indice);
        int    largeur    = this.ctrl.getLargeurClasse(indice);
        int    hauteur    = this.ctrl.getHauteurClasse(indice);
        String nom        = this.ctrl.getNomClasse(indice);
        String stereotype = this.libelleStereotype(indice);

        FontMetrics fm = g2.getFontMetrics();

		int hauteurNom       = this.hauteurNom(indice, fm);
		int hauteurAttributs = this.hauteurAttributs(indice, fm);
		int yAttributs       = y + hauteurNom;
		int yMethodes        = yAttributs + hauteurAttributs;

        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, largeur, hauteur);

        g2.setColor(Color.BLACK);
        g2.drawRect(x, y, largeur, hauteur);
        g2.drawLine(x, yAttributs, x + largeur, yAttributs);
		g2.drawLine(x, yMethodes , x + largeur, yMethodes );

        int yTexte = y + MARGE_HAUT + fm.getAscent();

		if(!stereotype.isEmpty())
		{
			g2.drawString(stereotype, x + (largeur - fm.stringWidth(stereotype)) / 2, yTexte);
			yTexte += fm.getHeight();
		}

		g2.drawString(nom, x + (largeur - fm.stringWidth(nom)) / 2, yTexte);

		this.dessinerLignes(g2, this.lignesAttributs(indice, fm), x + MARGE_TEXTE, yAttributs, fm);
		this.dessinerLignes(g2, this.lignesMethodes (indice, fm), x + MARGE_TEXTE, yMethodes , fm);
    }

    private void dessinerLignes(Graphics2D g2, List<String> lignes, int x, int yCompartiment, FontMetrics fm)
    {
        int y = yCompartiment + MARGE_HAUT + fm.getAscent();

        for(String ligne : lignes)
        {   
            g2.drawString(ligne, x, y);
            y += fm.getHeight();
        }
    }

    private int mesurerLargeur(int indice)
	{
		FontMetrics fm = this.getFontMetrics(this.getFont());

		int largeur = Math.max(fm.stringWidth(this.ctrl.getNomClasse(indice)), fm.stringWidth(this.libelleStereotype(indice)));

		for(String ligne : this.lignesAttributs(indice, fm))
			largeur = Math.max(largeur, fm.stringWidth(ligne));

		for(String ligne : this.lignesMethodes(indice, fm))
			largeur = Math.max(largeur, fm.stringWidth(ligne));

		return Math.max(LARGEUR_MIN, largeur + 2 * MARGE_TEXTE);
	}

    private String libelleStereotype(int indice)
	{
		String stereotype = this.ctrl.getStereotypeClasse(indice);

		if(stereotype.isEmpty())
			return "";

		return "«" + stereotype + "»";
	}

	private int hauteurNom(int indice, FontMetrics fm)
	{
		int nbLignes = this.libelleStereotype(indice).isEmpty() ? 1 : 2;

		return nbLignes * fm.getHeight() + 2 * MARGE_HAUT;
	}

	private int hauteurAttributs(int indice, FontMetrics fm)
	{
		return (this.ctrl.getHauteurClasse(indice) - this.hauteurNom(indice, fm)) / 2;
	}

	private int hauteurMethodes(int indice, FontMetrics fm)
	{
		return this.ctrl.getHauteurClasse(indice) - this.hauteurNom(indice, fm) - this.hauteurAttributs(indice, fm);
	}

	private List<String> lignesAttributs(int indice, FontMetrics fm)
	{
		return this.tronquer(this.ctrl.getLignesAttributs(indice), this.hauteurAttributs(indice, fm), fm);
	}

	private List<String> lignesMethodes(int indice, FontMetrics fm)
	{
		return this.tronquer(this.ctrl.getLignesMethodes(indice), this.hauteurMethodes(indice, fm), fm);
	}

	private List<String> tronquer(List<String> lignes, int hauteurCompartiment, FontMetrics fm)
	{
		int nbMax = Math.max(0, (hauteurCompartiment - 2 * MARGE_HAUT) / fm.getHeight());

		if(lignes.size() <= nbMax)
			return lignes;

		List<String> affichees = new ArrayList<String>();

		if(nbMax == 0)
			return affichees;

		for(int cpt = 0; cpt < nbMax - 1; cpt++)
			affichees.add(lignes.get(cpt));

		affichees.add("...");

		return affichees;
	}
}