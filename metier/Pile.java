package metier;

import Controleur.Controleur;

import java.util.List;

public class Pile 
{
	private Controleur ctrl;

	private Object[][] pile;
	private int        nbrElementPile;

	private Runnable[] pileRefaire;
	private int        nbrElementPileRefaire;
	private boolean    refaireEnCours;

	public Pile(Controleur ctrl) 
	{
		this.ctrl = ctrl;
		this.vider();
	}

	public void vider()
	{
		this.pile           = new Object[100][6];
		this.nbrElementPile = 0;

		this.refaireEnCours = false;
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

	private void empilerLigne(String action, Object c, Attribut a, Methode m, Lien l, Lien l2)
	{
		if (this.nbrElementPile < this.pile.length)
		{
			if (!this.refaireEnCours)
				this.viderRefaire();

			this.pile[this.nbrElementPile] = new Object[] { action, c, a, m, l, l2 };
			this.nbrElementPile++;
		}
	}

	public void empiler(String str)
	{
		this.empilerLigne(str, null, null, null, null, null);
	}

	public void empiler(String action, Classe classe)
	{
		this.empilerLigne(action, classe, null, null, null, null);
	}

	public void empiler(String action, Classe classe, Methode methode)
	{
		this.empilerLigne(action, classe, null, methode, null, null);
	}

	public void empiler(String action, Classe classe, Attribut attribut)
	{
		this.empilerLigne(action, classe, attribut, null, null, null);
	}

	public void empiler(String action, Lien lien)
	{
		this.empilerLigne(action, null, null, null, lien, null);
	}

	public void empilerGroupe(int nbActions)
	{
		this.empiler("GROUPE;" + nbActions);
	}

	public void empilerRemplacementLien(Lien ancien, Lien nouveau)
	{
		this.empilerLigne("REMPLACER_LIEN", null, null, null, ancien, nouveau);
	}

	public void empilerGroupeAttribut(String action, List<Attribut> attributs)
	{
		this.empilerLigne(action, attributs, null, null, null, null);
	}

	public void empilerGroupeMethode(String action, List<Methode> methodes)
	{
		this.empilerLigne(action, methodes, null, null, null, null);
	}

	public void empilerGroupeLien(String action, List<Lien> liens)
	{
		this.empilerLigne(action, liens, null, null, null, null);
	}

	/*------------------*
	 * Dépiler          *
	 *------------------*/

	@SuppressWarnings("unchecked")
	public boolean depiler()
	{
		if (this.estVide())
			return false;

		this.nbrElementPile--;
		Object[] ensAction = this.pile[this.nbrElementPile];
		this.pile[this.nbrElementPile] = null;

		String   str   = (String) ensAction[0];
		String[] parts = str.split(";");

		switch (parts[0])
		{
			case "AJOUT_CLASSE" ->
			{
				Classe c = (Classe) ensAction[1];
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
				Classe c = (Classe) ensAction[1];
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
				Classe  c = (Classe)  ensAction[1];
				Methode m = (Methode) ensAction[3];

				if (c != null && m != null)
				{
					this.ctrl.supprimerMethodeSansEmpiler(c, m);

					this.empilerRefaire(() ->
					{
						this.ctrl.ajouterMethodeSansEmpiler(c, m);
						this.empiler(str, c, m);
					});
				}
			}
			case "SUPPR_METHODE" ->
			{
				Classe  c = (Classe)  ensAction[1];
				Methode m = (Methode) ensAction[3];

				if (c != null && m != null)
				{
					this.ctrl.ajouterMethodeSansEmpiler(c, m);

					this.empilerRefaire(() ->
					{
						this.ctrl.supprimerMethodeSansEmpiler(c, m);
						this.empiler(str, c, m);
					});
				}
			}
			case "AJOUT_ATTRIBUT" ->
			{
				Classe   c = (Classe)   ensAction[1];
				Attribut a = (Attribut) ensAction[2];

				if (c != null && a != null)
				{
					this.ctrl.supprimerAttributSansEmpiler(c, a);

					this.empilerRefaire(() ->
					{
						this.ctrl.ajouterAttributSansEmpiler(c, a);
						this.empiler(str, c, a);
					});
				}
			}
			case "SUPPR_ATTRIBUT" ->
			{
				Classe   c = (Classe)   ensAction[1];
				Attribut a = (Attribut) ensAction[2];

				if (c != null && a != null)
				{
					this.ctrl.ajouterAttributSansEmpiler(c, a);

					this.empilerRefaire(() ->
					{
						this.ctrl.supprimerAttributSansEmpiler(c, a);
						this.empiler(str, c, a);
					});
				}
			}
			case "DEPLACER_CLASSE" ->
			{
				Classe c = (Classe) ensAction[1];

				if (c != null)
				{
					int xActuel = c.getX();
					int yActuel = c.getY();

					int ancienX = Integer.parseInt(parts[parts.length - 2]);
					int ancienY = Integer.parseInt(parts[parts.length - 1]);

					this.ctrl.deplacerClasseSansEmpiler(c, ancienX, ancienY);

					this.empilerRefaire(() ->
					{
						this.ctrl.deplacerClasseSansEmpiler(c, xActuel, yActuel);
						this.empiler(str, c);
					});
				}
			}
			case "MODIFIER_CLASSE" ->
			{
				Classe c = (Classe) ensAction[1];

				if (c != null)
				{
					String nomActuel = c.getNom();
					String ancienNom = parts[parts.length - 1];

					this.ctrl.modifierClasseSansEmpiler(c, ancienNom);

					this.empilerRefaire(() ->
					{
						this.ctrl.modifierClasseSansEmpiler(c, nomActuel);
						this.empiler(str, c);
					});
				}
			}
			case "MODIFIER_ATTRIBUT" ->
			{
				Classe   c = (Classe)   ensAction[1];
				Attribut a = (Attribut) ensAction[2];

				if (c != null && a != null)
				{
					if (parts[1].equals("MODIF_NOM_ATTRIBUT"))
					{
						String nomActuel = a.getNomAttribut();
						String ancienNom = parts[parts.length - 1];

						this.ctrl.modifierAttributSansEmpiler(c, a, ancienNom);

						this.empilerRefaire(() ->
						{
							this.ctrl.modifierAttributSansEmpiler(c, a, nomActuel);
							this.empiler(str, c, a);
						});
					}
					if (parts[1].equals("MODIF_VISU_ATTRIBUT"))
					{
						boolean visible = Boolean.parseBoolean(parts[parts.length - 1]);
						this.ctrl.setVisibiliteAttributSansEmpiler(c, a, !visible);

						this.empilerRefaire(() ->
						{
							this.ctrl.setVisibiliteAttributSansEmpiler(c, a, visible);
							this.empiler(str, c, a);
						});
					}
				}
			}
			case "MODIFIER_METHODE" ->
			{
				Classe  c = (Classe)  ensAction[1];
				Methode m = (Methode) ensAction[3];

				if (c != null && m != null)
				{
					if (parts[1].equals("MODIF_NOM_METHODE"))
					{
						String nomActuel = m.getNomString();
						String ancienNom = parts[parts.length - 1];

						this.ctrl.modifierMethodeSansEmpiler(c, m, ancienNom);

						this.empilerRefaire(() ->
						{
							this.ctrl.modifierMethodeSansEmpiler(c, m, nomActuel);
							this.empiler(str, c, m);
						});
					}
					if (parts[1].equals("MODIF_VISU_METH"))
					{
						boolean visible = Boolean.parseBoolean(parts[parts.length - 1]);
						this.ctrl.setVisibiliteMethodeSansEmpiler(c, m, !visible);

						this.empilerRefaire(() ->
						{
							this.ctrl.setVisibiliteMethodeSansEmpiler(c, m, visible);
							this.empiler(str, c, m);
						});
					}
				}
			}
			case "VISU_TOUS_ATTRIBUTS" ->
			{
				List<Attribut> attributs = (List<Attribut>) ensAction[1];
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
				List<Methode> methodes = (List<Methode>) ensAction[1];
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
				List<Lien> liens   = (List<Lien>) ensAction[1];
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
				Lien l = (Lien) ensAction[4];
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
				Lien l = (Lien) ensAction[4];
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
				Lien ancien  = (Lien) ensAction[4];
				Lien nouveau = (Lien) ensAction[5];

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
				Classe c    = (Classe) ensAction[1];
				Lien   lien = (Lien)   ensAction[4];

				if (c != null)
					this.ctrl.ajouterClasseSansEmpiler(c);
				if (lien != null)
					this.ctrl.ajouterLienSansEmpiler(lien);
			}
			default ->
			{
				return false;
			}
		}

		return true;
	}

	/*------------------*
	 * Refaire          *
	 *------------------*/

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
}