package metier;

import java.util.ArrayList;

/**
* Permet de créer les différentes classes du diagramme
* et de stocker leurs attributs et méthodes
*/

public class Classe
{
	private String  id;
	private String  nom;
	private String  stereotype;
	private String  propriete;
	private int     x;
	private int     y;
	private int     largeur;
	private int     hauteur;
	private boolean afficherAttributs;
	private boolean afficherMethodes;

	private ArrayList<Methode>  methode;
	private ArrayList<Attribut> attribut;

	public Classe(String id, String nom, String stereotype, String propriete, int x, int y, boolean afficherAttributs, boolean afficherMethodes)
	{
		this.id                = id;
		this.nom               = nom;
		this.stereotype        = stereotype;
		this.propriete         = propriete;
		this.x                 = x;
		this.y                 = y;
		this.largeur           = 0;
		this.hauteur           = 50;
		this.afficherAttributs = afficherAttributs;
		this.afficherMethodes  = afficherMethodes;

		this.methode  = new ArrayList<Methode> ();
		this.attribut = new ArrayList<Attribut>();
	}
	/*------------------*
	 *  Guetters
	 *-----------------*/

	public String              getId        () { return this.id        ; }
	public String              getNom       () { return this.nom       ; }
	public String              getStereotype() { return this.stereotype; }
	public String              getPropriete () { return this.propriete ; }
	public boolean             estAbstraite () { return this.propriete != null && this.propriete.contains("abstract"); }
	public boolean             estGelee     () { return this.propriete != null && this.propriete.contains("gele")    ; }
	public boolean             estFeuille   () { return this.propriete != null && this.propriete.contains("feuille") ; }

	public int                 getX      () { return this.x      ; }
	public int                 getY      () { return this.y      ; }
	public int                 getLargeur() { return this.largeur; }
	public int                 getHauteur() { return this.hauteur; }

	public boolean             estAfficherAttributs() { return this.afficherAttributs; }
	public boolean             estAfficherMethodes () { return this.afficherMethodes ; }

	public ArrayList<Methode>  getEnsMethode  ()           { return this.methode             ; }
	public ArrayList<Attribut> getEnsAttribut ()           { return this.attribut            ; }
	public Methode             getMethode     (int indice) { return this.methode .get(indice); }
	public Attribut            getAttribut    (int indice) { return this.attribut.get(indice); }
	public int                 getNbMethode   ()           { return this.methode .size()     ; }
	public int                 getNbAttribut  ()           { return this.attribut.size()     ; }

	public int                 getIndiceMethode ( Methode m ) 
	{
		int indice = 0 ;
		for ( Methode methode : this.methode )
		{
			if ( methode.equals(m) ) return indice ;
			indice ++ ;
		}

		return -1 ;
	}

	/*------------------*
	 * Setters
	 *-----------------*/

	public void setNom (String nom) { this.nom = nom; }

	public void setX         (int x) { this.x = x; }
	public void setY         (int y) { this.y = y; }
	public void setDimensions(int largeur, int hauteur)
	{
		this.largeur = largeur;
		this.hauteur = hauteur;
	}

	public void setStereotype (String s) { this.stereotype = s ;}
	public void setPropriete  (String p) { this.propriete  = p ;}
	public void setAfficherAttributs(boolean afficherAttributs) { this.afficherAttributs = afficherAttributs; }
	public void setAfficherMethodes (boolean afficherMethodes ) { this.afficherMethodes  = afficherMethodes ; }

	/*------------------*
	 * Methodes
	 *-----------------*/

	/*---------------------*
	 * Gestion des Méthodes
	 *---------------------*/
	public void    ajouterMethode          (Methode methode) { this.methode.add   (methode); }
	public void    supprimerMethode        (Methode methode) { this.methode.remove(methode); }
	public void    modifierMethode         (Methode methode, String texteChange)
	{
		methode.setNomString(texteChange);
	}
	public void    modifierParametreMethode(Methode methode, int indiceParametre, String texteChange)
	{
		methode.getParametreMethode().set(indiceParametre , texteChange );
	}
	public void    modifierRetourMethode   (Methode methode, String texteChange)
	{
		methode.setRetourMethode(texteChange);
	}

	/*----------------------*
	 * Gestion des Attributs
	 *----------------------*/

	public void    ajouterAttribut     (Attribut attribut) { this.attribut.add   (attribut); }
	public void    supprimerAttribut   (Attribut attribut) { this.attribut.remove(attribut); }
	public void    modifierAttribut    (Attribut attribut, String texteChange)
	{
		attribut.setNomAttribut(texteChange);
	}
	public void    modifierTypeAttribut(Attribut attribut, String texteChange)
	{
		attribut.setRetourAttribut(texteChange);
	}

}