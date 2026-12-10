package Controleur;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jdom2.JDOMException;

import metier.*;
import IHM.*;

public class Controleur 
{
	private Frame      frame;
    private Diagramme  diagramme;
	private LecteurXML lecteur;

	private File    fichierCourant;
	private Pile    pile ;

	private Classe classeSelectionnee;

	public Controleur()
	{
		this.diagramme = new Diagramme(null) ;

		this.frame   = new Frame(this);

		this.lecteur = new LecteurXML();
		this.pile    = new Pile( this ) ;

	}

	/*------------------*
	 *  Guetters
	 *-----------------*/

	public File               getFichierCourant   ()           { return this.fichierCourant;                           }
	public Diagramme          getDiagramme        ()           { return this.diagramme;                                }
 	public Classe             getClasseSelectionnee()          { return this.classeSelectionnee;                       }
	public Classe             getIdClasse         (String i  ) { return this.diagramme.getClasseParId(i) ;             }
	public int                getNbClasse         ()           { return this.diagramme.getEnsClasse().size();          }
	public int                getXClasse          (int indice) { return this.diagramme.getClasse(indice).getX();       }
	public int                getYClasse          (int indice) { return this.diagramme.getClasse(indice).getY();       }
	public int                getLargeurClasse    (int indice) { return this.diagramme.getClasse(indice).getLargeur(); }
	public int                getHauteurClasse    (int indice) { return this.diagramme.getClasse(indice).getHauteur(); }
	public String             getNomClasse        (int indice) { return this.diagramme.getClasse(indice).getNom();     }
	public int                getIndiceSourceLien (int indice) { return this.diagramme.getEnsClasse().indexOf(this.diagramme.getEnsChemins().get(indice).getLien().source()); }
	public int                getIndiceCibleLien  (int indice) { return this.diagramme.getEnsClasse().indexOf(this.diagramme.getEnsChemins().get(indice).getLien().cible());  }
	public String             getStereotypeClasse (int indice)
	{
		String stereotype = this.diagramme.getClasse(indice).getStereotype();

		if(stereotype == null)
			return "";

		return stereotype;
	}
	public List<String>       getLignesAttributs  (int indice)
	{
		Classe       classe    = this.diagramme.getClasse(indice);
		List<String> lignes    = new ArrayList<String>();
		boolean      incomplet = false;

		for(int cpt = 0; cpt < classe.getNbAttribut(); cpt++)
		{
			Attribut attribut = classe.getAttribut(cpt);

			if(classe.getAfficherAttributs() && attribut.getEstVisible())
				lignes.add(this.symbole(attribut.getVisibiliteAttribut()) + " " + attribut.getNomAttribut() + " : " + attribut.getRetourAttribut());
			else
				incomplet = true;
		}

		if(incomplet)
			lignes.add("...");

		return lignes;
	}
	public List<String>       getLignesMethodes   (int indice)
	{
		Classe       classe    = this.diagramme.getClasse(indice);
		List<String> lignes    = new ArrayList<String>();
		boolean      incomplet = false;

		for(int cpt = 0; cpt < classe.getNbMethode(); cpt++)
		{
			Methode methode = classe.getMethode(cpt);

			if(classe.getAfficherMethodes() && methode.estVisible())
			{
				String ligne = this.symbole(methode.getVisibiliteMethode()) + " " + methode.getNomString() + "(";

				for(int i = 0; i < methode.getNbParametre(); i++)
				{
					if(i > 0)
						ligne += ", ";

					ligne += methode.getParametreMethode()[i];
				}

				ligne += ")";

				if(methode.getRetourMethode() != null)
					ligne += " : " + methode.getRetourMethode();

				lignes.add(ligne);
			}
			else
				incomplet = true;
		}

		if(incomplet)
			lignes.add("...");

		return lignes;
	}
	public List<List<String>> getArbre            ()
	{
		List<List<String>> arbre = new ArrayList<>();

		for (Classe c : this.diagramme.getEnsClasse())
		{
			List<String> lignes = new ArrayList<>();
			lignes.add(c.getNom());

			for (int i = 0 ; i < c.getNbAttribut() ; i++)
				lignes.add(c.getAttribut(i).getNomAttribut());

			for (int i = 0 ; i < c.getNbMethode() ; i++)
				lignes.add(c.getMethode(i).getNomString());

			arbre.add(lignes);
		}
		return arbre;
	}
	public int                getNbChemin         ()           { return this.diagramme.getEnsChemins().size();         }
	public int[][]            getPointsChemin     (int indice)
	{
		Chemin  chemin = this.diagramme.getEnsChemins().get(indice);
		int[][] points = new int[chemin.getNbPoint()][2];

		for(int cpt = 0; cpt < chemin.getNbPoint(); cpt++)
		{
			points[cpt][0] = chemin.getPoint(cpt).x();
			points[cpt][1] = chemin.getPoint(cpt).y();
		}
		return points;
	}
	public String             getTypeLien         (int indice) { return this.diagramme.getEnsChemins().get(indice).getLien().type().name(); }
	public String             getSensLien         (int indice)
	{
		return this.diagramme.getEnsChemins().get(indice).getLien().sens().name();
	}
	
