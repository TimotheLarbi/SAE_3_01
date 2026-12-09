package metier;

import Controleur.Controleur;

public class Pile 
{
	private String[]   pile;
	private int        nbrElementPile;
	private Controleur ctrl;

	public Pile(Controleur ctrl) 
	{
		this.pile           = new String[100];
		this.nbrElementPile = 0;
		this.ctrl           = ctrl;
	}

	public void vider()
	{
		this.pile           = new String[100];
		this.nbrElementPile = 0;
	}

	public boolean estVide()
	{
		return this.nbrElementPile == 0;
	}

	public void empiler(String res)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pile[this.nbrElementPile] = res;
			this.nbrElementPile++;
		}
	}

	public boolean depiler()
	{
		if (this.estVide())
			return false;

		String res = this.pile[this.nbrElementPile - 1];

		if (this.estActionValide(res))
		{
			this.decomposeur(res);
			this.nbrElementPile--;
			this.pile[this.nbrElementPile] = null;
			return true;
		}
		return false;
	}

	private boolean estActionValide(String res)
	{
		if (res == null || res.isEmpty())
			return false;

		String[] parties = res.split(";");

		if (parties.length < 2)
			return false;

		return switch (parties[0])
		{
			case "ajouterClasse", "ajouterLien", "supprimerLien"         -> parties.length >= 2;
			case "ajouterMethode", "ajouterAttribut", "modifierClasse"     -> parties.length >= 3;
			case "deplacerClasse", "modifierAttribut", "modifierMethode"   -> parties.length >= 4;
			case "supprimerAttribut"                                       -> parties.length >= 8;
			case "supprimerMethode"                                        -> parties.length >= 10;
			case "supprimerClasse"                                         -> parties.length >= 9;
			default                                                        -> false;
		};
	}

	private void decomposeur(String res)
	{
		if (res == null || res.isEmpty())
			return;

		String[] parties = res.split(";");

		switch (parties[0])
		{
			case "ajouterClasse" -> 
			{
				Classe c = this.ctrl.getIdClasse(parties[1]);
				if (c != null)
					this.ctrl.supprimerClasseSansEmpiler(c);
			}
			case "ajouterMethode" -> 
			{
				Classe c = this.ctrl.getIdClasse(parties[1]);
				if (c != null)
				{
					for (int i = 0; i < c.getNbMethode(); i++)
					{
						if (c.getMethode(i).getNomString().equals(parties[2]))
						{
							this.ctrl.supprimerMethodeSansEmpiler(c, c.getMethode(i));
							break;
						}
					}
				}
			}
			case "ajouterAttribut" -> 
			{
				Classe c = this.ctrl.getIdClasse(parties[1]);
				if (c != null)
				{
					for (int i = 0; i < c.getNbAttribut(); i++)
					{
						if (c.getAttribut(i).getNomAttribut().equals(parties[2]))
						{
							this.ctrl.supprimerAttributSansEmpiler(c, c.getAttribut(i));
							break;
						}
					}
				}
			}
			case "ajouterLien" -> 
			{
			}
			case "supprimerClasse" -> 
			{
				String  id                = parties[1];
				String  nom               = parties[2];
				String  stereotype        = parties[3].equals("null") ? null : parties[3];
				boolean estAbstraite      = Boolean.parseBoolean(parties[4]);
				int     x                 = Integer.parseInt(parties[5]);
				int     y                 = Integer.parseInt(parties[6]);
				boolean afficherAttributs = Boolean.parseBoolean(parties[7]);
				boolean afficherMethodes  = Boolean.parseBoolean(parties[8]);

				Classe c = new Classe(id, nom, stereotype, estAbstraite, x, y, afficherAttributs, afficherMethodes);
				this.ctrl.ajouterClasseSansEmpiler(c);
			}
			case "supprimerMethode" -> 
			{
				Classe c = this.ctrl.getIdClasse(parties[1]);
				if (c != null)
				{
					String[] params = parties[4].equals("vide") ? new String[0] : parties[4].split(",");
					Methode m = new Methode(
						parties[2],
						parties[3],
						params,
						parties[5].equals("null") ? null : parties[5],
						Integer.parseInt(parties[6]),
						Boolean.parseBoolean(parties[7]),
						Boolean.parseBoolean(parties[8]),
						Boolean.parseBoolean(parties[9])
					);
					this.ctrl.ajouterMethodeSansEmpiler(c, m);
				}
			}
			case "supprimerAttribut" -> 
			{
				Classe c = this.ctrl.getIdClasse(parties[1]);
				if (c != null)
				{
					Attribut a = new Attribut(
						parties[2],
						parties[3],
						parties[4],
						Boolean.parseBoolean(parties[5]),
						Boolean.parseBoolean(parties[6]),
						Boolean.parseBoolean(parties[7])
					);
					this.ctrl.ajouterAttributSansEmpiler(c, a);
				}
			}
			case "supprimerLien" -> 
			{
			}
			case "deplacerClasse" -> 
			{
				Classe c = this.ctrl.getIdClasse(parties[1]);
				int    x = Integer.parseInt(parties[2]);
				int    y = Integer.parseInt(parties[3]);

				if (c != null)
					this.ctrl.deplacerClasseSansEmpiler(c, x, y);
			}
			case "modifierAttribut" -> 
			{
				int indiceClasse   = Integer.parseInt(parties[1]);
				int indiceAttribut = Integer.parseInt(parties[2]);
				this.ctrl.modifierAttributSansEmpiler(indiceClasse, indiceAttribut, parties[3]);
			}
			case "modifierMethode" -> 
			{
				int indiceClasse  = Integer.parseInt(parties[1]);
				int indiceMethode = Integer.parseInt(parties[2]);
				this.ctrl.modifierMethodeSansEmpiler(indiceClasse, indiceMethode, parties[3]);
			}
			case "modifierClasse" -> 
			{
				int indiceClasse = Integer.parseInt(parties[1]);
				this.ctrl.modifierClasseSansEmpiler(indiceClasse, parties[2]);
			}
			default -> System.err.println("Action inconnue : " + parties[0]);
		}
	}
}