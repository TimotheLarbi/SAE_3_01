package IHM;
import Controleur.Controleur;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.Stroke;
import java.awt.Cursor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelListener;
import java.awt.event.MouseWheelEvent;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.IOException;

import javax.swing.JPanel;
import javax.swing.JOptionPane;

public class PanelDiagramme extends JPanel implements MouseListener, MouseMotionListener, MouseWheelListener
{
    private static final int    LARGEUR_MIN  = 80;
    private static final int    MARGE_TEXTE  =  6;
    private static final int    MARGE_HAUT   =  2;
	private static final int    LONG_POINTE  = 12;
	private static final double ANGLE_POINTE = Math.PI / 6;
	private static final int    MARGE_EXPORT      = 20;
	private static final double TAILLE_MAX_EXPORT = 14400;
	private static final double RESOLUTION_EXPORT = 4;
	private static final double PIXELS_MAX_EXPORT = 200000000;
	private static final int    HAUTEUR_BANDE     = 512;
	private static final int    PIXELS_MAX_BANDE  = 8000000;
	private static final float  EPAISSEUR_SELECTION = 3;
	private static final int    MARGE_LIEN          = 6;
	private static final int    ECART_LIEN          = 10;
	private static final int    PAS_LIEN            = 14;
	private static final int    NB_ESSAIS_LIEN      = 4;
	private static final int    NB_RANGEES_LIEN     = 2;
	private static final int    PENALITE_TRAIT      = 150;

	private Frame      frameMere;
	private List<int[]>     segmentsLiens = new ArrayList<int[]>();
	private List<Rectangle> textesLiens   = new ArrayList<Rectangle>();
    private Controleur ctrl;
	private double     decalageX;
	private double     decalageY;
	private double     zoom = 1.0;
	private int        dernierX;
	private int        dernierY;
	private boolean    deplacementEnCours;
	private boolean    modeDeplacement;
	private boolean    modeSelectMulti;
	private boolean	   modeLien;
	private int		   classeSelect;
	private int[]      indicesClasses;
	private int        indiceDeplace;
	private int        ecartX;
	private int        ecartY;
	private int        departX;
	private int        departY;

	private Rectangle     zoneSelection;
	private int           departSelectX;
	private int           departSelectY;
	private List<Integer> baseSelection;
	private List<Integer> indicesGroupe;
	private List<int[]>   departsGroupe;

	public PanelDiagramme(Frame frameMere)
	{
		this.frameMere = frameMere;
        this.ctrl = frameMere.getControleur();

		this.setBackground(Color.WHITE);
        
		this.modeDeplacement = true;
		this.modeSelectMulti = false;
		this.modeLien        = false;
		this.indiceDeplace   = -1;
		this.classeSelect    = 0;
		
		this.baseSelection = new ArrayList<Integer>();
		this.indicesGroupe = new ArrayList<Integer>();
		this.departsGroupe = new ArrayList<int[]>();

		this.addMouseListener(this);
        this.addMouseMotionListener(this);
		this.addMouseWheelListener(this);
	}

