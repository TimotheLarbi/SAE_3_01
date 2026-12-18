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
	public static final int STYLE_SOULIGNE = 1;

	private Frame      frame;
    private Diagramme  diagramme;
	private LecteurXML lecteur;

	private File    fichierCourant;
	private Pile    pile ;
	private ExportPDF exportPDF = new ExportPDF();

	//private Classe  classeSelectionnee;
	private List<Classe> classesSelectionnees;
	private int     indiceLienSelectionne = -1;
	private List<Lien> liensMasques = new ArrayList<Lien>();
	private int     nbParametresMax = 0;

	public Controleur()
	{
		this.diagramme = new Diagramme(null) ;

		this.frame   = new Frame(this);

		this.lecteur = new LecteurXML();
		this.pile    = new Pile( this ) ;

		this.classesSelectionnees = new ArrayList<Classe>();

	}

	/*------------------* 
	 *  Guetters
	 *-----------------*/

	public Pile               getPile                 ()           { return this.pile;                                                                                                       }
	public File               getFichierCourant       ()           { return this.fichierCourant;                                                                                             }
	public Diagramme          getDiagramme            ()           { return this.diagramme;                                                                                                  }
	//public Classe             getClasseSelectionnee   ()           { return this.classeSelectionnee;                                                                                         }
	public Classe             getClasseSelectionne    (int indice) { return this.classesSelectionnees.get(indice);                                                                           }
	public int                getNbClasseSelectionnee()            { return this.classesSelectionnees.size();                                                                                }
	public Classe             getIdClasse             (String i  ) { return this.diagramme.getClasseParId(i) ;                                                                               }
	public int                getNbClasse             ()           { return this.diagramme.getEnsClasse().size();                                                                            }
	public int                getXClasse              (int indice) { return this.diagramme.getClasse(indice).getX();                                                                         }
	public int                getYClasse              (int indice) { return this.diagramme.getClasse(indice).getY();                                                                         }
	public int                getLargeurClasse        (int indice) { return this.diagramme.getClasse(indice).getLargeur();                                                                   }
	public int                getHauteurClasse        (int indice) { return this.diagramme.getClasse(indice).getHauteur();                                                                   }
	public String             getNomClasse            (int indice) { return this.diagramme.getClasse(indice).getNom();                                                                       }
	public String             getNomDiagramme         ()           { return this.diagramme.getNom();                                                                                         }
	//public int                getIndiceClasseSelectionnee()        { return this.diagramme.getEnsClasse().indexOf(this.classeSelectionnee);                                                   }
	public int getIndClasseSelectionnee(int indice)
	{
		if (this.classesSelectionnees == null || indice < 0 || indice >= this.classesSelectionnees.size())
			return -1;

		return this.diagramme.getEnsClasse().indexOf(this.classesSelectionnees.get(indice));
	}
	public boolean            estClasseSelectionnee   (int indice) { return this.classesSelectionnees.contains(this.diagramme.getClasse(indice));                                            }
	public int                getNbAttribut           (int indiceClasse) { return this.diagramme.getClasse(indiceClasse).getNbAttribut();                                                    }
	public int                getNbMethode            (int indiceClasse) { return this.diagramme.getClasse(indiceClasse).getNbMethode();                                                     }
	public int                getNbParametre          (int indiceClasse, int indiceMethode) { return this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode).getNbParametre();      }
	public String             getNomAttribut          (int indiceClasse, int indiceAttribut) { return this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut).getNomAttribut();   }
	public String             getTypeAttribut         (int indiceClasse, int indiceAttribut) { return this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut).getRetourAttribut();}
	public String             getNomMethode           (int indiceClasse, int indiceMethode) { return this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode).getNomString();        }
	public String             getRetourMethode        (int indiceClasse, int indiceMethode) { return this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode).getRetourMethode();    }
	public String             getParametreMethode     (int indiceClasse, int indiceMethode, int indiceParametre) { return this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode).getStringParametre(indiceParametre); }
	public boolean            estAttributVisible      (int indiceClasse, int indiceAttribut) { return this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut).estVisible();    }
	public boolean            estMethodeVisible       (int indiceClasse, int indiceMethode) { return this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode).estVisible();          }
	public int                getIndiceSourceLien     (int indice) { return this.diagramme.getEnsClasse().indexOf(this.diagramme.getEnsChemins().get(indice).getLien().source());            }
	public int                getIndiceCibleLien      (int indice) { return this.diagramme.getEnsClasse().indexOf(this.diagramme.getEnsChemins().get(indice).getLien().cible());             }
	public int                getIndiceLienSelectionne()           { return this.indiceLienSelectionne;                                                                                      }
	public String             getMultSourceLien       (int indice) { return this.texteLien(this.diagramme.getEnsChemins().get(indice).getLien().multSource());                               }
	public String             getMultCibleLien        (int indice) { return this.texteLien(this.diagramme.getEnsChemins().get(indice).getLien().multCible());                                }
	public String             getRoleSourceLien       (int indice) { return this.texteLien(this.diagramme.getEnsChemins().get(indice).getLien().roleSource());                               }
	public String             getRoleCibleLien        (int indice) { return this.texteLien(this.diagramme.getEnsChemins().get(indice).getLien().roleCible());                                }
	public int                getIndiceAssociationLien(int indice) { return this.diagramme.getEnsClasse().indexOf(this.diagramme.getEnsChemins().get(indice).getLien().classeAssociation()); }
	public String[]           getTypesLien            ()           { return this.nomsEnum(EnumTypeLien.values());                                                                            }
	public String[]           getSensPossibles        ()           { return this.nomsEnum(EnumSens.values());                                                                                }
	public int    			  getNbLien       ()           { return this.diagramme.getEnsLiens().size();                                                                                     }
	public String             getNomSourceLien(int indice) { return this.diagramme.getEnsLiens().get(indice).source().getNom();                                                              }
	public String             getNomCibleLien (int indice) { return this.diagramme.getEnsLiens().get(indice).cible().getNom();                                                               }
	public String             getStereotypeClasse     (int indice)
	{
		String stereotype = this.diagramme.getClasse(indice).getStereotype();

		if(stereotype == null)
			return "";

		return stereotype;
	}
	public int                getNbParametresMax  ()                    { return this.nbParametresMax;                         }
	public void               setNbParametresMax  (int nbParametresMax) { this.nbParametresMax = Math.max(0, nbParametresMax); }

	public List<String>       getLignesAttributs  (int indice)
	{
		Classe       classe    = this.diagramme.getClasse(indice);
		List<String> lignes    = new ArrayList<String>();
		boolean      incomplet = false;

		for(int cpt = 0; cpt < classe.getNbAttribut(); cpt++)
		{
			Attribut attribut = classe.getAttribut(cpt);

			if(classe.estAfficherAttributs() && attribut.estVisible())
			{
				String ligne = this.symbole(attribut.getVisibiliteAttribut()) + " " + attribut.getNomAttribut() + " : " + attribut.getRetourAttribut();

				if(attribut.estFinale())
					ligne += " {gelé}";

				lignes.add(ligne);
			}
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

			if(classe.estAfficherMethodes() && methode.estVisible())
			{
				String ligne     = this.symbole(methode.getVisibiliteMethode()) + " " + methode.getNomString() + "(";
				int    nbAffiche = methode.getNbParametre();

				if(this.nbParametresMax > 0 && this.nbParametresMax < nbAffiche)
					nbAffiche = this.nbParametresMax;

				for(int i = 0; i < nbAffiche; i++)
				{
					if(i > 0)
						ligne += ", ";

					ligne += methode.getParametreMethode().get(i);
				}

				if(nbAffiche < methode.getNbParametre())
					ligne += ", ...";

				ligne += ")";

				String retour = methode.getRetourMethode();

				if(retour != null && !retour.isEmpty() && !retour.equals("void") && !methode.getNomString().equals(classe.getNom()))
					ligne += " : " + retour;

				String proprietes = this.proprietes(methode.getEstAbstraite(), methode.getEstGele(), methode.getEstFeuille());

				if(!proprietes.isEmpty())
					ligne += " " + proprietes;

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

	public List<Integer> getStylesAttributs(int indice)
	{
		Classe        classe    = this.diagramme.getClasse(indice);
		List<Integer> styles    = new ArrayList<Integer>();
		boolean       incomplet = false;

		for(int cpt = 0; cpt < classe.getNbAttribut(); cpt++)
		{
			Attribut attribut = classe.getAttribut(cpt);

			if(classe.estAfficherAttributs() && attribut.estVisible())
			{
				if(attribut.estStatique())
					styles.add(STYLE_SOULIGNE);
				else
					styles.add(0);
			}
			else
				incomplet = true;
		}

		if(incomplet)
			styles.add(0);

		return styles;
	}

	public List<Integer> getStylesMethodes(int indice)
	{
		Classe        classe    = this.diagramme.getClasse(indice);
		List<Integer> styles    = new ArrayList<Integer>();
		boolean       incomplet = false;

		for(int cpt = 0; cpt < classe.getNbMethode(); cpt++)
		{
			Methode methode = classe.getMethode(cpt);

			if(classe.estAfficherMethodes() && methode.estVisible())
			{
				if(methode.getEstStatique())
					styles.add(STYLE_SOULIGNE);
				else
					styles.add(0);
			}
			else
				incomplet = true;
		}

		if(incomplet)
			styles.add(0);

		return styles;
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
	
	public String getProprietesClasse(int indice)
	{
		Classe classe = this.diagramme.getClasse(indice);

		return this.proprietes(classe.estAbstraite(), classe.estGelee(), classe.estFeuille());
	}

	public List<Integer> getIndicesLiensClasse(int indiceClasse)
	{
		Classe        classe  = this.diagramme.getClasse(indiceClasse);
		List<Integer> indices = new ArrayList<Integer>();

		for(int cpt = 0; cpt < this.diagramme.getEnsLiens().size(); cpt++)
		{
			Lien lien = this.diagramme.getEnsLiens().get(cpt);

			if(lien.source() == classe || lien.cible() == classe || lien.classeAssociation() == classe)
				indices.add(cpt);
		}
		return indices;
	}

	public boolean estFichierModifie () throws IOException
	{
		return this.fichierCourant != null && !this.lecteur.estIdentique(this.fichierCourant, this.diagramme);
	}

	/*------------------*
	 * Setters
	 *-----------------*/
	public void setDimensionsClasse  (int indice, int largeur, int hauteur)   { this.diagramme.getClasse(indice).setDimensions(largeur, hauteur); }
	public void setDiagramme         (Diagramme diagramme)                    { this.diagramme = diagramme;                                       }
	public void setVisibiliteAttribut(int indiceClasse, int indiceAttribut, boolean visible)
	{
		Classe   c = this.diagramme.getClasse(indiceClasse);
		Attribut a = c.getAttribut(indiceAttribut);

		Boolean ancienneVisu =  a.estVisible() ;
		if (visible)
			c.setAfficherAttributs(true);
		a.setVisible(visible);
		this.pile.empiler("MODIFIER_ATTRIBUT;MODIF_VISU_ATTRIBUT;" + ancienneVisu, c, a);
	}
	public void setVisibiliteAttribut( int indiceClasse ,Attribut a, boolean visible)
	{
		Classe   c = this.diagramme.getClasse(indiceClasse);
		Boolean ancienneVisu =  a.estVisible() ;
		if (visible)
			c.setAfficherAttributs(true);
		a.setVisible(visible);
		this.pile.empiler("MODIFIER_ATTRIBUT;MODIF_VISU_ATTRIBUT;" + ancienneVisu, c, a);
	}
	
	public void setFinalAttribut(int indiceClasse, Attribut a, boolean finale)
	{
		Classe c = this.diagramme.getClasse(indiceClasse);

		boolean ancienneValeur = a.estFinale();

		if (ancienneValeur == finale)
			return;

		this.pile.empiler( "MODIFIER_ATTRIBUT;MODIF_FINAL_ATTRIBUT;" + ancienneValeur, c, a );

		a.setFinale(finale);
	}

	
	public void setStatiqueAttribut(int indiceClasse, Attribut a, boolean statique)
	{
		Classe c = this.diagramme.getClasse(indiceClasse);

		boolean ancienneValeur = a.estStatique();

		if (ancienneValeur == statique)
			return;

		this.pile.empiler( "MODIFIER_ATTRIBUT;MODIF_STATIQUE_ATTRIBUT;" + ancienneValeur, c, a );

		a.setStatique(statique);
	}


	public void setVisibiliteMethode(int indiceClasse, int indiceMethode, boolean visible)
	{
		Classe  c = this.diagramme.getClasse(indiceClasse);
		Methode m = c.getMethode(indiceMethode);
		boolean ancienneVisu = m.estVisible();

		if (visible)
			c.setAfficherMethodes(true);
		m.setEstVisible(visible);
		this.pile.empiler("MODIFIER_METHODE;MODIF_VISU_METH;" + ancienneVisu, c, m);
	}
	public void setVisibiliteAttributSansEmpiler(int indiceClasse, int indiceAttribut, boolean visible)
	{
		this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut).setVisible(visible);
		
	}
	public void setVisibiliteAttributSansEmpiler(Classe c, Attribut a, boolean visible)
	{
		a.setVisible(visible);
		
	}
	public void setVisibiliteMethodeSansEmpiler(int indiceClasse, int indiceMethode, boolean visible)
	{
		this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode).setEstVisible(visible);
	}
	public void setVisibiliteMethodeSansEmpiler(Classe c, Methode m, boolean visible)
	{
		m.setEstVisible(visible);
	}
	public void setMode              (boolean deplacement, boolean selection, boolean lien)
	{
		this.frame.getPanelGraphique().getPanelDiagramme().setMode(deplacement, selection, lien);
	}
	public void setClasseSelectionnee(Classe classe)
	{
		this.classesSelectionnees.clear();

		if(classe != null)
			this.classesSelectionnees.add(classe);

		this.indiceLienSelectionne = -1;
		this.frame.afficherModification(this.diagramme.getEnsClasse().indexOf(classe));
	}
	public void setClasseSelectionnee(int indiceClasse)
	{
		this.setClasseSelectionnee(indiceClasse < 0 ? null : this.diagramme.getClasse(indiceClasse));
	}

	public void setPosition(int indiceClasse)
	{
		if (indiceClasse >= 0)
			this.frame.setPosition(this.diagramme.getClasse(indiceClasse).getX(), this.diagramme.getClasse(indiceClasse).getY());
	}

	public void setClassesSelectionnees(List<Integer> indices)
	{
		this.classesSelectionnees.clear();
		this.indiceLienSelectionne = -1;

		for(int indice : indices)
			if(indice >= 0 && indice < this.getNbClasse())
				this.classesSelectionnees.add(this.diagramme.getClasse(indice));

		if(this.classesSelectionnees.size() == 1)
			this.frame.afficherModification(this.getIndClasseSelectionnee(0));
		else
			this.frame.afficherModification(-1);
	}

	public void setLienSelectionne(int indice)
	{
		this.classesSelectionnees.clear();
		this.indiceLienSelectionne = indice;
		this.frame.afficherModificationLien(indice);
	}

	public void setVisibiliteAttributsSansEmpiler(List<Attribut> attributs, boolean visible)
	{
		for(Attribut attribut : attributs)
			attribut.setVisible(visible);
	}

	public void setVisibiliteMethodesSansEmpiler(List<Methode> methodes, boolean visible)
	{
		for(Methode methode : methodes)
			methode.setEstVisible(visible);
	}

	public void setVisibiliteLiensSansEmpiler(List<Lien> liens, boolean visible)
	{
		for(Lien lien : liens)
		{
			if(visible)
				this.liensMasques.remove(lien);
			else if(!this.liensMasques.contains(lien))
				this.liensMasques.add(lien);
		}
	}
	
	/*------------------*
	 * Methodes
	 *-----------------*/

public void depiler()
{
	if (this.pile.depiler())
	{
		this.recalculerChemins();
		this.frame.getPanelParametrage().majArbre();
		this.rafraichirSelection();
		this.frame.repaint();
	}
}

	public void refaire()
	{
		if (this.pile.refaire())
		{
			this.recalculerChemins();
			this.frame.getPanelParametrage().majArbre();

			if (this.classesSelectionnees.size() == 1)
				this.frame.afficherModification(this.diagramme.getEnsClasse().indexOf(this.classesSelectionnees.get(0)));
			else if (this.indiceLienSelectionne != -1)
				this.frame.afficherModificationLien(this.indiceLienSelectionne);

			this.rafraichirSelection();

			this.frame.repaint();
		}
	}

	private void rafraichirSelection()
	{
		if (this.indiceLienSelectionne >= this.diagramme.getEnsLiens().size())
			this.indiceLienSelectionne = -1;

		if (this.classesSelectionnees.size() == 1)
			this.frame.afficherModification(this.getIndClasseSelectionnee(0));
		else if (this.indiceLienSelectionne != -1)
			this.frame.afficherModificationLien(this.indiceLienSelectionne);
		else
			this.frame.afficherModification(-1);
	}

	public void chargerDiagramme (File fichier) throws IOException
	{
		if (fichier == null)
			return;

		try
		{
			this.diagramme      = this.lecteur.lire(fichier);
			this.fichierCourant = fichier;
      		this.pile.vider();
			this.liensMasques.clear();
			this.recalculerChemins();
			this.setClasseSelectionnee(null);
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

	public void debuterExportPDF(int largeur, int hauteur, double largeurPage, double hauteurPage) throws IOException
	{
		this.exportPDF.debuter(largeur, hauteur, largeurPage, hauteurPage);
	}

	public void ajouterBandeExportPDF(int[] pixels, int nbLignes) throws IOException
	{
		this.exportPDF.ajouterBande(pixels, nbLignes);
	}

	public void terminerExportPDF(File fichier) throws IOException
	{
		this.exportPDF.terminer(fichier);
	}

	public void appliquerAffichageAttributs(int indiceClasse, boolean afficher)
	{
		if (afficher)
    		this.diagramme.getClasse(indiceClasse).setAfficherAttributs(true);
		List<Attribut> modifies = new ArrayList<Attribut>();

		for(Attribut attribut : this.diagramme.getClasse(indiceClasse).getEnsAttribut())
			if(attribut.estVisible() != afficher)
				modifies.add(attribut);

		this.setVisibiliteAttributsSansEmpiler(modifies, afficher);

		if(!modifies.isEmpty())
			this.pile.empilerGroupeAttribut("VISU_TOUS_ATTRIBUTS;" + afficher, modifies);

		this.frame.getPanelParametrage().majArbre();
		this.frame.actualiserPanelGraphique();
	}

	public void appliquerAffichageMethodes(int indiceClasse, boolean afficher)
	{
		if (afficher)
    		this.diagramme.getClasse(indiceClasse).setAfficherMethodes(true);
		List<Methode> modifiees = new ArrayList<Methode>();

		for(Methode methode : this.diagramme.getClasse(indiceClasse).getEnsMethode())
			if(methode.estVisible() != afficher)
				modifiees.add(methode);

		this.setVisibiliteMethodesSansEmpiler(modifiees, afficher);

		if(!modifiees.isEmpty())
			this.pile.empilerGroupeMethode("VISU_TOUS_METHODES;" + afficher, modifiees);

		this.frame.getPanelParametrage().majArbre();
		this.frame.actualiserPanelGraphique();
	}

	public void appliquerAffichageLiens(int indiceClasse, boolean afficher)
	{
		List<Lien> modifies = new ArrayList<Lien>();

		for(int indice : this.getIndicesLiensClasse(indiceClasse))
		{
			Lien lien = this.diagramme.getEnsLiens().get(indice);

			if(this.liensMasques.contains(lien) == afficher)
				modifies.add(lien);
		}

		this.setVisibiliteLiensSansEmpiler(modifies, afficher);

		if(!modifies.isEmpty())
			this.pile.empilerGroupeLien("VISU_TOUS_LIENS;" + afficher, modifies);

		this.frame.actualiserPanelGraphique();
	}

	/*------------------*
	 * Boutons d'actions
	 *-----------------*/
	public void appliquerSuppression()
	{
		if(!this.classesSelectionnees.isEmpty())
		{
			List<Classe> aSupprimer = new ArrayList<Classe>(this.classesSelectionnees);

			for(Classe c : aSupprimer)
				this.supprimerClasse(c);

			this.setClasseSelectionnee(null);
			this.frame.getPanelParametrage().majArbre();
			this.frame.actualiserPanelGraphique();
		}
		else if(this.indiceLienSelectionne >= 0)
		{
			this.supprimerLien(this.indiceLienSelectionne);
			this.setClasseSelectionnee(null);
			this.frame.actualiserPanelGraphique();
		}
	}

	public void appliquerAjout()
	{
		String nom = this.nomNouvelleClasse();

		this.ajouterClasse(nom, nom, null, "false", 0, 0, true, true);
		int indiceClasse = this.getNbClasse() - 1;
		this.setClasseSelectionnee(indiceClasse);
		this.frame.getPanelParametrage().majArbre();
		this.frame.validate();
		this.frame.actualiserPanelGraphique();
		this.setPosition(indiceClasse);
	}

	public void ajouterClasseAssociation(int indiceLien)
	{
		Lien    ancien = this.diagramme.getEnsChemins().get(indiceLien).getLien();
		int[][] points = this.getPointsChemin(indiceLien);
		int     x      = (points[0][0] + points[points.length - 1][0]) / 2;
		int     y      = (points[0][1] + points[points.length - 1][1]) / 2 + 80;
		String  nom    = this.nomNouvelleClasse();
		Classe  classe = new Classe(nom, nom, null, "false", x, y, true, true);
		Lien    nouveau = new Lien(ancien.type(), ancien.source(), ancien.cible(), ancien.sens(), ancien.multSource(), ancien.multCible(), ancien.roleSource(), ancien.roleCible(), classe);

		this.pile.empiler("AJOUT_CLASSE", classe);
		this.pile.empilerRemplacementLien(ancien, nouveau);
		this.pile.empilerGroupe(2);

		this.ajouterClasseSansEmpiler(classe);
		this.remplacerLienSansEmpiler(ancien, nouveau);
		this.diagramme.recalculerChemins();
		this.frame.getPanelParametrage().majArbre();
	}

	private String nomNouvelleClasse()
	{
		int    numero = 1;
		String nom    = "NouvelleClasse1";

		while(this.nomOuIdExiste(nom))
		{
			numero++;
			nom = "NouvelleClasse" + numero;
		}

		return nom;
	}

	private boolean nomOuIdExiste(String texte)
	{
		for(Classe c : this.diagramme.getEnsClasse())
			if(c.getNom().equals(texte) || c.getId().equals(texte))
				return true;

		return false;
	}

	public void appliquerAnnulation()
	{
		this.depiler();
		this.frame.getPanelParametrage().majArbre();
		this.frame.actualiserPanelGraphique();
	}

	public void appliquerRefaire()
	{
		this.refaire();
		this.frame.getPanelParametrage().majArbre();
		this.frame.actualiserPanelGraphique();
	}

	public boolean estLienAffiche(int indiceLien)
	{
		return !this.liensMasques.contains(this.diagramme.getEnsLiens().get(indiceLien));
	}

	public boolean tousLiensAffiches(int indiceClasse)
	{
		for(int indice : this.getIndicesLiensClasse(indiceClasse))
			if(!this.estLienAffiche(indice))
				return false;

		return true;
	}

	public boolean tousAttributsAffiches(int indiceClasse)
	{
		for(Attribut attribut : this.diagramme.getClasse(indiceClasse).getEnsAttribut())
			if(!attribut.estVisible())
				return false;

		return true;
	}

	public boolean tousMethodesAffiches(int indiceClasse)
	{
		for(Methode methode : this.diagramme.getClasse(indiceClasse).getEnsMethode())
			if(!methode.estVisible())
				return false;

		return true;
	}
	
	/*------------------*
	 *     Ajouter      *
	 *------------------*/

	public void ajouterParametreMethode ( Classe c , Methode m , String parametre )
	{
		int indiceNouveau = m.getNbParametre();
    	m.ajoutParametreMethode(parametre);
    	this.pile.empiler("MODIFIER_METHODE;AJOUT_PARAM_METH;" + indiceNouveau + ";" + parametre, c, m);
	}
	public void ajouterParametreMethode(int indiceClasse, int indiceMethode)
	{
		Classe  classe  = this.diagramme.getClasse(indiceClasse);
		Methode methode = classe.getMethode(indiceMethode);

		String nom = "param";
		int suffixe = 1;

		while (this.contientNomParametre(methode, nom))
			nom = "param" + suffixe++;

		this.ajouterParametreMethode(classe, methode, nom + " : String");
	}
	public void supprimerParametreMethode(int indiceClasse, int indiceMethode, int indiceParametre)
	{
		Classe  classe  = this.diagramme.getClasse(indiceClasse);
		Methode methode = classe.getMethode(indiceMethode);

		if (indiceParametre < 0 || indiceParametre >= methode.getNbParametre())
			return;

		String ancienParametre = methode.getStringParametre(indiceParametre);
		methode.supprimerParametreMethode(indiceParametre);

		this.pile.empiler("MODIFIER_METHODE;SUPPR_PARAM_METH;" + indiceParametre + ";" + ancienParametre, classe, methode);
		this.frame.getPanelParametrage().majArbre();
		this.frame.repaint();
	}

	public void ajouterClasse(String id, String nom, String stereotype, String propriete, int x, int y, boolean afficherAttributs, boolean afficherMethodes)
	{
		Classe c = new Classe(id, nom, stereotype, propriete, x, y, afficherAttributs, afficherMethodes);
		this.ajouterClasse(c);
	}

	public void ajouterClasse(Classe c)
	{
		if(!this.diagramme.ajouterClasse(c)) return;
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
			this.pile.empiler("AJOUT_METHODE", c, m);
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
			this.pile.empiler("AJOUT_ATTRIBUT", c, a);
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}

	public void ajouterMethode(int indiceClasse)
	{
		Classe classe = this.diagramme.getClasse(indiceClasse);
		String nom = "nouvelleMethode";
		int suffixe = 2;

		while(this.contientNomMethode(classe, nom))
			nom = "nouvelleMethode" + suffixe++;

		this.ajouterMethode(classe, new Methode("public", nom, new String[0], "void", 0, true));
	}

	public void ajouterAttribut(int indiceClasse)
	{
		Classe classe = this.diagramme.getClasse(indiceClasse);
		String nom = "nouvelAttribut";
		int suffixe = 2;

		while(this.contientNomAttribut(classe, nom))
			nom = "nouvelAttribut" + suffixe++;

		this.ajouterAttribut(classe, new Attribut("public", "String", nom, false, true, false));
	}

	private boolean contientNomMethode(Classe classe, String nom)
	{
		for(Methode methode : classe.getEnsMethode())
			if(nom.equals(methode.getNomString()))
				return true;

		return false;
	}

	private boolean contientNomParametre(Methode methode, String nom)
	{
		for (int i = 0; i < methode.getNbParametre(); i++)
		{
			String param = methode.getStringParametre(i);
			String nomExistant = param.contains(":") ? param.split(":")[0].trim() : param.trim();

			if (nom.equals(nomExistant))
				return true;
		}

		return false;
	}

	private boolean contientNomAttribut(Classe classe, String nom)
	{
		for(Attribut attribut : classe.getEnsAttribut())
			if(nom.equals(attribut.getNomAttribut()))
				return true;

		return false;
	}

	public void ajouterLien ( Lien l )
	{
		if(!this.diagramme.ajouterLien(l)) return;
		this.pile.empiler("AJOUT_LIEN;" , l);
		this.recalculerChemins();
		this.frame.getPanelParametrage().majArbre();
		this.frame.repaint();
	}
	public String ajouterLienEntreClasses(int indiceSource, int indiceCible)
	{
		Classe source = this.diagramme.getClasse(indiceSource);
		Classe cible  = this.diagramme.getClasse(indiceCible);
		String erreur = Verification.verifierNouveauLien(this.diagramme.getEnsLiens(), source, cible);

		if(erreur != null)
			return erreur;

		Lien nouveau = new Lien(
			EnumTypeLien.ASSOCIATION,
			source,
			cible,
			EnumSens.AUCUN,
			"1",
			"1",
			null,
			null,
			null
		);

		if(this.diagramme.getEnsLiens().contains(nouveau))
			return "Un lien identique existe déjà entre \"" + source.getNom() + "\" et \"" + cible.getNom() + "\".";

		this.ajouterLien(nouveau);

		return null;
	}
	/*------------------*
	 *    Supprimer     *
	 *------------------*/

	public void ajouterClasseSansEmpiler     (Classe c)             { this.diagramme.ajouterClasse(c);                                   }
	public void ajouterMethodeSansEmpiler    (Classe c, Methode m)  { this.diagramme.getClasseParId(c.getId()).ajouterMethode(m);        }
	public void ajouterAttributSansEmpiler   (Classe c, Attribut a) { this.diagramme.getClasseParId(c.getId()).ajouterAttribut(a);       }
	public void ajouterLienSansEmpiler       (Lien l)               { this.diagramme.ajouterLien(l); this.diagramme.recalculerChemins(); }
	public void ajouterLienSansEmpiler       (Lien l, int indice)   { this.diagramme.ajouterLien(l, indice); this.diagramme.recalculerChemins(); }
	public void supprimerMethodeSansEmpiler  (Classe c, Methode m)  { this.diagramme.getClasseParId(c.getId()).supprimerMethode(m);      }
	public void supprimerAttributSansEmpiler (Classe c, Attribut a) { this.diagramme.getClasseParId(c.getId()).supprimerAttribut(a);     }
	public void supprimerLienSansEmpiler     (Lien l )              { this.diagramme.supprimerLien( l );                                 }


	public void supprimerClasseSansEmpiler(Classe c)
	{
		List<Lien> masquesAssociation = new ArrayList<Lien>();

		for(Lien l : this.liensMasques)
			if(l.classeAssociation() == c && l.source() != c && l.cible() != c)
				masquesAssociation.add(l);

		this.diagramme.supprimerClasse(c);

		for(Lien l : masquesAssociation)
		{
			this.liensMasques.remove(l);
			this.liensMasques.add(l.sansClasseAssociation());
		}
	}

	public void supprimerClasse(Classe c)
	{
		List<Lien> liensRattaches   = new ArrayList<>();
		List<Lien> liensAssociation = new ArrayList<>();
		for (Lien l : this.diagramme.getEnsLiens())
		{
			if (l.source() == c || l.cible() == c)
				liensRattaches.add(l);
			else if (l.classeAssociation() == c)
				liensAssociation.add(l);
		}

		// 1. Empiler d'abord les liens rattachés (ils seront restaurés en premier au dépilement)
		for (int cpt = liensRattaches.size() - 1; cpt >= 0; cpt--)
			this.pile.empiler("SUPPR_LIEN;" + this.diagramme.getEnsLiens().indexOf(liensRattaches.get(cpt)), liensRattaches.get(cpt));

		for (Lien l : liensAssociation)
			this.pile.empilerRemplacementLien(l, l.sansClasseAssociation());

		// 2. Supprimer la classe et empiler la suppression avec le nombre de liens associés
		this.supprimerClasseSansEmpiler(c);
		this.pile.empiler("SUPPR_CLASSE;" + (liensRattaches.size() + liensAssociation.size()), c);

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
			this.pile.empiler("SUPPR_METHODE", c, m);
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
			this.pile.empiler("SUPPR_ATTRIBUT", c, a);
			this.frame.getPanelParametrage().majArbre();
			this.frame.repaint();
		}
	}

	public void supprimerMethode(int indiceClasse, int indiceMethode)
	{
		Classe classe = this.diagramme.getClasse(indiceClasse);
		this.supprimerMethode(classe, classe.getMethode(indiceMethode));
	}

	public void supprimerAttribut(int indiceClasse, int indiceAttribut)
	{
		Classe classe = this.diagramme.getClasse(indiceClasse);
		this.supprimerAttribut(classe, classe.getAttribut(indiceAttribut));
	}

	public void supprmierLien (Lien l ) 
	{ 
		int indice = this.diagramme.getEnsLiens().indexOf(l);

		this.diagramme.supprimerLien( l ) ;
		this.pile.empiler("SUPPR_LIEN;" + indice, l);
		this.recalculerChemins();
		this.frame.getPanelParametrage().majArbre();
		this.frame.repaint();
	}

	public void supprimerLien(int indice)
	{
		this.supprmierLien(this.diagramme.getEnsChemins().get(indice).getLien());
	}

	public void deplacerClasse(Classe c, int x, int y)
	{
		this.pile.empiler("DEPLACER_CLASSE;" + c.getX() + ";" + c.getY(), c);
		c.setX(x);
		c.setY(y);
	}

	public boolean deplacerClasse ( int indice , int x , int y )
	{
		Classe c = this.diagramme.getClasse(indice) ;

		this.pile.empiler("DEPLACER_CLASSE;" + c.getX() + ";" + c.getY(), c);
		return this.diagramme.deplacerClass(this.diagramme.getClasse(indice), x, y);
	}

	public void deplacerSelection(int dx, int dy)
	{
		for(Classe c : this.classesSelectionnees)
			this.deplacerClasseSansEmpiler(c, c.getX() + dx, c.getY() + dy);
	}

	public void empilerDeplacement(int indice, int ancienX, int ancienY)
	{
		Classe c = this.diagramme.getClasse(indice);
		this.pile.empiler("DEPLACER_CLASSE;" + ancienX + ";" + ancienY, c);
	}

	public String getPositionsClasses()
	{
		String positions = "";

		for(Classe c : this.diagramme.getEnsClasse())
			positions += ";" + c.getId() + ";" + c.getX() + ";" + c.getY();

		return positions;
	}

	public void setPositionsClasses(String action)
	{
		String[] parts = action.split(";", -1);

		for(int cpt = 1; cpt + 2 < parts.length; cpt += 3)
		{
			Classe c = this.diagramme.getClasseParId(parts[cpt]);

			if(c != null)
				this.deplacerClasseSansEmpiler(c, Integer.parseInt(parts[cpt + 1]), Integer.parseInt(parts[cpt + 2]));
		}
	}

	public void appliquerReorganisation()
	{
		String anciennes = this.getPositionsClasses();

		this.diagramme.reorganiserClasses();

		if(!anciennes.equals(this.getPositionsClasses()))
			this.pile.empiler("REORGANISER" + anciennes);

		this.frame.actualiserPanelGraphique();
		this.rafraichirSelection();
	}

	public String modifierClasse(int indiceClasse, String texteChange )
	{
		Classe classe    = this.diagramme.getClasse(indiceClasse);
		String ancienNom = classe.getNom();
		String texte     = texteChange.trim();
		if(texte.equals(ancienNom))
			return null;

		List<String> autresNoms = new ArrayList<String>();

		for(Classe c : this.diagramme.getEnsClasse())
			if(c != classe)
				autresNoms.add(c.getNom());

		String erreur = Verification.verifierNomClasse(texte, autresNoms);

		if(erreur != null)
			return erreur;

		this.pile.empiler("MODIFIER_CLASSE;MODIF_NOM_CLASSE;" + ancienNom, classe);
		this.diagramme.renommerClasse(classe, texte);

		return null;
	}

	public void recalculerChemins() { this.diagramme.recalculerChemins(); }

	public void recalculerCheminsClasse(int indice)
	{
		this.diagramme.recalculerCheminsClasses(List.of(this.diagramme.getClasse(indice)));
	}

	public void recalculerCheminsSelection()
	{
		this.diagramme.recalculerCheminsClasses(this.classesSelectionnees);
	}
	
	public String modifierLien(int indice, int indiceType, int indiceSens, String multSource, String multCible, String roleSource, String roleCible, int indiceAssociation)
	{
		Lien   ancien      = this.diagramme.getEnsChemins().get(indice).getLien();
		Classe association = null;

		if(indiceAssociation != -1)
			association = this.diagramme.getClasse(indiceAssociation);

		EnumTypeLien type = EnumTypeLien.values()[indiceType];

		if(type == EnumTypeLien.ASSOCIATION && ancien.type() != EnumTypeLien.ASSOCIATION)
		{
			if(this.nullSiVide(multSource) == null)
				multSource = "1";

			if(this.nullSiVide(multCible) == null)
				multCible = "1";
		}

		Lien nouveau = new Lien(type, ancien.source(), ancien.cible(), EnumSens.values()[indiceSens],
		                        this.nullSiVide(Verification.normaliserMultiplicite(multSource)), this.nullSiVide(Verification.normaliserMultiplicite(multCible)), this.nullSiVide(roleSource), this.nullSiVide(roleCible), association);

		if(nouveau.equals(ancien))
			return null;

		String erreur = Verification.verifierClasseAssociation(this.diagramme.getEnsLiens(), nouveau);

		if(erreur == null)
			erreur = this.verifierTexteLien(nouveau.multSource(), ancien.multSource(), true , "de la source");

		if(erreur == null)
			erreur = this.verifierTexteLien(nouveau.multCible(), ancien.multCible(), true , "de la cible");

		if(erreur == null)
			erreur = this.verifierTexteLien(nouveau.roleSource(), ancien.roleSource(), false, "de la source");

		if(erreur == null)
			erreur = this.verifierTexteLien(nouveau.roleCible(), ancien.roleCible(), false, "de la cible");

		if(erreur != null)
			return erreur;

		if(this.diagramme.getEnsLiens().contains(nouveau))
			return "Un lien identique existe déjà.";

		this.pile.empilerRemplacementLien(ancien, nouveau);
		this.remplacerLienSansEmpiler(ancien, nouveau);
		this.diagramme.recalculerChemins();

		return null;
	}

	public void remplacerLienSansEmpiler(Lien ancien, Lien nouveau)
	{
		boolean masque = this.liensMasques.contains(ancien);

		this.diagramme.remplacerLien(ancien, nouveau);

		if(masque)
		{
			this.liensMasques.remove(ancien);
			this.liensMasques.add(nouveau);
		}
	}

	private String verifierTexteLien(String nouveau, String ancien, boolean multiplicite, String libelle)
	{
		if(this.texteLien(nouveau).equals(this.texteLien(ancien)))
			return null;

		if(multiplicite)
			return Verification.verifierMultiplicite(this.texteLien(nouveau), libelle);

		return Verification.verifierRole(this.texteLien(nouveau), libelle);
	}

	private String texteLien(String texte)
	{
		if(texte == null)
			return "";

		return texte;
	}

	private String nullSiVide(String texte)
	{
		if(texte == null || texte.trim().isEmpty())
			return null;

		return texte.trim();
	}

	private String[] nomsEnum(Enum<?>[] valeurs)
	{
		String[] noms = new String[valeurs.length];

		for(int cpt = 0; cpt < valeurs.length; cpt++)
			noms[cpt] = valeurs[cpt].name();

		return noms;
	}

	public String modifierAttritbut(int indiceClasse, int indiceAttribut, String TexteChange )
	{
		Classe   classe   = this.diagramme.getClasse(indiceClasse);
		Attribut attribut = classe.getAttribut(indiceAttribut);
		String   ancienNom = attribut.getNomAttribut();
		String   texte    = TexteChange.trim();

		if(texte.equals(attribut.getNomAttribut()))
			return null;

		List<String> autresNoms = new ArrayList<String>();

		for(Attribut a : classe.getEnsAttribut())
			if(a != attribut)
				autresNoms.add(a.getNomAttribut());

		String erreur = Verification.verifierNomMembre(texte, "de l'attribut", autresNoms);

		if(erreur != null)
			return erreur;

		this.pile.empiler("MODIFIER_ATTRIBUT;MODIF_NOM_ATTRIBUT;" + ancienNom, classe, attribut);
		classe.modifierAttribut(attribut, texte);

		return null;
	}

	public String modifierTypeAttribut(int indiceClasse, int indiceAttribut, String TexteChange )
	{
		Classe   classe   = this.diagramme.getClasse(indiceClasse);
		Attribut attribut = classe.getAttribut(indiceAttribut);
		String   ancienType = attribut.getRetourAttribut();
		String   texte    = TexteChange.trim();

		if(texte.equals(attribut.getRetourAttribut()))
			return null;

		String erreur = Verification.verifierType(texte, true, "type de l'attribut");

		if(erreur != null)
			return erreur;

		this.pile.empiler("MODIFIER_ATTRIBUT;MODIF_TYPE_ATTRIBUT;" + ancienType, classe, attribut);
		classe.modifierTypeAttribut(attribut, texte);

		return null;
	}

	public String modifierRetourMethode(int indiceClasse, int indiceMethode, String TexteChange )
	{
		Classe  classe  = this.diagramme.getClasse(indiceClasse);
		Methode methode = classe.getMethode(indiceMethode);
		String  ancienRetour = this.texteLien(methode.getRetourMethode());
		String  texte   = TexteChange.trim();
		String  actuel  = this.texteLien(methode.getRetourMethode());

		if(texte.equals(actuel))
			return null;

		String erreur = Verification.verifierType(texte, false, "type de retour");

		if(erreur != null)
			return erreur;

		this.pile.empiler("MODIFIER_METHODE;MODIF_RETOUR_METH;" + ancienRetour, classe, methode);
		classe.modifierRetourMethode(methode, this.nullSiVide(texte));

		return null;
	}

	public String modifierParametre(int indiceClasse, int indiceMethode, int indiceParametre, String TexteChange )
	{
		Classe   classe     = this.diagramme.getClasse(indiceClasse);
		Methode  methode    = classe.getMethode(indiceMethode);
		ArrayList<String> parametres = methode.getParametreMethode();
		String   texte      = TexteChange.trim();

		if(texte.equals(parametres.get(indiceParametre)))
			return null;

		List<String> autresParametres = new ArrayList<String>();

		for(int cpt = 0; cpt < parametres.size(); cpt++)
			if(cpt != indiceParametre)
				autresParametres.add(parametres.get(cpt));

		String erreur = Verification.verifierParametre(texte, autresParametres);

		if(erreur != null)
			return erreur;

		this.pile.empiler( "MODIFIER_METHODE;MODIF_PARAM_METH;" + indiceParametre + ";" +  parametres.get(indiceParametre) , classe, methode );
		classe.modifierParametreMethode(methode, indiceParametre, Verification.normaliserParametre(texte));

		return null;
	}

	public String modifierMethode  (int indiceClasse, int indiceMethode, String TexteChange )
	{
		Classe  classe  = this.diagramme.getClasse(indiceClasse);
		Methode methode = classe.getMethode(indiceMethode);
		String  ancienNom = methode.getNomString();
		String  texte   = TexteChange.trim();

		if(texte.equals(methode.getNomString()))
			return null;

		String erreur = Verification.verifierNomMembre(texte, "de la méthode", null);

		if(erreur != null)
			return erreur;

		this.pile.empiler("MODIFIER_METHODE;MODIF_NOM_METHODE;" + ancienNom, classe, methode);
		classe.modifierMethode(methode, texte);

		return null;
	}

	//public void modifierClasse   (int indiceClasse, String TexteChange) { this.diagramme.getClasse(indiceClasse).setNom(TexteChange); }


	public void deplacerClasseSansEmpiler (Classe c, int x, int y)
	{
		c.setX(x);
		c.setY(y);
	}
	public boolean deplacerClasseSansEmpiler (int indice , int x, int y)
	{
		Classe c = this.diagramme.getClasse(indice) ;
		c.setX(x);
		c.setY(y);

		return this.diagramme.deplacerClass(this.diagramme.getClasse(indice), x, y);
	}

	public void modifierAttributSansEmpiler(int indiceClasse, int indiceAttribut, String texteChange)
	{
		this.diagramme.getClasse(indiceClasse).modifierAttribut(this.diagramme.getClasse(indiceClasse).getAttribut(indiceAttribut), texteChange);
	}
	public void modifierAttributSansEmpiler(Classe c, Attribut a, String texteChange)
	{
		c.modifierAttribut( a , texteChange);
	}

	public void modifierMethodeSansEmpiler(int indiceClasse, int indiceMethode, String texteChange)
	{
		this.diagramme.getClasse(indiceClasse).modifierMethode(this.diagramme.getClasse(indiceClasse).getMethode(indiceMethode), texteChange);
	}
	public void modifierMethodeSansEmpiler(Classe c , Methode m, String texteChange)
	{
		c.modifierMethode(m, texteChange);
	}

	public void modifierClasseSansEmpiler(int indiceClasse, String texteChange)
	{
		this.diagramme.renommerClasse(this.diagramme.getClasse(indiceClasse), texteChange);
	}
	public void modifierClasseSansEmpiler(Classe c, String texteChange)
	{
		this.diagramme.renommerClasse(c, texteChange);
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

	private String proprietes(boolean abstraite, boolean gele, boolean feuille)
	{
		List<String> proprietes = new ArrayList<String>();

		if(abstraite) proprietes.add("abstract");
		if(gele     ) proprietes.add("gelé");
		if(feuille  ) proprietes.add("feuille");

		if(proprietes.isEmpty())
			return "";

		return "{" + String.join(", ", proprietes) + "}";
	}

	/*------------------*
	 * Main
	 *-----------------*/
	public static void main(String[] args)
	{
		new Controleur();
	}
}