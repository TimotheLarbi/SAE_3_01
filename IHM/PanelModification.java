package IHM;

import Controleur.Controleur;
import metier.Attribut;
import metier.Classe;
import metier.Methode;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Component;

import java.awt.event.*;


import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.BoxLayout;

public class PanelModification extends JPanel  implements ActionListener
{
	

	private Frame frameMere;
	private JTextField   nomClasse;
	private JTextField[] Attributs;
	private JTextField[] Methodes;
	private JTextField[] TypesAttributs;
	private JTextField[] RetoursMethodes;
	private JTextField[][] Parametres;
	private int indiceClasse;

	private Controleur        ctrl;
	private boolean           modeLien;
	private int               indiceLien;
	private boolean           chargement;
	private JComboBox<String> cmbType;
	private JComboBox<String> cmbSens;
	private JComboBox<String> cmbAssociation;
	private JTextField        txtMultSource;
	private JTextField        txtMultCible;
	private JTextField        txtRoleSource;
	private JTextField        txtRoleCible;
	private JButton           btnAjouterAttribut;
	private JButton           btnAjouterMethode;
	private JButton[]         btnVisiAttribut;
	private JButton[]         btnVisiMethode;
	private JButton[]         btnSupprimerAttribut;
	private JButton[]         btnSupprimerMethode;