	/**
	 * MouseListener
	 */
	public void mousePressed(MouseEvent e)
    {
        if(e.getButton() != MouseEvent.BUTTON1) return;

		this.indiceDeplace = -1;
		this.deplacementEnCours = false;

		int xSouris = (int) Math.round((e.getX() - this.decalageX) / this.zoom);
		int ySouris = (int) Math.round((e.getY() - this.decalageY) / this.zoom);
		int indiceClasse = this.classeSous(xSouris, ySouris);

		// Mode lien
		if (!this.modeDeplacement && !this.modeSelectMulti && this.modeLien)
		{
			if (indiceClasse == -1)
				return;

			boolean premiereChoisie =    this.classeSelect == 1
			                          && this.ctrl.getNbClasseSelectionnee() == 1
			                          && this.ctrl.getIndClasseSelectionnee(0) == this.indicesClasses[0];

			if (!premiereChoisie)
			{
				this.indicesClasses    = new int[2];
				this.indicesClasses[0] = indiceClasse;

				this.classeSelect = 1;

				this.ctrl.setClasseSelectionnee(indiceClasse);
				this.frameMere.getPanelParametrage().majArbre();
				this.repaint();

				return;
			}
			this.indicesClasses[1] = indiceClasse;

			String erreur = this.ctrl.ajouterLienEntreClasses(this.indicesClasses[0], this.indicesClasses[1]);

			if(erreur != null)
				JOptionPane.showMessageDialog(this, erreur, "Création impossible", JOptionPane.ERROR_MESSAGE);

			this.classeSelect = 0;
			this.ctrl.setClasseSelectionnee(-1);
			this.frameMere.getPanelParametrage().majArbre();
			this.repaint();
			return;
		}

		// Selection multiple avec ctrl+click
		if(e.isControlDown() && indiceClasse != -1)
		{
			List<Integer> indices = new ArrayList<Integer>();

			for(int cpt = 0; cpt < this.ctrl.getNbClasseSelectionnee(); cpt++)
				indices.add(this.ctrl.getIndClasseSelectionnee(cpt));

			if(indices.contains(indiceClasse))
				indices.remove(Integer.valueOf(indiceClasse));
			else
				indices.add(indiceClasse);

			this.ctrl.setClassesSelectionnees(indices);
			this.frameMere.getPanelParametrage().majArbre();
			this.repaint();
			return;
		}

		// Mode deplacement et plusieurs classes sélectionnées
		boolean deplaceGroupe = this.modeDeplacement && indiceClasse != -1
								&& this.ctrl.estClasseSelectionnee(indiceClasse)
								&& this.ctrl.getNbClasseSelectionnee() > 1;
		boolean ajoutSelection = (this.modeSelectMulti && e.isControlDown()) || deplaceGroupe;

		if(!ajoutSelection)
		{
			this.ctrl.setClasseSelectionnee(indiceClasse);
			this.frameMere.getPanelParametrage().majArbre();

			if(indiceClasse == -1)
				this.ctrl.setLienSelectionne(this.lienSous(xSouris, ySouris));
		}

		this.indicesGroupe.clear();
		this.departsGroupe.clear();

		if(this.modeDeplacement && indiceClasse != -1)
		{
			this.indiceDeplace = indiceClasse;
			this.ecartX  = xSouris - this.ctrl.getXClasse(this.indiceDeplace);
			this.ecartY  = ySouris - this.ctrl.getYClasse(this.indiceDeplace);
			this.departX = this.ctrl.getXClasse(this.indiceDeplace);
			this.departY = this.ctrl.getYClasse(this.indiceDeplace);

			if (e.getClickCount() == 2)
			{
				this.ctrl.setPosition(indiceClasse);
			}

			if(deplaceGroupe)
			{
				for(int cpt = 0; cpt < this.ctrl.getNbClasseSelectionnee(); cpt++)
				{
					int indice = this.ctrl.getIndClasseSelectionnee(cpt);

					this.indicesGroupe.add(indice);
					this.departsGroupe.add(new int[] { this.ctrl.getXClasse(indice), this.ctrl.getYClasse(indice) });
				}
			}

			this.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		}
		else if(this.modeDeplacement)
		{
			this.dernierX = e.getX();
			this.dernierY = e.getY();
			this.deplacementEnCours = true;
			this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		}
		else
		{
			this.setCursor(Cursor.getDefaultCursor());
		}

		if(!this.modeDeplacement && !this.modeLien && this.modeSelectMulti)
		{
			this.baseSelection = new ArrayList<Integer>();

			for(int cpt = 0; cpt < this.ctrl.getNbClasseSelectionnee(); cpt++)
				this.baseSelection.add(this.ctrl.getIndClasseSelectionnee(cpt));

			this.departSelectX = xSouris;
			this.departSelectY = ySouris;
			this.zoneSelection = new Rectangle(xSouris, ySouris, 0, 0);

			this.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
			this.repaint();
		}
    }

	public void mouseReleased(MouseEvent e)
    {
        if(e.getButton() != MouseEvent.BUTTON1) return;

        if(this.indiceDeplace != -1)
        {
            int indice = this.indiceDeplace;

            this.indiceDeplace = -1;

            if(!this.indicesGroupe.isEmpty())
				this.empilerDeplacementGroupe();
			else if(this.ctrl.getXClasse(indice) != this.departX || this.ctrl.getYClasse(indice) != this.departY)
				this.ctrl.empilerDeplacement(indice, this.departX, this.departY);

            this.ctrl.recalculerChemins();
            this.repaint();
        }

        this.deplacementEnCours = false;
        this.setCursor(Cursor.getDefaultCursor());

		if(this.zoneSelection != null)
		{
			this.zoneSelection = null;
			this.frameMere.getPanelParametrage().majArbre();
			this.repaint();
		}
    }

