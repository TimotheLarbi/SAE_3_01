package Controleur;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.jdom2.JDOMException;

import metier.*;
import IHM.*;

public class Controleur 
{
	private Frame frame;
    private Diagramme diagramme;

	public Controleur()
	{
		this.diagramme = new Diagramme(null) ;
		this.frame = new Frame(this);
	}

	/*------------------*
	 *  Guetters
	 *-----------------*/

	public Diagramme getDiagramme() { return this.diagramme; }

	/*------------------*
	 * Setters
	 *-----------------*/

	public void setDiagramme(Diagramme diagramme)
	{
		this.diagramme = diagramme;
	}
	
	public boolean chargerDiagramme(File fichier)
	{
		try
		{
			this.diagramme = new LecteurXML().lire(fichier);
			this.frame.getPanelParametrage().majArbre();
			return true;
		}
		catch (JDOMException | IOException e)
		{
			System.out.println("Erreur : " + e.getMessage());
			return false;
		}
	}

	public void ajouterClass      (String id, String nom, String stereotype, boolean estAbstraite, int x, int y, boolean afficherAttributs, boolean afficherMethodes)
	{
		this.diagramme.ajouterClasse(new Classe(id, nom, stereotype, estAbstraite, x, y, afficherAttributs, afficherMethodes) ) ;
	}
	public void ajouterClasse     ( Classe c )              { this.diagramme.ajouterClasse(c) ;}
	public void ajouterMethode    ( Classe c , Methode m  ) { this.diagramme.getClasseParId(c.getId()).ajouterMethode(m);  }
	public void ajouterAttribut   ( Classe c , Attribut a ) { this.diagramme.getClasseParId(c.getId()).ajouterAttribut(a); }
	public void ajouterLien       () { }

	public void supprimerClasse   ( Classe c )              { this.diagramme.supprimerClasse(c) ;}
	public void supprimerMethode  ( Classe c , Methode m )  { this.diagramme.getClasseParId(c.getId()).supprimerMethode(m);  }
	public void supprimerAttribut ( Classe c , Attribut a ) { this.diagramme.getClasseParId(c.getId()).supprimerAttribut(a); }
	public void supprimerLien     ( Lien l ) { }

	public void deplacerClass ( Classe c , int x , int y )
	{
		c.setX(x);
		c.setY(y);
	}

	public List<List<String>> getArbre()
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
	
	public static void main(String[] args)
	{
		new Controleur();
	}
}