	public PanelModification(Frame frameMere, int indiceClasse)
	{
		this.frameMere    = frameMere;
		this.indiceClasse = indiceClasse;

		if (indiceClasse != -1)
		{
			this.ctrl = this.frameMere.getControleur();

			int nbAttribut = this.ctrl.getDiagramme().getClasse(indiceClasse).getNbAttribut();
			int nbMethode  = this.ctrl.getDiagramme().getClasse(indiceClasse).getNbMethode();

			JPanel contenu         = this.preparerContenu();
			JPanel sectionClasse   = this.creerSection("Classe");
			JPanel sectionAttribut = this.creerSectionEmpilee("Attributs");
			JPanel sectionMethode  = this.creerSectionEmpilee("Méthodes");

			this.btnAjouterAttribut = new JButton("Ajouter un attribut");
			this.btnAjouterMethode  = new JButton("Ajouter une méthode");
			this.btnAjouterAttribut.setAlignmentX(Component.LEFT_ALIGNMENT);
			this.btnAjouterMethode .setAlignmentX(Component.LEFT_ALIGNMENT);
			this.btnAjouterAttribut.addActionListener(this);
			this.btnAjouterMethode .addActionListener(this);

			this.Attributs       = new JTextField[nbAttribut];
			this.TypesAttributs  = new JTextField[nbAttribut];
			this.Methodes        = new JTextField[nbMethode];
			this.RetoursMethodes = new JTextField[nbMethode];
			this.Parametres      = new JTextField[nbMethode][];

			this.btnVisiAttribut      = new JButton[nbAttribut];
			this.btnVisiMethode       = new JButton[nbMethode ];
			this.btnSupprimerAttribut = new JButton[nbAttribut];
			this.btnSupprimerMethode  = new JButton[nbMethode ];

			this.nomClasse = new JTextField();
			this.nomClasse.addActionListener(this);

			sectionClasse.add(new JLabel("Nom"));
			sectionClasse.add(this.nomClasse);

			if(nbAttribut == 0)
				sectionAttribut.add(this.creerLigneVide("Aucun attribut", this.btnAjouterAttribut));

			for (int cptAttribut = 0 ; cptAttribut < nbAttribut ; cptAttribut++)
			{
				this.btnSupprimerAttribut[cptAttribut] = new JButton("Supprimer");
				this.btnSupprimerAttribut[cptAttribut].setToolTipText("Supprimer cet attribut");
				this.btnSupprimerAttribut[cptAttribut].addActionListener(this);

				this.btnVisiAttribut[cptAttribut] = new JButton();
				this.actualiserBoutonVisibilite(
					this.btnVisiAttribut[cptAttribut],
					this.ctrl.getDiagramme().getClasse(indiceClasse).getAttribut(cptAttribut).getEstVisible(),
					"cet attribut");
				this.btnVisiAttribut     [cptAttribut].addActionListener(this);

				JPanel attribut = this.creerSection("Attribut " + (cptAttribut + 1), this.btnSupprimerAttribut[cptAttribut], this.btnVisiAttribut[cptAttribut]);

				this.Attributs     [cptAttribut] = new JTextField();
				this.TypesAttributs[cptAttribut] = new JTextField();
				this.Attributs     [cptAttribut].addActionListener(this);
				this.TypesAttributs[cptAttribut].addActionListener(this);

				attribut.add(new JLabel("Nom"));
				attribut.add(this.Attributs[cptAttribut]);
				attribut.add(new JLabel("Type"));
				attribut.add(this.TypesAttributs[cptAttribut]);

				sectionAttribut.add(attribut);
			}

			if(nbAttribut > 0)
				sectionAttribut.add(this.btnAjouterAttribut);

			if(nbMethode == 0)
				sectionMethode.add(this.creerLigneVide("Aucune méthode", this.btnAjouterMethode));

			for (int cptMethode = 0 ; cptMethode < nbMethode ; cptMethode++)
			{
				int    nbParametre = this.ctrl.getDiagramme().getClasse(indiceClasse).getMethode(cptMethode).getNbParametre();
				this.btnSupprimerMethode[cptMethode] = new JButton("Supprimer");
				this.btnSupprimerMethode[cptMethode].setToolTipText("Supprimer cette méthode");
				this.btnSupprimerMethode[cptMethode].addActionListener(this);

				this.btnVisiMethode[cptMethode] = new JButton();
				this.actualiserBoutonVisibilite(
					this.btnVisiMethode[cptMethode],
					this.ctrl.getDiagramme().getClasse(indiceClasse).getMethode(cptMethode).estVisible(),
					"cette méthode");
				this.btnVisiMethode     [cptMethode].addActionListener(this);

				JPanel methode     = this.creerSection("Méthode " + (cptMethode + 1), this.btnSupprimerMethode[cptMethode], this.btnVisiMethode[cptMethode]);

				this.Methodes       [cptMethode] = new JTextField();
				this.RetoursMethodes[cptMethode] = new JTextField();
				this.Parametres     [cptMethode] = new JTextField[nbParametre];
				this.Methodes       [cptMethode].addActionListener(this);
				this.RetoursMethodes[cptMethode].addActionListener(this);

				methode.add(new JLabel("Nom"));
				methode.add(this.Methodes[cptMethode]);
				methode.add(new JLabel("Retour"));
				methode.add(this.RetoursMethodes[cptMethode]);

				for (int cptParametre = 0 ; cptParametre < nbParametre ; cptParametre++)
				{
					this.Parametres[cptMethode][cptParametre] = new JTextField();
					this.Parametres[cptMethode][cptParametre].addActionListener(this);

					methode.add(new JLabel("Paramètre " + (cptParametre + 1)));
					methode.add(this.Parametres[cptMethode][cptParametre]);
				}

				sectionMethode.add(methode);
			}

			if(nbMethode > 0)
				sectionMethode.add(this.btnAjouterMethode);

			contenu.add(sectionClasse);
			contenu.add(sectionAttribut);
			contenu.add(sectionMethode);

			this.rafraichirClasse();

			this.setVisible(true);
		}
	}