    public void mouseClicked(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

	public void mouseMoved(MouseEvent e) 
	{
		int xDiagramme = (int) Math.round((e.getX() - this.decalageX) / this.zoom);
		int yDiagramme = (int) Math.round((e.getY() - this.decalageY) / this.zoom);
		this.frameMere.coordSouris(xDiagramme, yDiagramme);
	}

	/**
	 * MouseMotionListener
	 */
    public void mouseDragged(MouseEvent e)
    {
        if(this.deplacementEnCours)
        {
            this.decalageX += e.getX() - this.dernierX;
            this.decalageY += e.getY() - this.dernierY;
            this.dernierX   = e.getX();
            this.dernierY   = e.getY();
            this.repaint();
        }
        else if(this.indiceDeplace != -1)
        {
            int x = (int) Math.round((e.getX() - this.decalageX) / this.zoom) - this.ecartX;
            int y = (int) Math.round((e.getY() - this.decalageY) / this.zoom) - this.ecartY;

            if(!this.indicesGroupe.isEmpty())
				this.ctrl.deplacerSelection(x - this.ctrl.getXClasse(this.indiceDeplace), y - this.ctrl.getYClasse(this.indiceDeplace));
			else if(!this.ctrl.deplacerClasseSansEmpiler(this.indiceDeplace, x, y))
			{
				if(!this.ctrl.deplacerClasseSansEmpiler(this.indiceDeplace, x, this.ctrl.getYClasse(this.indiceDeplace)))
					this.ctrl.deplacerClasseSansEmpiler(this.indiceDeplace, this.ctrl.getXClasse(this.indiceDeplace), y);
			}

            if(!this.indicesGroupe.isEmpty())
				this.ctrl.recalculerCheminsSelection();
            else
				this.ctrl.recalculerCheminsClasse(this.indiceDeplace);

            this.repaint();
        }
		else if(this.zoneSelection != null)
		{
			int xSouris = (int) Math.round((e.getX() - this.decalageX) / this.zoom);
			int ySouris = (int) Math.round((e.getY() - this.decalageY) / this.zoom);

			int x = Math.min(this.departSelectX, xSouris);
			int y = Math.min(this.departSelectY, ySouris);
			int l = Math.abs(xSouris - this.departSelectX);
			int h = Math.abs(ySouris - this.departSelectY);

			this.zoneSelection.setBounds(x, y, l, h);
			this.majClassesSelectionnees();
			this.repaint();
		}
    }

	/**
	 * MouseWheelListener
	 */
	public void mouseWheelMoved(MouseWheelEvent e)
	{
		double nouveauZoom = Math.max(0.2, Math.min(5.0,
			this.zoom * Math.pow(1.1, -e.getWheelRotation())));

		if(nouveauZoom == this.zoom) return;

		double rapport = nouveauZoom / this.zoom;
		this.decalageX = e.getX() - (e.getX() - this.decalageX) * rapport;
		this.decalageY = e.getY() - (e.getY() - this.decalageY) * rapport;
		this.zoom = nouveauZoom;
		this.repaint();
	}

	/**
	 * Méthodes
	 */

	public void setPosition(int x, int y)
	{
		this.decalageX = this.getWidth () / 2.0 - this.zoom * x;
		this.decalageY = this.getHeight() / 2.0 - this.zoom * y;
		this.repaint();
	}

	private void empilerDeplacementGroupe()
	{
		for(int cpt = 0; cpt < this.indicesGroupe.size(); cpt++)
		{
			int   indice = this.indicesGroupe.get(cpt);
			int[] depart = this.departsGroupe.get(cpt);

			if(this.ctrl.getXClasse(indice) != depart[0] || this.ctrl.getYClasse(indice) != depart[1])
				this.ctrl.empilerDeplacement(indice, depart[0], depart[1]);
		}

		this.indicesGroupe.clear();
		this.departsGroupe.clear();
	}

	private int lienSous(int x, int y)
	{
		double tolerance = 5 / this.zoom;

		for(int cpt = this.ctrl.getNbChemin() - 1; cpt >= 0; cpt--)
		{
			if(!this.ctrl.estLienAffiche(cpt))
				continue;

			int[][] points = this.ctrl.getPointsChemin(cpt);

			for(int seg = 0; seg < points.length - 1; seg++)
				if(this.distanceSegment(x, y, points[seg], points[seg+1]) <= tolerance)
					return cpt;
		}

		return -1;
	}

	private double distanceSegment(int x, int y, int[] debut, int[] fin)
	{
		double dx       = fin[0] - debut[0];
		double dy       = fin[1] - debut[1];
		double longueur = dx * dx + dy * dy;
		double t        = 0;

		if(longueur != 0)
			t = Math.max(0, Math.min(1, ((x - debut[0]) * dx + (y - debut[1]) * dy) / longueur));

		return Math.hypot(x - (debut[0] + t * dx), y - (debut[1] + t * dy));
	}

	// Retourne l'indice de la classe sous la souris
    private int classeSous(int x, int y)
    {
        for(int cpt = this.ctrl.getNbClasse() - 1; cpt >= 0; cpt--)
        {
            int xClasse = this.ctrl.getXClasse(cpt);
            int yClasse = this.ctrl.getYClasse(cpt);

            if(x >= xClasse && x <= xClasse + this.ctrl.getLargeurClasse(cpt) && y >= yClasse && y <= yClasse + this.ctrl.getHauteurClasse(cpt))
                return cpt;
        }
        return -1;
    }

	public void centrer()
	{
		Rectangle zone = this.calculerZone();

		if(zone == null)
		{
			this.decalageX = 0;
			this.decalageY = 0;
		}
		else
		{
			this.decalageX = this.getWidth () / 2.0 - this.zoom * (zone.x + zone.width  / 2.0);
			this.decalageY = this.getHeight() / 2.0 - this.zoom * (zone.y + zone.height / 2.0);
		}

		this.repaint();
	}

    public void actualiser()
	{
		FontMetrics fm = this.getFontMetrics(this.getFont());

		for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
			this.ctrl.setDimensionsClasse(cpt, this.mesurerLargeur(cpt, fm), this.mesurerHauteur(cpt, fm));

		this.ctrl.recalculerChemins();

		this.repaint();
	}

    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON     );
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.translate(this.decalageX, this.decalageY);
        g2.scale(this.zoom, this.zoom);

