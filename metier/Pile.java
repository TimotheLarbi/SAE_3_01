package metier;

import Controleur.Controleur;

import java.util.ArrayList;
import java.util.List;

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

	private Lien[]     pileLien; 
	private int        nbrElementPileLien ;

	private ArrayList<List<Attribut>> pileGroupeAttribut;
	private ArrayList<List<Methode>>  pileGroupeMethode;
	private ArrayList<List<Lien>>     pileGroupeLien;

	private Runnable[] pileRefaire;
	private int        nbrElementPileRefaire;
	private boolean    refaireEnCours;
	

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
		
		this.pileLien               = new Lien[100];
		this.nbrElementPileLien     = 0;

		this.pileGroupeAttribut     = new ArrayList<List<Attribut>>();
		this.pileGroupeMethode      = new ArrayList<List<Methode>>();
		this.pileGroupeLien         = new ArrayList<List<Lien>>();

		this.refaireEnCours         = false;
		this.viderRefaire();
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

		this.pileLien               = new Lien[100];
		this.nbrElementPileLien     = 0;

		this.pileGroupeAttribut     = new ArrayList<List<Attribut>>();
		this.pileGroupeMethode      = new ArrayList<List<Methode>>();
		this.pileGroupeLien         = new ArrayList<List<Lien>>();

		this.refaireEnCours         = false;
		this.viderRefaire();
	}

	public boolean estVide()
	{
		return this.nbrElementPile == 0;
	}

	public boolean peutRefaire()
	{
		return this.nbrElementPileRefaire > 0;
	}

	private void viderRefaire()
	{
		this.pileRefaire           = new Runnable[100];
		this.nbrElementPileRefaire = 0;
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
			if (!this.refaireEnCours)
				this.viderRefaire();

			this.pile[this.nbrElementPile] = str;
			this.nbrElementPile++;
		}
	}

	public void empiler(String action, Lien lien )
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileLien[this.nbrElementPileLien] = lien;
			this.nbrElementPileLien++;
			this.empiler(action);
		}
	}

	public void empilerGroupe(int nbActions)
	{
		this.empiler("GROUPE;" + nbActions);
	}

	public void empilerRemplacementLien(Lien ancien, Lien nouveau)
	{
		if (this.nbrElementPile < this.pile.length && this.nbrElementPileLien + 1 < this.pileLien.length)
		{
			this.pileLien[this.nbrElementPileLien]     = ancien;
			this.pileLien[this.nbrElementPileLien + 1] = nouveau;
			this.nbrElementPileLien += 2;
			this.empiler("REMPLACER_LIEN");
		}
	}

	public void empilerGroupeAttribut(String action, List<Attribut> attributs)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileGroupeAttribut.add(attributs);
			this.empiler(action);
		}
	}

	public void empilerGroupeMethode(String action, List<Methode> methodes)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileGroupeMethode.add(methodes);
			this.empiler(action);
		}
	}

	public void empilerGroupeLien(String action, List<Lien> liens)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			this.pileGroupeLien.add(liens);
			this.empiler(action);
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
				{
					this.ctrl.supprimerClasseSansEmpiler(c);

					this.empilerRefaire(() ->
					{
						this.ctrl.ajouterClasseSansEmpiler(c);
						this.empiler(str, c);
					});
				}
			}
			case "SUPPR_CLASSE" ->
			{
				Classe c = this.depilerClasse();
				if (c != null)
					this.ctrl.ajouterClasseSansEmpiler(c);

				int nbLiens = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
				for (int i = 0; i < nbLiens; i++)
					this.depiler();

				if (c != null)
				{
					this.empilerRefaire(() ->
					{
						for (int i = 0; i < nbLiens; i++)
							this.refaire();

						this.ctrl.supprimerClasseSansEmpiler(c);
						this.empiler(str, c);
					});
				}
			}
			case "AJOUT_METHODE" ->
			{
				Methode m = this.depilerMethode();
				Classe  c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && m != null)
				{
					this.ctrl.supprimerMethodeSansEmpiler(c, m);

					this.empilerRefaire(() ->
					{
						this.ctrl.ajouterMethodeSansEmpiler(c, m);
						this.empiler(str, m);
					});
				}
			}
			case "SUPPR_METHODE" ->
			{
				Methode m = this.depilerMethode();
				Classe  c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && m != null)
				{
					this.ctrl.ajouterMethodeSansEmpiler(c, m);

					this.empilerRefaire(() ->
					{
						this.ctrl.supprimerMethodeSansEmpiler(c, m);
						this.empiler(str, m);
					});
				}
			}
			case "AJOUT_ATTRIBUT" ->
			{
				Attribut a = this.depilerAttribut();
				Classe   c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && a != null)
				{
					this.ctrl.supprimerAttributSansEmpiler(c, a);

					this.empilerRefaire(() ->
					{
						this.ctrl.ajouterAttributSansEmpiler(c, a);
						this.empiler(str, a);
					});
				}
			}
			case "SUPPR_ATTRIBUT" ->
			{
				Attribut a = this.depilerAttribut();
				Classe   c = this.ctrl.getIdClasse(parts[1]);
				if (c != null && a != null)
				{
					this.ctrl.ajouterAttributSansEmpiler(c, a);

					this.empilerRefaire(() ->
					{
						this.ctrl.supprimerAttributSansEmpiler(c, a);
						this.empiler(str, a);
					});
				}
			}
			case "DEPLACER_CLASSE" ->
			{
				Classe c = this.ctrl.getIdClasse(parts[1]);
				if (c != null)
				{
					int xActuel = c.getX();
					int yActuel = c.getY();

					this.ctrl.deplacerClasseSansEmpiler(c, Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));

					this.empilerRefaire(() ->
					{
						this.ctrl.deplacerClasseSansEmpiler(c, xActuel, yActuel);
						this.empiler(str);
					});
				}
			}


			case "MODIFIER_CLASSE" ->
			{
				int    indice    = Integer.parseInt(parts[1]);
				String nomActuel = this.ctrl.getNomClasse(indice);

				this.ctrl.modifierClasseSansEmpiler(indice, parts[2]);

				this.empilerRefaire(() ->
				{
					this.ctrl.modifierClasseSansEmpiler(indice, nomActuel);
					this.empiler(str);
				});
			}
			case "MODIFIER_ATTRIBUT" ->
			{
				int indiceClasse    = Integer.parseInt(parts[2]);
				int indiceAttribut  = Integer.parseInt(parts[3]);

				Classe c = this.ctrl.getDiagramme().getClasse(indiceClasse) ;

				if ( parts[1].equals( "MODIF_NOM_ATTRIBUT" ) )
				{
					String nomActuel = this.ctrl.getNomAttribut(indiceClasse, indiceAttribut);

					this.ctrl.modifierAttributSansEmpiler(c, indiceAttribut, parts[4]);

					this.empilerRefaire(() ->
					{
						this.ctrl.modifierAttributSansEmpiler(c, indiceAttribut, nomActuel);
						this.empiler(str);
					});
				}

				if ( parts[1] .equals( "MODIF_VISU_ATTRIBUT" ) )
				{
					boolean visible = Boolean.parseBoolean(parts[4]);

					this.ctrl.setVisibiliteAttributSansEmpiler(c, indiceAttribut, !visible);

					this.empilerRefaire(() ->
					{
						this.ctrl.setVisibiliteAttributSansEmpiler(c, indiceAttribut, visible);
						this.empiler(str);
					});
				}
			}
			case "MODIFIER_METHODE" ->
			{
				int indiceClasse   = Integer.parseInt(parts[2]);
				int indiceMethode  = Integer.parseInt(parts[3]);

				if ( parts[1] .equals( "MODIF_NOM_METHODE" ) )
				{
					String nomActuel = this.ctrl.getNomMethode(indiceClasse, indiceMethode);

					this.ctrl.modifierMethodeSansEmpiler(indiceClasse, indiceMethode, parts[4]);

					this.empilerRefaire(() ->
					{
						this.ctrl.modifierMethodeSansEmpiler(indiceClasse, indiceMethode, nomActuel);
						this.empiler(str);
					});
				}

				if ( parts[1] .equals ( "MODIF_VISU_METH" ) )
				{
					boolean visible = Boolean.parseBoolean(parts[4]);

					this.ctrl.setVisibiliteMethodeSansEmpiler(indiceClasse, indiceMethode, !visible);

					this.empilerRefaire(() ->
					{
						this.ctrl.setVisibiliteMethodeSansEmpiler(indiceClasse, indiceMethode, visible);
						this.empiler(str);
					});
				}
			}

			case "VISU_TOUS_ATTRIBUTS" ->
			{
				List<Attribut> attributs = this.depilerGroupeAttribut();
				boolean        visible   = Boolean.parseBoolean(parts[1]);

				if (attributs != null)
				{
					this.ctrl.setVisibiliteAttributsSansEmpiler(attributs, !visible);

					this.empilerRefaire(() ->
					{
						this.ctrl.setVisibiliteAttributsSansEmpiler(attributs, visible);
						this.empilerGroupeAttribut(str, attributs);
					});
				}
			}
			case "VISU_TOUS_METHODES" ->
			{
				List<Methode> methodes = this.depilerGroupeMethode();
				boolean       visible  = Boolean.parseBoolean(parts[1]);

				if (methodes != null)
				{
					this.ctrl.setVisibiliteMethodesSansEmpiler(methodes, !visible);

					this.empilerRefaire(() ->
					{
						this.ctrl.setVisibiliteMethodesSansEmpiler(methodes, visible);
						this.empilerGroupeMethode(str, methodes);
					});
				}
			}
			case "VISU_TOUS_LIENS" ->
			{
				List<Lien> liens   = this.depilerGroupeLien();
				boolean    visible = Boolean.parseBoolean(parts[1]);

				if (liens != null)
				{
					this.ctrl.setVisibiliteLiensSansEmpiler(liens, !visible);

					this.empilerRefaire(() ->
					{
						this.ctrl.setVisibiliteLiensSansEmpiler(liens, visible);
						this.empilerGroupeLien(str, liens);
					});
				}
			}
			case "AJOUT_LIEN" ->
			{
				Lien l = this.depilerLien();
				if (l != null)
				{
					this.ctrl.supprimerLienSansEmpiler(l);

					this.empilerRefaire(() ->
					{
						this.ctrl.ajouterLienSansEmpiler(l);
						this.empiler(str, l);
					});
				}
			}
			case "SUPPR_LIEN" ->
			{
				Lien l = this.depilerLien();
				if (l != null)
				{
					int indice = parts.length > 1 ? Integer.parseInt(parts[1]) : Integer.MAX_VALUE;

					this.ctrl.ajouterLienSansEmpiler(l, indice);

					this.empilerRefaire(() ->
					{
						this.ctrl.supprimerLienSansEmpiler(l);
						this.empiler(str, l);
					});
				}
			}
			case "REMPLACER_LIEN" ->
			{
				Lien nouveau = this.depilerLien();
				Lien ancien  = this.depilerLien();
				if (nouveau != null && ancien != null)
				{
					this.ctrl.remplacerLienSansEmpiler(nouveau, ancien);

					this.empilerRefaire(() ->
					{
						this.ctrl.remplacerLienSansEmpiler(ancien, nouveau);
						this.empilerRemplacementLien(ancien, nouveau);
					});
				}
			}
			case "GROUPE" ->
			{
				int nbActions = Integer.parseInt(parts[1]);

				for (int i = 0; i < nbActions; i++)
					this.depiler();

				this.empilerRefaire(() ->
				{
					for (int i = 0; i < nbActions; i++)
						this.refaire();

					this.empiler(str);
				});
			}
			case "SUPPR_CLASSE_et_LIEN" ->
			{
				Classe c    = this.depilerClasse();
				Lien   lien = this.depilerLien();
				if (c != null)
					this.ctrl.ajouterClasseSansEmpiler(c);
				if (lien != null)
					this.ctrl.ajouterLienSansEmpiler(lien); // SansEmpiler pour éviter de ré-empiler
			}
			default ->
			{
				return false;
			}
		}

		return true;
	}

	/*------------------*
	 * Refaire
	 *-----------------*/

	public boolean refaire()
	{
		if (!this.peutRefaire())
			return false;

		this.nbrElementPileRefaire--;
		Runnable action = this.pileRefaire[this.nbrElementPileRefaire];
		this.pileRefaire[this.nbrElementPileRefaire] = null;

		boolean avant = this.refaireEnCours;

		this.refaireEnCours = true;
		action.run();
		this.refaireEnCours = avant;

		return true;
	}

	private void empilerRefaire(Runnable action)
	{
		if (this.nbrElementPileRefaire < this.pileRefaire.length)
		{
			this.pileRefaire[this.nbrElementPileRefaire] = action;
			this.nbrElementPileRefaire++;
		}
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

	private Methode  depilerMethode()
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
	private List<Attribut> depilerGroupeAttribut()
	{
		if (this.pileGroupeAttribut.isEmpty())
			return null;

		return this.pileGroupeAttribut.remove(this.pileGroupeAttribut.size() - 1);
	}

	private List<Methode> depilerGroupeMethode()
	{
		if (this.pileGroupeMethode.isEmpty())
			return null;

		return this.pileGroupeMethode.remove(this.pileGroupeMethode.size() - 1);
	}

	private List<Lien> depilerGroupeLien()
	{
		if (this.pileGroupeLien.isEmpty())
			return null;

		return this.pileGroupeLien.remove(this.pileGroupeLien.size() - 1);
	}

	private Lien     depilerLien()
	{
		if (this.nbrElementPileLien == 0)
			return null;

		this.nbrElementPileLien--;
		Lien l = this.pileLien[this.nbrElementPileLien];
		this.pileLien[this.nbrElementPileLien] = null;
		return l;
	}
}