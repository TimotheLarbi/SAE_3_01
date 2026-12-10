package metier;

import javax.swing.Action;

import Controleur.Controleur;

public class Pile 
{
	private Controleur ctrl;

	private String[]   pile;
	private int        nbrElementPile;

	private Classe[]   pileClasse;
	private int        nbrElementPileClasse;

	private Methode[]  pileMethode;
	private int        nbrElementPileMethode;

	private Attribut[] pileAttribut;
	private int        nbrElementPileAttribut;
	

	public Pile(Controleur ctrl) 
	{
		this.ctrl           = ctrl;

		this.pile                   = new String[100];
		this.nbrElementPile         = 0;

		this.pileClasse             = new Classe[100];
		this.nbrElementPileClasse   = 0;

		this.pileMethode            = new Methode[100];
		this.nbrElementPileMethode  = 0;

		this.pileAttribut           = new Attribut[100];
		this.nbrElementPileAttribut = 0;
	}

	public void vider()
	{
		this.pile                   = new String[100];
		this.nbrElementPile         = 0;

		this.pileClasse             = new Classe[100];
		this.nbrElementPileClasse   = 0;

		this.pileMethode            = new Methode[100];
		this.nbrElementPileMethode  = 0;

		this.pileAttribut           = new Attribut[100];
		this.nbrElementPileAttribut = 0;
	}

	public boolean estVide()
	{
		return this.nbrElementPile == 0;
	}

	/*------------------*
	 * Empiler          *
	 *------------------*/

	public void empiler(String action, Classe classe)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileClasse[this.nbrElementPileClasse] = classe;
			this.nbrElementPileClasse++;
			this.empiler(action);
		}
	}

	public void empiler(String action, Methode methode)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileMethode[this.nbrElementPileMethode] = methode;
			this.nbrElementPileMethode++;
			this.empiler(action);
		}
	}

	public void empiler(String action, Attribut attribut)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileAttribut[this.nbrElementPileAttribut] = attribut;
			this.nbrElementPileAttribut++;
			this.empiler(action);
		}
	}

	public void empiler(String str)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pile[this.nbrElementPile] = str;
			this.nbrElementPile++;
		}
	}

	/*------------------*
	 * Dépiler
	 *-----------------*/

	public boolean depiler()
	{
		if (this.estVide())
			return false;

		this.nbrElementPile--;
		String str = this.pile[this.nbrElementPile];
		this.pile[this.nbrElementPile] = null;

		String[] parts = str.split(";");

		switch (parts[0])
		{
			case "AJOUT_CLASSE" ->
			{
				Classe c = this.depilerClasse();
				if (c != null)
					this.ctrl.supprimerClasseSansEmpiler(c);
			}
			case "SUPPR_CLASSE" ->
			{
				Classe c = this.depilerClasse();
				if (c != null)
					this.ctrl.ajouterClasseSansEmpiler(c);
			}
			case "AJOUT_METHODE" ->
			{
				Methode m = this.depilerMethode();
				Classe  c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && m != null)
					this.ctrl.supprimerMethodeSansEmpiler(c, m);
			}
			case "SUPPR_METHODE" ->
			{
				Methode m = this.depilerMethode();
				Classe  c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && m != null)
					this.ctrl.ajouterMethodeSansEmpiler(c, m);
			}
			case "AJOUT_ATTRIBUT" ->
			{
				Attribut a = this.depilerAttribut();
				Classe   c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && a != null)
					this.ctrl.supprimerAttributSansEmpiler(c, a);
			}
			case "SUPPR_ATTRIBUT" ->
			{
				Attribut a = this.depilerAttribut();
				Classe   c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && a != null)
					this.ctrl.ajouterAttributSansEmpiler(c, a);
			}
			case "DEPLACER_CLASSE" ->
			{
				Classe c = this.ctrl.getIdClasse(parts[1]);
				if (c != null)
					this.ctrl.deplacerClasseSansEmpiler(c, Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
			}
			case "MODIFIER_CLASSE" ->
			{
				String ancienNom = parts.length > 2 ? parts[2] : "";
				this.ctrl.modifierClasseSansEmpiler(Integer.parseInt(parts[1]), ancienNom);
			}
			default ->
			{
				return false;
			}
		}

		return true;
	}
	private Classe depilerClasse()
	{
		if (this.nbrElementPileClasse == 0)
			return null;

		this.nbrElementPileClasse--;
		Classe c = this.pileClasse[this.nbrElementPileClasse];
		this.pileClasse[this.nbrElementPileClasse] = null;
		return c;
	}

	private Methode depilerMethode()
	{
		if (this.nbrElementPileMethode == 0)
			return null;

		this.nbrElementPileMethode--;
		Methode m = this.pileMethode[this.nbrElementPileMethode];
		this.pileMethode[this.nbrElementPileMethode] = null;
		return m;
	}

	private Attribut depilerAttribut()
	{
		if (this.nbrElementPileAttribut == 0)
			return null;

		this.nbrElementPileAttribut--;
		Attribut a = this.pileAttribut[this.nbrElementPileAttribut];
		this.pileAttribut[this.nbrElementPileAttribut] = null;
		return a;
	}
}