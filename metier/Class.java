package metier;

import java.util.ArrayList;

public class Class 
{
	private String              nom;
	private ArrayList<Methode>  methode;
	private ArrayList<Attribut> attribut;

	public Class(String nom)
	{
		this.nom      = nom;
		this.methode  = new ArrayList<Methode> ();
		this.attribut = new ArrayList<Attribut>();
	}

	public String   getNom()                { return this.nom;                  }
	public Methode  getMethode (int indice) { return this.methode .get(indice); }
	public Attribut getAttribut(int indice) { return this.attribut.get(indice); }
	public int      getNbMethode()          { return this.methode .size();      }
	public int      getNbAttribut()         { return this.attribut.size();      }

	public void ajouterMethode(Methode methode)
	{
		this.methode.add(methode);
	}

	public void supprimerMethode(Methode methode)
	{
		this.methode.remove(methode);
	}

	public void ajouterAttribut(Attribut attribut)
	{
		this.attribut.add(attribut);
	}

	public void supprimerAttribut(Attribut attribut)
	{
		this.attribut.remove(attribut);
	}
}