	public boolean estClasseAbstraite(int indice) { return this.diagramme.getClasse(indice).estAbstraite(); }

	public boolean estFichierModifie () throws IOException
	{
		return this.fichierCourant != null && !this.lecteur.estIdentique(this.fichierCourant, this.diagramme);
	}

	/*------------------*
	 * Setters
	 *-----------------*/

	public void setDimensionsClasse  (int indice, int largeur, int hauteur)   { this.diagramme.getClasse(indice).setDimensions(largeur, hauteur);                  }
	public void setDiagramme         (Diagramme diagramme)                    { this.diagramme = diagramme;                                                        }
	public void setClasseSelectionnee(Classe classe)                          { this.classeSelectionnee = classe;                                                  }
	public void setMode              (boolean deplacement, boolean selection) { this.frame.getPanelGraphique().getPanelDiagramme().setMode(deplacement, selection);}

	/*------------------*
	 * Methodes
	 *-----------------*/

	public void depiler()
	{
		if (this.pile.depiler())
		{
			this.recalculerChemins();
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}

	public void chargerDiagramme (File fichier) throws IOException
	{
		try
		{
			this.diagramme      = this.lecteur.lire(fichier);
			this.fichierCourant = fichier;
			this.pile.vider();
			this.frame.getPanelParametrage().majArbre();
		}
		catch (JDOMException e)
		{
			throw new IOException("Le fichier ne contient pas un diagramme UML valide : \n" + e.getMessage(), e);
		}
	}

	public void enregistrerDiagramme () throws IOException
	{
		if (this.fichierCourant == null)
			throw new IOException("Aucun fichier courant.");

		this.lecteur.ecrire(this.diagramme, this.fichierCourant);
	}
	public void enregistrerDiagramme (File fichier) throws IOException
	{
		this.lecteur.ecrire(this.diagramme, fichier);
		this.fichierCourant = fichier;
	}
	
	/*------------------*
	 *     Ajouter      *
	 *------------------*/

	public void ajouterClasse(String id, String nom, String stereotype, boolean estAbstraite, int x, int y, boolean afficherAttributs, boolean afficherMethodes)
	{
		Classe c = new Classe(id, nom, stereotype, estAbstraite, x, y, afficherAttributs, afficherMethodes);
		this.ajouterClasse(c);
	}

	public void ajouterClasse(Classe c)
	{
		this.diagramme.ajouterClasse(c);
		this.pile.empiler("AJOUT_CLASSE", c);
		this.frame.getPanelParametrage().majArbre();
		this.frame.repaint();
	}

	public void ajouterMethode(Classe c, Methode m)
	{
		Classe cible = this.diagramme.getClasseParId(c.getId());
		if (cible != null)
		{
			cible.ajouterMethode(m);
			this.pile.empiler("AJOUT_METHODE;" + c.getId(), m);
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}

	public void ajouterAttribut(Classe c, Attribut a)
	{
		Classe cible = this.diagramme.getClasseParId(c.getId());
		if (cible != null)
		{
			cible.ajouterAttribut(a);
			this.pile.empiler("AJOUT_ATTRIBUT;" + c.getId(), a);
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}
	public void ajouterLien ( Lien l )
	{
		this.diagramme.ajouterLien(l) ;
		this.pile.empiler("AJOUT_LIEN;" , l);
		this.recalculerChemins();
		this.frame.repaint();
	}
	/*------------------*
	 *    Supprimer     *
	 *------------------*/

	public void ajouterClasseSansEmpiler   (Classe c)              { this.diagramme.ajouterClasse(c);                             }
	public void ajouterMethodeSansEmpiler  (Classe c, Methode m)   { this.diagramme.getClasseParId(c.getId()).ajouterMethode(m);  }
	public void ajouterAttributSansEmpiler (Classe c, Attribut a)  { this.diagramme.getClasseParId(c.getId()).ajouterAttribut(a); }
	public void ajouterLienSansEmpiler     (Lien l )               { this.diagramme.ajouterLien(l)	                             ;}

	public void supprimerClasseSansEmpiler   (Classe c)            { this.diagramme.supprimerClasse(c);                             }
	public void supprimerMethodeSansEmpiler  (Classe c, Methode m) { this.diagramme.getClasseParId(c.getId()).supprimerMethode(m);  }
	public void supprimerAttributSansEmpiler (Classe c, Attribut a){ this.diagramme.getClasseParId(c.getId()).supprimerAttribut(a); }
	public void supprimerLienSansEmpiler     (Lien l )             { this.diagramme.supprimerLien( l )                                ;}


	public void supprimerClasse(Classe c)
	{
		List<Lien> liensRattaches = new ArrayList<>();
		for (Lien l : this.diagramme.getEnsLiens())
		{
			if (l.source() == c || l.cible() == c || l.classeAssociation() == c)
				liensRattaches.add(l);
		}

		// 1. Empiler d'abord les liens rattachés (ils seront restaurés en premier au dépilement)
		for (Lien l : liensRattaches)
			this.pile.empiler("SUPPR_LIEN", l);

		// 2. Supprimer la classe et empiler la suppression avec le nombre de liens associés
		this.diagramme.supprimerClasse(c);
		this.pile.empiler("SUPPR_CLASSE;" + liensRattaches.size(), c);

		this.recalculerChemins();
		this.frame.getPanelParametrage().majArbre();
		this.frame.repaint();
	}

	public void supprimerMethode(Classe c, Methode m)
	{
		Classe cible = this.diagramme.getClasseParId(c.getId());
		if (cible != null)
		{
			cible.supprimerMethode(m);
			this.pile.empiler("SUPPR_METHODE;" + c.getId(), m);
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}

	public void supprimerAttribut(Classe c, Attribut a)
	{
		Classe cible = this.diagramme.getClasseParId(c.getId());
		if (cible != null)
		{
			cible.supprimerAttribut(a);
			this.pile.empiler("SUPPR_ATTRIBUT;" + c.getId(), a);
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}

	public void supprmierLien (Lien l ) 
	{ 
		this.diagramme.supprimerLien( l ) ;
		this.pile.empiler("SUPPR_LIEN;" , l);
		this.recalculerChemins();
		this.frame.getPanelParametrage().majArbre();
		this.frame.repaint();
	}
	public void deplacerClasse(Classe c, int x, int y)
	{
		this.pile.empiler("DEPLACER_CLASSE;" + c.getId() + ";" + c.getX() + ";" + c.getY());
		c.setX(x);
		c.setY(y);
	}

	public boolean deplacerClasse ( int indice , int x , int y )
	{
		return this.diagramme.deplacerClass(this.diagramme.getClasse(indice), x, y);
	}

	public void empilerDeplacement(int indice, int ancienX, int ancienY)
	{
		Classe c = this.diagramme.getClasse(indice);
		this.pile.empiler("DEPLACER_CLASSE;" + c.getId() + ";" + ancienX + ";" + ancienY);
	}

	public void modifierClasse(int indiceClasse, String texteChange)
	{
		String ancienNom = this.diagramme.getClasse(indiceClasse).getNom();
		this.pile.empiler("MODIFIER_CLASSE;" + indiceClasse + ";" + ancienNom);
		this.diagramme.getClasse(indiceClasse).setNom(texteChange);
	}

	public void recalculerChemins() { this.diagramme.recalculerChemins(); }

	public void modifierAttritbut(int indiceClasse, int indiceAttribut, String TexteChange )
	{
		this.diagramme.getClasse(indiceClasse).modifierAttribut(this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut),TexteChange );
	}
	public void modifierMethode  (int indiceClasse, int indiceMethode, String TexteChange )
	{
		this.diagramme.getClasse(indiceClasse).modifierMethode(	this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode  ),TexteChange );
	}
	//public void modifierClasse   (int indiceClasse, String TexteChange) { this.diagramme.getClasse(indiceClasse).setNom(TexteChange); }


	public void deplacerClasseSansEmpiler (Classe c, int x, int y)
	{
		c.setX(x);
		c.setY(y);
	}

	public void modifierAttributSansEmpiler(int indiceClasse, int indiceAttribut, String texteChange)
	{
		this.diagramme.getClasse(indiceClasse).modifierAttribut(this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut), texteChange);
	}

	public void modifierMethodeSansEmpiler(int indiceClasse, int indiceMethode, String texteChange)
	{
		this.diagramme.getClasse(indiceClasse).modifierMethode(this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode), texteChange);
	}

	public void modifierClasseSansEmpiler(int indiceClasse, String texteChange)
	{
		this.diagramme.getClasse(indiceClasse).setNom(texteChange);
	}
	/*------------------*
	 * String
	 *-----------------*/
	
	private String symbole(String visibilite)
	{
		if(visibilite == null)           return "+";
		if(visibilite.equals("private")) return "-";
		if(visibilite.equals("protege")) return "#";
		if(visibilite.equals("package")) return "~";

		return "+";
	}

	/*------------------*
	 * Main
	 *-----------------*/
	public static void main(String[] args)
	{
		new Controleur();
	}
}