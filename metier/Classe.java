package metier;

import java.util.ArrayList;

public class Classe
{
	private String  id;
	private String  nom;
	private String  stereotype;
	private boolean estAbstraite;
	private int     x;
	private int     y;
	private int     largeur;
	private int     hauteur;
	private boolean afficherAttributs;
	private boolean afficherMethodes;

	private ArrayList<Methode>  methode;
	private ArrayList<Attribut> attribut;

	public Classe(String id, String nom, String stereotype, boolean estAbstraite, int x, int y, boolean afficherAttributs, boolean afficherMethodes)
	{
		this.id                = id;
		this.nom               = nom;
		this.stereotype        = stereotype;
		this.estAbstraite      = estAbstraite;
		this.x                 = x;
		this.y                 = y;
		this.largeur           = 0;
		this.hauteur           = 50;
		this.afficherAttributs = afficherAttributs;
		this.afficherMethodes  = afficherMethodes;

		this.methode  = new ArrayList<Methode> ();
		this.attribut = new ArrayList<Attribut>();
	}

	public String              getId()                 { return this.id;                   }
	public String              getNom()                { return this.nom;                  }
	public String              getStereotype()         { return this.stereotype;           }
	public boolean             getEstAbstraite()       { return this.estAbstraite;         }
	public int                 getX()                  { return this.x;                    }
	public int                 getY()                  { return this.y;                    }
	public int                 getLargeur()            { return this.largeur;              }
	public int                 getHauteur()            { return this.hauteur;              }
	public boolean             getAfficherAttributs()  { return this.afficherAttributs;    }
	public boolean             getAfficherMethodes()   { return this.afficherMethodes;     }
	public ArrayList<Methode>  getEnsMethode()         { return this.methode;              }
	public ArrayList<Attribut> getEnsAttribut()        { return this.attribut;             }
	public Methode             getMethode (int indice) { return this.methode .get(indice); }
	public Attribut            getAttribut(int indice) { return this.attribut.get(indice); }
	public int                 getNbMethode()          { return this.methode .size();      }
	public int                 getNbAttribut()         { return this.attribut.size();      }

	public void setX(int x) { this.x = x; }
	public void setY(int y) { this.y = y; }
	public void setNom(String nom)
	{
		this.nom = nom;
	}

	public void setDimensions(int largeur, int hauteur)
	{
		this.largeur = largeur;
		this.hauteur = hauteur;
	}

	public void ajouterMethode(Methode methode)
	{
		this.methode.add(methode);
	}

	public void supprimerMethode(Methode methode)
	{
		this.methode.remove(methode);
	}

	public boolean modifierMethode(Methode methode, String texteChange)
	{

		String visibiliteMethode  = methode.getVisibiliteMethode();
		String nomMethode         = methode.getNomString();
		String[] parametreMethode = methode.getParametreMethode() ;
		String retourMethode      = methode.getRetourMethode();
		int nbParametre           = methode.getNbParametre();
		boolean estVisible        = methode.estVisible();

		this.methode.remove(methode);

		this.methode.add( new Methode(visibiliteMethode, nomMethode, parametreMethode, 
									  retourMethode, nbParametre, estVisible));
		
		return true;
	}

	public void ajouterAttribut(Attribut attribut)
	{
		this.attribut.add(attribut);
	}

	public void supprimerAttribut(Attribut attribut)
	{
		this.attribut.remove(attribut);
	}

	public boolean modifierAttribut(Attribut attribut, String texteChange)
	{
		String visibiliteAttribut = attribut.getVisibiliteAttribut();
		String retourAttribut     = attribut.getRetourAttribut();
		String nomAttribut        = attribut.getNomAttribut();
		boolean estStatique       = attribut.getEstStatique();
		boolean estVisible        = attribut.getEstVisible();
		boolean estFinal          = attribut.getEstFinal();

		this.attribut.remove(attribut);
		this.attribut.add(new Attribut(visibiliteAttribut, retourAttribut, nomAttribut,
									   estStatique, estVisible, estFinal));


		return true;
	}
}