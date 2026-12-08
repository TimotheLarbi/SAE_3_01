package Controleur ;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.jdom2.JDOMException;

import metier.*;
import metier.Class;
import IHM.*;

public class Controleur 
{
	private Frame frame;
    private Diagramme diagramme;

	public Controleur()
	{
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

			return true;
		}
		catch (JDOMException | IOException e)
		{
			System.out.println("Erreur : " + e.getMessage());

			return false;
		}

	}



	public void ajouterClass (String id, String nom, String stereotype, boolean estAbstraite, int x, int y, boolean afficherAttributs, boolean afficherMethodes)
	{
		this.diagramme.ajouterClasse(new Class(id, nom, stereotype, estAbstraite, x, y, afficherAttributs, afficherMethodes) ) ;
	}
	public void ajouterClasse       ( Class c )              { this.diagramme.ajouterClasse(c) ;}
	public void ajouterMethode     ( Class c , Methode m  ) { this.diagramme.getClasseParId(c.getId()).ajouterMethode(m); }
	public void ajouterAttribut    ( Class c , Attribut a ) { this.diagramme.getClasseParId(c.getId()).ajouterAttribut(a); }
	public void ajouterLien        () { }

	public void supprimerClasse     ( Class c )              { this.diagramme.supprimerClasse(c) ;}                            // TODO : ajouter supprimerClasse( Class c ) dans diagramme
	public void supprimerMethode   ( Class c , Methode m )  { this.diagramme.getClasseParId(c.getId()).supprimerMethode(m); } // TODO : ajouter supprimerAttribut( Class c ) dans CLass
	public void supprimerAttribut  ( Class c , Attribut a ) { this.diagramme.getClasseParId(c.getId()).supprimerAttribut(a); } // TODO : ajouter supprimerAttribut( Class c ) dans CLass
	public void supprimerLien      ( Lien l ) { }


	public void deplacerClass ( Class c , int x , int y )
	{
		c.setX(x);
		c.setY(y);
	}


	public List<List<String>> getArbre()
	{
		List<List<String>> arbre = new ArrayList<>();

		for (Class c : this.diagramme.getEnsClass())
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
		new controleur();
	}
}