        this.dessinerDiagramme(g2);
		this.dessinerSelection(g2);

        g2.dispose();
    }

	private void dessinerDiagramme(Graphics2D g2)
	{
		this.preparerLiens();

		for(int cpt = 0; cpt < this.ctrl.getNbChemin(); cpt++)
			if(this.ctrl.estLienAffiche(cpt))
				this.dessinerChemin(g2, cpt);

        for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
            this.dessinerClasse(g2, cpt);

		for(int cpt = 0; cpt < this.ctrl.getNbChemin(); cpt++)
			if(this.ctrl.estLienAffiche(cpt))
				this.dessinerTextesLien(g2, cpt);
	}

	private void preparerLiens()
	{
		this.segmentsLiens.clear();
		this.textesLiens  .clear();

		for(int cpt = 0; cpt < this.ctrl.getNbChemin(); cpt++)
		{
			if(!this.ctrl.estLienAffiche(cpt)) continue;

			int[][] points       = this.ctrl.getPointsChemin(cpt);
			int     indiceClasse = this.ctrl.getIndiceAssociationLien(cpt);

			if(points.length < 2) continue;

			this.ajouterSegments(points);

			if(this.ctrl.getTypeLien(cpt).equals("ASSOCIATION") && indiceClasse != -1)
			{
				int[][] trait = this.calculerTraitAssociation(points, indiceClasse);

				if(trait != null)
					this.ajouterSegments(trait);
			}
		}
	}

	private void ajouterSegments(int[][] points)
	{
		for(int cpt = 0; cpt < points.length - 1; cpt++)
			this.segmentsLiens.add(new int[] { points[cpt][0], points[cpt][1], points[cpt+1][0], points[cpt+1][1] });
	}

	private void dessinerSelection(Graphics2D g2)
	{
		Stroke plein = g2.getStroke();
		int    lien  = this.ctrl.getIndiceLienSelectionne();

		g2.setColor(new Color(160, 190, 230));
		g2.setStroke(new BasicStroke(EPAISSEUR_SELECTION));

		for(int cpt = 0; cpt < this.ctrl.getNbClasseSelectionnee(); cpt++)
		{
			int indice = this.ctrl.getIndClasseSelectionnee(cpt);

			g2.drawRect(this.ctrl.getXClasse(indice), this.ctrl.getYClasse(indice), this.ctrl.getLargeurClasse(indice), this.ctrl.getHauteurClasse(indice));
		}

		if(lien >= 0 && lien < this.ctrl.getNbChemin() && this.ctrl.estLienAffiche(lien))
			this.dessinerChemin(g2, lien);

		// Trace un rectangle bleu en mode Selection Multiple
		if(this.zoneSelection != null)
		{
			g2.setStroke(new BasicStroke((float) (1 / this.zoom)));
			g2.setColor(new Color(0, 120, 215, 60));
			g2.fill(this.zoneSelection);
			g2.setColor(new Color(0, 120, 215));
			g2.draw(this.zoneSelection);
		}

		g2.setStroke(plein);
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

		String abstrait = this.libelleAbstrait(indice);

		if(!abstrait.isEmpty())
		{
			yTexte += fm.getHeight();
			g2.drawString(abstrait, x + (largeur - fm.stringWidth(abstrait)) / 2, yTexte);
		}

		this.dessinerLignes(g2, this.ctrl.getLignesAttributs(indice), this.ctrl.getStylesAttributs(indice), x + MARGE_TEXTE, yAttributs, fm);
		this.dessinerLignes(g2, this.ctrl.getLignesMethodes (indice), this.ctrl.getStylesMethodes (indice), x + MARGE_TEXTE, yMethodes , fm);
    }

	public void setMode(boolean modeDeplacement, boolean modeSelectMulti, boolean modeLien)
	{
        this.modeDeplacement = modeDeplacement;
		this.modeSelectMulti = modeSelectMulti;
		this.modeLien        = modeLien;
		this.classeSelect    = 0;

		if(!modeDeplacement)
		{
			this.deplacementEnCours = false;
			this.indiceDeplace = -1;
			this.setCursor(Cursor.getDefaultCursor());
		}

		if(!modeSelectMulti)
			this.zoneSelection = null;
    }

	private void majClassesSelectionnees()
	{
		List<Integer> indices = new ArrayList<Integer>(this.baseSelection);

		for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
		{
			Rectangle classe = new Rectangle(this.ctrl.getXClasse(cpt), this.ctrl.getYClasse(cpt),
											this.ctrl.getLargeurClasse(cpt), this.ctrl.getHauteurClasse(cpt));

			if(this.zoneSelection.intersects(classe) && !indices.contains(cpt))
				indices.add(cpt);
		}

		this.ctrl.setClassesSelectionnees(indices);
	}

	private String libelleAbstrait(int indice)
	{
		return this.ctrl.getProprietesClasse(indice);
	}

	private void dessinerChemin(Graphics2D g2, int indice)
	{
		int[][] points = this.ctrl.getPointsChemin(indice);

		if(points.length < 2) return;

		String type  = this.ctrl.getTypeLien(indice);
		int    fin   = points.length - 1;
		Stroke plein = g2.getStroke();

		g2.setColor(Color.BLACK);

		if(type.equals("IMPLEMENTATION"))
			g2.setStroke(new BasicStroke(((BasicStroke) plein).getLineWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {6, 4}, 0));

		for(int cpt = 0; cpt < fin; cpt++)
			g2.drawLine(points[cpt][0], points[cpt][1], points[cpt+1][0], points[cpt+1][1]);

		g2.setStroke(plein);

		boolean association  = type.equals("ASSOCIATION");
		boolean pointeCible  = this.pointeCible (indice);
		boolean pointeSource = this.pointeSource(indice);

		if(pointeCible)
		{
			if(association)
				this.dessinerFleche(g2, points[fin-1], points[fin]);
			else
				this.dessinerTriangle(g2, points[fin-1], points[fin]);
		}

		if(pointeSource)
		{
			if(association)
				this.dessinerFleche(g2, points[1], points[0]);
			else
				this.dessinerTriangle(g2, points[1], points[0]);
		}

		int indiceClasseAssociation = this.ctrl.getIndiceAssociationLien(indice);

		if(association && indiceClasseAssociation != -1)
			this.dessinerClasseAssociation(g2, points, indiceClasseAssociation);
	}

	private boolean pointeSource(int indice)
	{
		String sens = this.ctrl.getSensLien(indice);

		return sens.equals("CIBLE_VERS_SOURCE") || sens.equals("DOUBLE");
	}

	private boolean pointeCible(int indice)
	{
		String  sens        = this.ctrl.getSensLien(indice);
		boolean association = this.ctrl.getTypeLien(indice).equals("ASSOCIATION");

		return sens.equals("SOURCE_VERS_CIBLE") || sens.equals("DOUBLE") || (!association && !this.pointeSource(indice));
	}

	private void dessinerTextesLien(Graphics2D g2, int indice)
	{
		int[][] points = this.ctrl.getPointsChemin(indice);

		if(points.length < 2) return;

		int     fin          = points.length - 1;
		boolean pointeSource = this.pointeSource(indice);
		boolean pointeCible  = this.pointeCible (indice);

		this.dessinerMultiplicite(g2, this.ctrl.getMultSourceLien(indice), points[0]  , points[1]    , pointeSource);
		this.dessinerMultiplicite(g2, this.ctrl.getMultCibleLien (indice), points[fin], points[fin-1], pointeCible );

		this.dessinerRole(g2, this.ctrl.getRoleSourceLien(indice), points[0]  , points[1]    , pointeSource);
		this.dessinerRole(g2, this.ctrl.getRoleCibleLien (indice), points[fin], points[fin-1], pointeCible );
	}

	private int[][] calculerTraitAssociation(int[][] points, int indiceClasse)
	{
		int    segment     = 0;
		double longueurMax = -1;

		for(int cpt = 0; cpt < points.length - 1; cpt++)
		{
			double longueur = Math.hypot(points[cpt+1][0] - points[cpt][0], points[cpt+1][1] - points[cpt][1]);

			if(longueur > longueurMax)
			{
				longueurMax = longueur;
				segment     = cpt;
			}
		}

		int     xMilieu    = (points[segment][0] + points[segment+1][0]) / 2;
		int     yMilieu    = (points[segment][1] + points[segment+1][1]) / 2;
		int     xClasse    = this.ctrl.getXClasse(indiceClasse);
		int     yClasse    = this.ctrl.getYClasse(indiceClasse);
		int     largeur    = this.ctrl.getLargeurClasse(indiceClasse);
		int     hauteur    = this.ctrl.getHauteurClasse(indiceClasse);
		boolean horizontal = points[segment][1] == points[segment+1][1];
		int[][] trait;

		if(horizontal)
		{
			if(xMilieu >= xClasse && xMilieu <= xClasse + largeur)
			{
				if(yMilieu >= yClasse && yMilieu <= yClasse + hauteur) return null;

				int yArrivee = (yClasse > yMilieu) ? yClasse : yClasse + hauteur;

				trait = new int[][] { {xMilieu, yMilieu}, {xMilieu, yArrivee} };
			}
			else
			{
				int yCentre  = yClasse + hauteur / 4;
				int xArrivee = (xMilieu < xClasse) ? xClasse : xClasse + largeur;

				trait = new int[][] { {xMilieu, yMilieu}, {xMilieu, yCentre}, {xArrivee, yCentre} };
			}
		}
		else
		{
			if(yMilieu >= yClasse && yMilieu <= yClasse + hauteur)
			{
				if(xMilieu >= xClasse && xMilieu <= xClasse + largeur) return null;

				int xArrivee = (xClasse > xMilieu) ? xClasse : xClasse + largeur;

				trait = new int[][] { {xMilieu, yMilieu}, {xArrivee, yMilieu} };
			}
			else
			{
				int xCentre  = xClasse + largeur / 4;
				int yArrivee = (yMilieu < yClasse) ? yClasse : yClasse + hauteur;

				trait = new int[][] { {xMilieu, yMilieu}, {xCentre, yMilieu}, {xCentre, yArrivee} };
			}
		}

		return trait;
	}

	private void dessinerClasseAssociation(Graphics2D g2, int[][] points, int indiceClasse)
	{
		int[][] trait = this.calculerTraitAssociation(points, indiceClasse);

		if(trait == null) return;

		Stroke plein = g2.getStroke();

		g2.setColor(Color.BLACK);
		g2.setStroke(new BasicStroke(((BasicStroke) plein).getLineWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {6, 4}, 0));

		for(int cpt = 0; cpt < trait.length - 1; cpt++)
			g2.drawLine(trait[cpt][0], trait[cpt][1], trait[cpt+1][0], trait[cpt+1][1]);

		g2.setStroke(plein);
	}

	private void dessinerMultiplicite(Graphics2D g2, String texte, int[] bout, int[] suivant, boolean pointe)
	{
		this.dessinerTexteLien(g2, texte, bout, suivant, pointe, false);
	}

	private void dessinerRole(Graphics2D g2, String texte, int[] bout, int[] suivant, boolean pointe)
	{
		this.dessinerTexteLien(g2, texte, bout, suivant, pointe, true);
	}

	private void dessinerTexteLien(Graphics2D g2, String texte, int[] bout, int[] suivant, boolean pointe, boolean autreCote)
	{
		if(texte.isEmpty()) return;

		FontMetrics fm     = g2.getFontMetrics();
		int         depart = ECART_LIEN;

		if(pointe)
			depart += LONG_POINTE;

		Rectangle zone   = this.chercherZoneTexte(fm, texte, bout, suivant, depart, autreCote);
		Rectangle occupe = new Rectangle(zone);

		occupe.grow(3, 1);
		this.textesLiens.add(occupe);

		g2.setColor(Color.BLACK);
		g2.drawString(texte, zone.x, zone.y + fm.getAscent());
	}

	private Rectangle chercherZoneTexte(FontMetrics fm, String texte, int[] bout, int[] suivant, int depart, boolean autreCote)
	{
		Rectangle meilleure = null;
		int       minimum   = Integer.MAX_VALUE;

		for(int essai = 0; essai < NB_ESSAIS_LIEN; essai++)
		{
			for(int rangee = 0; rangee < NB_RANGEES_LIEN; rangee++)
			{
				for(int cote = 0; cote < 2; cote++)
				{
					boolean   inverse  = (cote == 1) != autreCote;
					int       marge    = MARGE_LIEN + rangee * fm.getHeight();
					Rectangle propose  = this.zoneTexteLien(fm, texte, bout, suivant, depart + essai * PAS_LIEN, marge, inverse);
					int       penalite = this.penaliteZone(propose);

					if(penalite < minimum)
					{
						minimum   = penalite;
						meilleure = propose;
					}

					if(minimum == 0)
						return meilleure;
				}
			}
		}

		return meilleure;
	}

	private Rectangle zoneTexteLien(FontMetrics fm, String texte, int[] bout, int[] suivant, int distance, int marge, boolean inverse)
	{
		int largeur = fm.stringWidth(texte);
		int x;
		int y;

		if(Math.abs(suivant[0] - bout[0]) >= Math.abs(suivant[1] - bout[1]))
		{
			if(suivant[0] >= bout[0])
				x = bout[0] + distance;
			else
				x = bout[0] - distance - largeur;

			if(inverse)
				y = bout[1] + marge;
			else
				y = bout[1] - marge - fm.getAscent();
		}
		else
		{
			if(inverse)
				x = bout[0] - marge - largeur;
			else
				x = bout[0] + marge;

			if(suivant[1] > bout[1])
				y = bout[1] + distance;
			else
				y = bout[1] - distance - fm.getAscent();
		}

		return new Rectangle(x, y, largeur, fm.getHeight());
	}

	private int penaliteZone(Rectangle zone)
	{
		int penalite = 0;

		for(Rectangle texte : this.textesLiens)
			penalite += this.aireCommune(zone, texte);

		for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
		{
			Rectangle classe = new Rectangle(this.ctrl.getXClasse(cpt), this.ctrl.getYClasse(cpt),
											 this.ctrl.getLargeurClasse(cpt), this.ctrl.getHauteurClasse(cpt));

			penalite += this.aireCommune(zone, classe);
		}

		for(int[] segment : this.segmentsLiens)
			if(zone.intersectsLine(segment[0], segment[1], segment[2], segment[3]))
				penalite += PENALITE_TRAIT;

		return penalite;
	}

	private int aireCommune(Rectangle a, Rectangle b)
	{
		Rectangle commun = a.intersection(b);

		if(commun.isEmpty()) return 0;

		return commun.width * commun.height;
	}

	private int[][] calculerPointe(int[] depart, int[] arrivee)
	{
		double angle = Math.atan2(arrivee[1] - depart[1], arrivee[0] - depart[0]);

		int[] xs = new int[3];
		int[] ys = new int[3];

		xs[0] = arrivee[0];
		ys[0] = arrivee[1];
		xs[1] = (int) (arrivee[0] - LONG_POINTE * Math.cos(angle - ANGLE_POINTE));
		ys[1] = (int) (arrivee[1] - LONG_POINTE * Math.sin(angle - ANGLE_POINTE));
		xs[2] = (int) (arrivee[0] - LONG_POINTE * Math.cos(angle + ANGLE_POINTE));
		ys[2] = (int) (arrivee[1] - LONG_POINTE * Math.sin(angle + ANGLE_POINTE));

		return new int[][] {xs, ys};
	}

	private Rectangle calculerZone()
	{
		Rectangle zone = null;

		for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
        {
            Rectangle classe = new Rectangle(this.ctrl.getXClasse(cpt), this.ctrl.getYClasse(cpt),
                                             this.ctrl.getLargeurClasse(cpt), this.ctrl.getHauteurClasse(cpt));

            if(zone == null)
                zone = classe;
            else
                zone.add(classe);
        }

        if(zone == null)
            return null;

        for(int cpt = 0; cpt < this.ctrl.getNbChemin(); cpt++)
            for(int[] point : this.ctrl.getPointsChemin(cpt))
                zone.add(point[0], point[1]);

        zone.grow(MARGE_EXPORT, MARGE_EXPORT);

        return zone;
	}

	private void dessinerTriangle(Graphics2D g2, int[] depart, int[] arrivee)
	{
		int[][] pointe = this.calculerPointe(depart, arrivee);

		g2.setColor(Color.WHITE);
		g2.fillPolygon(pointe[0], pointe[1], 3);

		g2.setColor(Color.BLACK);
		g2.drawPolygon(pointe[0], pointe[1], 3);
	}

	private void dessinerFleche(Graphics2D g2, int[] depart, int[] arrivee)
	{
		int[][] pointe = this.calculerPointe(depart, arrivee);

		g2.setColor(Color.BLACK);
		g2.drawLine(pointe[0][0], pointe[1][0], pointe[0][1], pointe[1][1]);
		g2.drawLine(pointe[0][0], pointe[1][0], pointe[0][2], pointe[1][2]);
	}

    private void dessinerLignes(Graphics2D g2, List<String> lignes, List<Integer> styles, int x, int yCompartiment, FontMetrics fm)
	{
		int y      = yCompartiment + MARGE_HAUT + fm.getAscent();
		int gauche = this.largeurGauche(lignes, fm);

		for(int cpt = 0; cpt < lignes.size(); cpt++)
		{
			String ligne = lignes.get(cpt);
			int    pos   = this.positionDeuxPoints(ligne);
			int    fin   = x + fm.stringWidth(ligne);

			if(pos == -1)
				g2.drawString(ligne, x, y);
			else
			{
				String droite = ligne.substring(pos + 1);

				g2.drawString(ligne.substring(0, pos), x, y);
				g2.drawString(droite, x + gauche + fm.stringWidth(" "), y);

				fin = x + gauche + fm.stringWidth(" ") + fm.stringWidth(droite);
			}

			if(styles.get(cpt) == Controleur.STYLE_SOULIGNE)
				g2.drawLine(x, y + 2, fin, y + 2);

			y += fm.getHeight();
		}
	}

	private int positionDeuxPoints(String ligne)
	{
		int debut = Math.max(ligne.lastIndexOf(')'), 0);

		return ligne.indexOf(" : ", debut);
	}

	private int largeurGauche(List<String> lignes, FontMetrics fm)
	{
		int largeur = 0;

		for(String ligne : lignes)
		{
			int pos = this.positionDeuxPoints(ligne);

			if(pos != -1)
				largeur = Math.max(largeur, fm.stringWidth(ligne.substring(0, pos)));
		}

		return largeur;
	}

	private int mesurerCompartiment(List<String> lignes, FontMetrics fm)
	{
		int gauche  = this.largeurGauche(lignes, fm);
		int largeur = 0;

		for(String ligne : lignes)
		{
			int pos = this.positionDeuxPoints(ligne);

			if(pos == -1)
				largeur = Math.max(largeur, fm.stringWidth(ligne));
			else
				largeur = Math.max(largeur, gauche + fm.stringWidth(" ") + fm.stringWidth(ligne.substring(pos + 1)));
		}

		return largeur;
	}

    private int mesurerLargeur(int indice, FontMetrics fm)
	{
		int largeur = Math.max(fm.stringWidth(this.ctrl.getNomClasse(indice)), fm.stringWidth(this.libelleStereotype(indice)));

		largeur = Math.max(largeur, this.mesurerCompartiment(this.ctrl.getLignesAttributs(indice), fm));
		largeur = Math.max(largeur, this.mesurerCompartiment(this.ctrl.getLignesMethodes (indice), fm));

		return Math.max(LARGEUR_MIN, largeur + 2 * MARGE_TEXTE);
	}

	private int mesurerHauteur(int indice, FontMetrics fm)
	{
		return this.hauteurNom(indice, fm) + this.hauteurAttributs(indice, fm) + this.hauteurMethodes(indice, fm);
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
		int nbLignes = 1;

		if(!this.libelleStereotype(indice).isEmpty())
			nbLignes++;

		if(!this.libelleAbstrait(indice).isEmpty())
			nbLignes++;

		return nbLignes * fm.getHeight() + 2 * MARGE_HAUT;
	}

	private int hauteurCompartiment(List<String> lignes, FontMetrics fm)
	{
		return Math.max(1, lignes.size()) * fm.getHeight() + 2 * MARGE_HAUT;
	}

	private int hauteurAttributs(int indice, FontMetrics fm)
	{
		return this.hauteurCompartiment(this.ctrl.getLignesAttributs(indice), fm);
	}

	private int hauteurMethodes(int indice, FontMetrics fm)
	{
		return this.hauteurCompartiment(this.ctrl.getLignesMethodes(indice), fm);
	}

	public void exporterPDF(File fichier) throws IOException
	{
		Rectangle zone = this.calculerZone();

		if(zone == null) throw new IOException("Le diagramme est vide");

		double plusGrand    = Math.max(zone.width, zone.height);
		double echellePage  = Math.min(1.0, TAILLE_MAX_EXPORT / plusGrand);
		double echelleImage = Math.min(RESOLUTION_EXPORT, Math.sqrt(PIXELS_MAX_EXPORT / ((double) zone.width * zone.height)));
		int    largeur      = Math.max(1, (int) Math.round(zone.width  * echelleImage));
		int    hauteur      = Math.max(1, (int) Math.round(zone.height * echelleImage));
		int    hauteurBande = Math.max(1, Math.min(HAUTEUR_BANDE, PIXELS_MAX_BANDE / largeur));

		this.ctrl.debuterExportPDF(largeur, hauteur, zone.width * echellePage, zone.height * echellePage);

		for(int y = 0; y < hauteur; y += hauteurBande)
		{
			int nbLignes = Math.min(hauteurBande, hauteur - y);

			this.ctrl.ajouterBandeExportPDF(this.dessinerBande(zone, echelleImage, largeur, y, nbLignes), nbLignes);
		}

		this.ctrl.terminerExportPDF(fichier);
	}

	private int[] dessinerBande(Rectangle zone, double echelle, int largeur, int y, int nbLignes)
	{
		BufferedImage image = new BufferedImage(largeur, nbLignes, BufferedImage.TYPE_INT_RGB);
		Graphics2D    g2    = image.createGraphics();

		g2.setColor(Color.WHITE);
		g2.fillRect(0, 0, largeur, nbLignes);
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON     );
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.translate(0, -y);
		g2.scale(echelle, echelle);
		g2.translate(-zone.x, -zone.y);
		g2.setFont(this.getFont());

		this.dessinerDiagramme(g2);

		g2.dispose();

		return image.getRGB(0, 0, largeur, nbLignes, null, 0, largeur);
	}
}