	private void rafraichirClasse()
	{
		int indice = this.indiceClasse;

		this.nomClasse.setText(this.ctrl.getDiagramme().getClasse(indice).getNom());

		for (int cptAttribut = 0 ; cptAttribut < this.Attributs.length ; cptAttribut++)
		{
			Attribut attribut = this.ctrl.getDiagramme().getClasse(indice).getAttribut(cptAttribut);

			this.Attributs     [cptAttribut].setText(attribut.getNomAttribut());
			this.TypesAttributs[cptAttribut].setText(attribut.getRetourAttribut());
			this.actualiserBoutonVisibilite(this.btnVisiAttribut[cptAttribut], attribut.getEstVisible(), "cet attribut");
		}

		for (int cptMethode = 0 ; cptMethode < this.Methodes.length ; cptMethode++)
		{
			Methode methode = this.ctrl.getDiagramme().getClasse(indice).getMethode(cptMethode);
			String retour = methode.getRetourMethode();

			if(retour == null)
				retour = "";

			this.Methodes       [cptMethode].setText(methode.getNomString());
			this.RetoursMethodes[cptMethode].setText(retour);
			this.actualiserBoutonVisibilite(this.btnVisiMethode[cptMethode], methode.estVisible(), "cette méthode");

			for (int cptParametre = 0 ; cptParametre < this.Parametres[cptMethode].length ; cptParametre++)
				this.Parametres[cptMethode][cptParametre].setText(methode.getParametreMethode()[cptParametre]);
		}
	}

	private boolean structureModifiee(Classe classe)
	{
		if(this.Attributs.length != classe.getNbAttribut() || this.Methodes.length != classe.getNbMethode())
			return true;

		for(int cptMethode = 0; cptMethode < this.Parametres.length; cptMethode++)
			if(this.Parametres[cptMethode].length != classe.getMethode(cptMethode).getNbParametre())
				return true;

		return false;
	}

