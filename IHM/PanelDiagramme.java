package IHM;

import Controleur.Controleur;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class PanelDiagramme extends JPanel
{
    private static final int LARGEUR_MIN = 80;
    private static final int MARGE_TEXTE =  6;

    private Controleur ctrl;

	public PanelDiagramme(Frame frameMere)
	{
        this.ctrl = frameMere.getControleur();

		this.setBackground(Color.WHITE);
	}

    public void actualiser()
    {
        for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
            this.ctrl.setLargeurClasse(cpt, this.mesurerLargeur(this.ctrl.getNomClasse(cpt)));

        this.repaint();
    }

    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON     );
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private void dessinerClasse(Graphics2D g2, int indice)
    {
        int x       = this.ctrl.getXClasse(indice);
        int y       = this.ctrl.getYClasse(indice);
        int largeur = this.ctrl.getLargeurClasse(indice);
        int hauteur = this.ctrl.getHauteurClasse(indice);
        String nom  = this.ctrl.getNomClasse(indice);

        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, largeur, hauteur);

        g2.setColor(Color.BLACK);
        g2.drawRect(x, y, largeur, hauteur);

        FontMetrics fm = g2.getFontMetrics();

        int xTexte = x + (largeur - fm.stringWidth(nom)) / 2;
        int yTexte = y + (hauteur + fm.getAscent() - fm.getDescent()) / 2;

        g2.drawString(nom, xTexte, yTexte);
    }

    private int mesurerLargeur(String nom)
    {
        FontMetrics fm = this.getFontMetrics(this.getFont());

        return Math.max(LARGEUR_MIN, fm.stringWidth(nom) + 2 * MARGE_TEXTE);
    }
}