	private JPanel preparerContenu()
	{
		JPanel contenu = new JPanel();
		JPanel haut    = new JPanel(new BorderLayout());

		contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
		haut.add(contenu, BorderLayout.NORTH);

		this.setLayout(new BorderLayout());
		this.setPreferredSize(new Dimension(340, 300));
		this.setMinimumSize(new Dimension(300, 300));
		this.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));
		this.setBorder(BorderFactory.createTitledBorder("Modifications"));
		this.add(new JScrollPane(haut), BorderLayout.CENTER);

		return contenu;
	}

	private JPanel creerSection(String titre)
	{
		JPanel section = new JPanel(new GridLayout(0, 2, 5, 5));

		section.setAlignmentX(Component.LEFT_ALIGNMENT);
		section.setBorder(BorderFactory.createTitledBorder(titre));

		return section;
	}

	private JPanel creerSection(String titre, JButton boutonSuppr, JButton boutonVisi)
	{
		JPanel section = new JPanel(new GridLayout(0, 2, 5, 5));
		JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
		JLabel etiquette = new JLabel(titre);

		section.setAlignmentX(Component.LEFT_ALIGNMENT);
		section.setBorder(BorderFactory.createEtchedBorder());
		etiquette.setFont(etiquette.getFont().deriveFont(java.awt.Font.BOLD));
		boutons.add(boutonVisi);
		boutons.add(boutonSuppr);
		section.add(etiquette);
		section.add(boutons);

		return section;
	}

	private JPanel creerSectionEmpilee(String titre)
	{
		JPanel section = new JPanel();

		section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
		section.setAlignmentX(Component.LEFT_ALIGNMENT);
		section.setBorder(BorderFactory.createTitledBorder(titre));

		return section;
	}

	private JLabel creerEtiquette(String texte)
	{
		JLabel etiquette = new JLabel(texte);

		etiquette.setAlignmentX(Component.LEFT_ALIGNMENT);

		return etiquette;
	}

	private JPanel creerLigneVide(String texte, JButton bouton)
	{
		JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

		ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
		ligne.add(this.creerEtiquette(texte));
		ligne.add(bouton);

		return ligne;
	}

	private void ajouterAttribut()
	{
		Classe classe = this.ctrl.getDiagramme().getClasse(this.indiceClasse);
		String nom = this.nomAttributDisponible(classe);

		this.ctrl.ajouterAttribut(classe, new Attribut("public", "String", nom, false, true, false));
		this.frameMere.afficherModification(this.indiceClasse);
		this.frameMere.actualiserPanelGraphique();
	}

	private void ajouterMethode()
	{
		Classe classe = this.ctrl.getDiagramme().getClasse(this.indiceClasse);
		String nom = this.nomMethodeDisponible(classe);

		this.ctrl.ajouterMethode(classe, new Methode("public", nom, new String[0], "void", 0, true));
		this.frameMere.afficherModification(this.indiceClasse);
		this.frameMere.actualiserPanelGraphique();
	}

	private void supprimerAttribut(int indiceAttribut)
	{
		Classe classe = this.ctrl.getDiagramme().getClasse(this.indiceClasse);
		this.ctrl.supprimerAttribut(classe, classe.getAttribut(indiceAttribut));
		this.rafraichirPanelClasse();
	}

	private void supprimerMethode(int indiceMethode)
	{
		Classe classe = this.ctrl.getDiagramme().getClasse(this.indiceClasse);
		this.ctrl.supprimerMethode(classe, classe.getMethode(indiceMethode));
		this.rafraichirPanelClasse();
	}

	private void rafraichirPanelClasse()
	{
		this.frameMere.afficherModification(this.indiceClasse);
		this.frameMere.actualiserPanelGraphique();
	}

	private void actualiserBoutonVisibilite(JButton bouton, boolean visible, String element)
	{
		String action = visible ? "Cacher" : "Afficher";

		bouton.setText(action);
		bouton.setToolTipText(action + " " + element);
	}

	private void basculerVisibiliteAttribut(int indiceAttribut)
	{
		Attribut attribut = this.ctrl.getDiagramme().getClasse(this.indiceClasse).getAttribut(indiceAttribut);
		attribut.setEstVisible(!attribut.getEstVisible());
		this.actualiserBoutonVisibilite(this.btnVisiAttribut[indiceAttribut], attribut.getEstVisible(), "cet attribut");
		this.frameMere.actualiserPanelGraphique();
	}

	private void basculerVisibiliteMethode(int indiceMethode)
	{
		Methode methode = this.ctrl.getDiagramme().getClasse(this.indiceClasse).getMethode(indiceMethode);
		methode.setEstVisible(!methode.estVisible());
		this.actualiserBoutonVisibilite(this.btnVisiMethode[indiceMethode], methode.estVisible(), "cette méthode");
		this.frameMere.actualiserPanelGraphique();
	}

	private String nomAttributDisponible(Classe classe)
	{
		int suffixe = 1;

		while(true)
		{
			String nom = suffixe == 1 ? "nouvelAttribut" : "nouvelAttribut" + suffixe;
			boolean existe = false;

			for(int cpt = 0; cpt < classe.getNbAttribut(); cpt++)
				if(nom.equals(classe.getAttribut(cpt).getNomAttribut()))
					existe = true;

			if(!existe)
				return nom;

			suffixe++;
		}
	}

	private String nomMethodeDisponible(Classe classe)
	{
		int suffixe = 1;

		while(true)
		{
			String nom = suffixe == 1 ? "nouvelleMethode" : "nouvelleMethode" + suffixe;
			boolean existe = false;

			for(int cpt = 0; cpt < classe.getNbMethode(); cpt++)
				if(nom.equals(classe.getMethode(cpt).getNomString()))
					existe = true;

			if(!existe)
				return nom;

			suffixe++;
		}
	}

	public void afficherLien(int indiceLien)
	{
		this.ctrl       = this.frameMere.getControleur();
		this.modeLien   = true;
		this.indiceLien = indiceLien;

		String nomSource = this.ctrl.getNomClasse(this.ctrl.getIndiceSourceLien(indiceLien));
		String nomCible  = this.ctrl.getNomClasse(this.ctrl.getIndiceCibleLien (indiceLien));

		JPanel contenu            = this.preparerContenu();
		JPanel sectionLien        = this.creerSection("Lien");
		JPanel sectionSource      = this.creerSection("Source : " + nomSource);
		JPanel sectionCible       = this.creerSection("Cible : "  + nomCible );
		JPanel sectionAssociation = this.creerSection("Classe-association");

		this.cmbType        = new JComboBox<String>(this.libelles(this.ctrl.getTypesLien()));
		this.cmbSens        = new JComboBox<String>(this.libelles(this.ctrl.getSensPossibles()));
		this.cmbAssociation = new JComboBox<String>();
		this.txtMultSource  = new JTextField();
		this.txtMultCible   = new JTextField();
		this.txtRoleSource  = new JTextField();
		this.txtRoleCible   = new JTextField();

		this.cmbAssociation.addItem("(aucune)");

		for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
			this.cmbAssociation.addItem(this.ctrl.getNomClasse(cpt));

		sectionLien.add(new JLabel("Type"));
		sectionLien.add(this.cmbType);
		sectionLien.add(new JLabel("Sens"));
		sectionLien.add(this.cmbSens);

		sectionSource.add(new JLabel("Multiplicité"));
		sectionSource.add(this.txtMultSource);
		sectionSource.add(new JLabel("Rôle"));
		sectionSource.add(this.txtRoleSource);

		sectionCible.add(new JLabel("Multiplicité"));
		sectionCible.add(this.txtMultCible);
		sectionCible.add(new JLabel("Rôle"));
		sectionCible.add(this.txtRoleCible);

		sectionAssociation.add(new JLabel("Classe"));
		sectionAssociation.add(this.cmbAssociation);

		contenu.add(sectionLien);
		contenu.add(sectionSource);
		contenu.add(sectionCible);
		contenu.add(sectionAssociation);

		this.afficherValeurs();

		this.cmbType       .addActionListener(this);
		this.cmbSens       .addActionListener(this);
		this.cmbAssociation.addActionListener(this);
		this.txtMultSource .addActionListener(this);
		this.txtMultCible  .addActionListener(this);
		this.txtRoleSource .addActionListener(this);
		this.txtRoleCible  .addActionListener(this);

		this.setVisible(true);
	}

	private void afficherValeurs()
	{
		this.chargement = true;

		this.cmbType       .setSelectedItem (this.libelle(this.ctrl.getTypeLien(this.indiceLien)));
		this.cmbSens       .setSelectedItem (this.libelle(this.ctrl.getSensLien(this.indiceLien)));
		this.cmbAssociation.setSelectedIndex(this.ctrl.getIndiceAssociationLien(this.indiceLien) + 1);
		this.txtMultSource .setText(this.ctrl.getMultSourceLien(this.indiceLien));
		this.txtMultCible  .setText(this.ctrl.getMultCibleLien (this.indiceLien));
		this.txtRoleSource .setText(this.ctrl.getRoleSourceLien(this.indiceLien));
		this.txtRoleCible  .setText(this.ctrl.getRoleCibleLien (this.indiceLien));

		this.chargement = false;
	}

	private void modifierLien()
	{
		if(this.chargement) return;

		String erreur = this.ctrl.modifierLien(this.indiceLien,
		                                         this.cmbType.getSelectedIndex(),
		                                         this.cmbSens.getSelectedIndex(),
		                                         this.txtMultSource.getText(),
		                                         this.txtMultCible .getText(),
		                                         this.txtRoleSource.getText(),
		                                         this.txtRoleCible .getText(),
		                                         this.cmbAssociation.getSelectedIndex() - 1);

		if(erreur != null)
			JOptionPane.showMessageDialog(this, erreur, "Modification impossible", JOptionPane.ERROR_MESSAGE);

		this.afficherValeurs();
		this.frameMere.actualiserPanelGraphique();
	}

	private String libelle(String nom)
	{
		return nom.toLowerCase(Locale.ROOT).replace('_', ' ');
	}

	private String[] libelles(String[] noms)
	{
		String[] libelles = new String[noms.length];

		for(int cpt = 0; cpt < noms.length; cpt++)
			libelles[cpt] = this.libelle(noms[cpt]);

		return libelles;
	}

	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource() == this.btnAjouterAttribut)
		{
			this.ajouterAttribut();
			return;
		}

		else if(e.getSource() == this.btnAjouterMethode)
		{
			this.ajouterMethode();
			return;
		}

		else if(this.modeLien)
		{
			this.modifierLien();
			return;
		}
		else
		{
			for(int cpt = 0; cpt < this.btnSupprimerAttribut.length; cpt++)
			{
				if(e.getSource() == this.btnSupprimerAttribut[cpt])
				{
					this.supprimerAttribut(cpt);
					return;
				}
				else if(e.getSource() == this.btnVisiAttribut[cpt])
				{
					this.basculerVisibiliteAttribut(cpt);
					return;
				}
			}

			for(int cpt = 0; cpt < this.btnSupprimerMethode.length; cpt++)
			{
				if(e.getSource() == this.btnSupprimerMethode[cpt])
				{
					this.supprimerMethode(cpt);
					return;
				}
				else if(e.getSource() == this.btnVisiMethode[cpt])
				{
					this.basculerVisibiliteMethode(cpt);
					return;
				}
			}
		}

		String erreur = null;

		if(e.getSource() == this.nomClasse)
			erreur = this.ctrl.modifierClasse(this.indiceClasse, this.nomClasse.getText());

		for( int cptAttribut = 0 ; cptAttribut < this.Attributs.length ; cptAttribut++)
		{
			if (e.getSource() == this.Attributs[cptAttribut])
				erreur = this.ctrl.modifierAttritbut(this.indiceClasse, cptAttribut, this.Attributs[cptAttribut].getText());

			if (e.getSource() == this.TypesAttributs[cptAttribut])
				erreur = this.ctrl.modifierTypeAttribut(this.indiceClasse, cptAttribut, this.TypesAttributs[cptAttribut].getText());
		}

		for( int cptMethode = 0 ; cptMethode < this.Methodes.length ; cptMethode++)
		{
			if (e.getSource() == this.Methodes[cptMethode])
				erreur = this.ctrl.modifierMethode(this.indiceClasse, cptMethode, this.Methodes[cptMethode].getText());

			if (e.getSource() == this.RetoursMethodes[cptMethode])
				erreur = this.ctrl.modifierRetourMethode(this.indiceClasse, cptMethode, this.RetoursMethodes[cptMethode].getText());

			for( int cptParametre = 0 ; cptParametre < this.Parametres[cptMethode].length ; cptParametre++)
			{
				if (e.getSource() == this.Parametres[cptMethode][cptParametre])
					erreur = this.ctrl.modifierParametre(this.indiceClasse, cptMethode, cptParametre, this.Parametres[cptMethode][cptParametre].getText());
			}
		}

		if(erreur != null)
			JOptionPane.showMessageDialog(this, erreur, "Valeur invalide", JOptionPane.ERROR_MESSAGE);

		this.rafraichirClasse();

		this.frameMere.actualiserPanelGraphique();
		this.frameMere.getPanelParametrage().majArbre();
	}

	public void actualiser()
	{
		if(this.modeLien)
		{
			this.afficherValeurs();
		}
		else if(this.ctrl != null && this.indiceClasse >= 0 && this.indiceClasse < this.ctrl.getNbClasse())
		{
			Classe classe = this.ctrl.getDiagramme().getClasse(this.indiceClasse);

			if(this.structureModifiee(classe))
			{
				this.frameMere.afficherModification(this.indiceClasse);
				return;
			}

			this.rafraichirClasse();
		}

		this.revalidate();
		this.repaint();
	}
}