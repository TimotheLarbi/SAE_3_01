package IHM;

import Controleur.Controleur;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Component;
import java.awt.Image;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import java.awt.event.*;

import java.text.Normalizer;

import java.util.Locale;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import javax.swing.BoxLayout;
import javax.swing.plaf.basic.BasicToggleButtonUI;

public class PanelModification extends JPanel  implements ActionListener, MouseListener
{
	private static final ImageIcon ICONE_CACHER = new ImageIcon(
		new ImageIcon("./images/cacher.png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)
	);
	private static final ImageIcon ICONE_AFFICHER = new ImageIcon(
		new ImageIcon("./images/afficher.png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)
	);
	private static final ImageIcon ICONE_SUPPRIMER = new ImageIcon(
		new ImageIcon("./images/supprimer.png").getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH)
	);
	private static final ImageIcon ICONE_REPLIE = creerIconeFleche(true );
	private static final ImageIcon ICONE_DEPLIE = creerIconeFleche(false);

	private static final int LARGEUR_LIBELLE = 90;

	private static ArrayList<String> repliees       = new ArrayList<String>();
	private static int               derniereClasse = -1;

	private Frame frameMere;
	private JTextField   nomClasse;
	private JTextField   stereotype;
	private JTextField   propriete;

	private JTextField[] Attributs;
	private JTextField[] visibiliteAttribut ;
	private JCheckBox[]  finalAttribut;
	private JCheckBox[]  statiqueAttribut;


	private JTextField[] Methodes;

	private JTextField[] visibiliteMethode;
	private JCheckBox[]  FeuilleMethode   ;
	private JCheckBox[]  GeleMethode      ;
	private JCheckBox[]  AbstraitMethode  ;
	private JCheckBox[]  statiqueMethode  ;

	private JTextField[] TypesAttributs;
	private JTextField[] RetoursMethodes;
	private JTextField[][] Parametres;
	private JTextField[]   Coordonees;
	private int            indiceClasse;

	private Controleur         ctrl;
	private boolean            modeLien;
	private int                indiceLien;
	private boolean            chargement;
	private JComboBox<String>  cmbType;
	private JComboBox<String>  cmbSens;
	private JComboBox<String>  cmbAssociation;
	private JTextField         txtMultSource;
	private JTextField         txtMultCible;
	private JTextField         txtRoleSource;
	private JTextField         txtRoleCible;
	private JButton            btnAjouterAttribut;
	private JButton            btnAjouterMethode;
	private JButton[]          btnAjouterParametre;
	private JButton[][]        btnSupprimerParametre;
	private JButton[]          btnVisiAttribut;
	private JButton[]          btnVisiMethode;
	private JButton[]          btnSupprimerAttribut;
	private JButton[]          btnSupprimerMethode;
	private JButton[]          btnLiens;
	private ArrayList<Integer> indicesLiens;
	private JToggleButton      btnTousAttributs;
	private JToggleButton      btnToutesMethodes;
	private JToggleButton      btnTousLiens;

	private ArrayList<Integer> indicesAssociation;

	private ArrayList<JButton> btnTitres          = new ArrayList<JButton>();
	private ArrayList<JPanel>  contenusRepliables = new ArrayList<JPanel>();
	private ArrayList<String>  clesRepliables     = new ArrayList<String>();

	public PanelModification(Frame frameMere, int indiceClasse)
	{
		this.frameMere    = frameMere;
		this.indiceClasse = indiceClasse;
		this.Coordonees   = new JTextField[2];

		if (indiceClasse != -1)
		{
			this.ctrl = this.frameMere.getControleur();

			if (indiceClasse != derniereClasse)
			{
				this.oublierRepliees("A");
				this.oublierRepliees("M");
				derniereClasse = indiceClasse;
			}

			int nbAttribut = this.ctrl.getNbAttribut(indiceClasse);
			int nbMethode  = this.ctrl.getNbMethode(indiceClasse);

			JPanel contenu            = this.preparerContenu    ();
			JPanel sectionClasse      = this.creerSection       ("Classe");
			JPanel sectionCoordonnees = this.creerSection       ("Coordonnees");
			JPanel sectionAttribut    = this.creerListeEmpilee  ();
			JPanel sectionMethode     = this.creerListeEmpilee  ();
			JPanel sectionLiens       = this.creerSectionEmpilee("Liens");
			JPanel sectionAffichage   = this.creerSectionAffichage();

			this.btnTousAttributs  = this.creerBoutonAffichage("Attributs", "Masquer / afficher tous les attributs de cette classe");
			this.btnToutesMethodes = this.creerBoutonAffichage("Méthodes" , "Masquer / afficher toutes les méthodes de cette classe");
			this.btnTousLiens      = this.creerBoutonAffichage("Liens"    , "Masquer / afficher tous les liens de cette classe");

			sectionAffichage.add(this.btnTousAttributs);
			sectionAffichage.add(this.btnToutesMethodes);
			sectionAffichage.add(this.btnTousLiens);

			ImageIcon iconeAjouter = new ImageIcon(
				new ImageIcon("./images/ajouter.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)
			);

			this.btnAjouterAttribut = new JButton("Ajouter un attribut", iconeAjouter);
			this.btnAjouterAttribut.setBorderPainted(false);
			this.btnAjouterAttribut.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
			this.btnAjouterAttribut.setContentAreaFilled(false);
			this.btnAjouterAttribut.setOpaque(false);
			this.btnAjouterAttribut.setFocusPainted(false);
			this.btnAjouterAttribut.addMouseListener(this);

			this.btnAjouterMethode  = new JButton("Ajouter une méthode", iconeAjouter);
			this.btnAjouterMethode.setBorderPainted(false);
			this.btnAjouterMethode.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
			this.btnAjouterMethode.setContentAreaFilled(false);
			this.btnAjouterMethode.setOpaque(false);
			this.btnAjouterMethode.setFocusPainted(false);
			this.btnAjouterMethode.addMouseListener(this);

			this.btnAjouterAttribut.setAlignmentX(Component.LEFT_ALIGNMENT);
			this.btnAjouterMethode .setAlignmentX(Component.LEFT_ALIGNMENT);
			this.btnAjouterAttribut.setMaximumSize(new Dimension(Integer.MAX_VALUE, this.btnAjouterAttribut.getPreferredSize().height));
			this.btnAjouterMethode .setMaximumSize(new Dimension(Integer.MAX_VALUE, this.btnAjouterMethode .getPreferredSize().height));
			this.btnAjouterAttribut.addActionListener(this);
			this.btnAjouterMethode .addActionListener(this);

			this.Attributs       = new JTextField[nbAttribut];
			this.TypesAttributs  = new JTextField[nbAttribut];
			this.visibiliteAttribut = new JTextField[nbAttribut];
			this.finalAttribut      = new JCheckBox[nbAttribut];
			this.statiqueAttribut   = new JCheckBox[nbAttribut];


			this.Methodes        = new JTextField[nbMethode];
			this.RetoursMethodes = new JTextField[nbMethode];
			this.Parametres      = new JTextField[nbMethode][];
			this.visibiliteMethode = new JTextField[nbMethode];

			this.FeuilleMethode    = new JCheckBox[nbMethode];
			this.GeleMethode       = new JCheckBox[nbMethode];
			this.AbstraitMethode   = new JCheckBox[nbMethode];
			this.statiqueMethode   = new JCheckBox[nbMethode];

			this.btnVisiAttribut       = new JButton[nbAttribut];
			this.btnVisiMethode        = new JButton[nbMethode ];
			this.btnSupprimerAttribut  = new JButton[nbAttribut];
			this.btnSupprimerMethode   = new JButton[nbMethode ];
			this.btnAjouterParametre   = new JButton[nbMethode ];
			this.btnSupprimerParametre = new JButton[nbMethode ][];

			this.nomClasse = new JTextField();
			this.nomClasse.addActionListener(this);

			this.ajouterChamp(sectionClasse, "Nom", this.nomClasse);

			
			this.Coordonees[0] = new JTextField(String.valueOf(this.frameMere.getControleur().getXClasse(indiceClasse)));
			this.Coordonees[1] = new JTextField(String.valueOf(this.frameMere.getControleur().getYClasse(indiceClasse)));

			this.Coordonees[0].addActionListener(this);
			this.Coordonees[1].addActionListener(this);
			
			this.ajouterChamp(sectionCoordonnees, "X", this.Coordonees[0]);
			this.ajouterChamp(sectionCoordonnees, "Y", this.Coordonees[1]);

			this.stereotype = new JTextField(String.valueOf(this.frameMere.getControleur().getStereotypeClasse(indiceClasse)));
			this.propriete  = new JTextField(String.valueOf(this.frameMere.getControleur().getProprietesClasse(indiceClasse)));

			this.stereotype.addActionListener(this);
			this.propriete.addActionListener(this);
			
			this.ajouterChamp(sectionClasse, "stereotype", this.stereotype );
			this.ajouterChamp(sectionClasse, "propriete" , this.propriete  );

			if(nbAttribut == 0)
				sectionAttribut.add(this.creerLigneVide("Aucun attribut", this.btnAjouterAttribut));

			for (int cptAttribut = 0 ; cptAttribut < nbAttribut ; cptAttribut++)
			{
				this.btnSupprimerAttribut[cptAttribut] = this.creerBoutonSupprimer("cet attribut");
				this.btnVisiAttribut[cptAttribut] = this.creerBoutonAction();
				this.actualiserBoutonVisibilite(
					this.btnVisiAttribut[cptAttribut],
					this.ctrl.estAttributVisible(indiceClasse, cptAttribut),
					"cet attribut");

				JPanel attribut      = new JPanel(new GridLayout(0, 1, 5, 5));
				JPanel carteAttribut = this.creerCarte("Attribut " + (cptAttribut + 1), "A" + cptAttribut, attribut, this.btnVisiAttribut[cptAttribut], this.btnSupprimerAttribut[cptAttribut]);

				this.Attributs     [cptAttribut] = new JTextField();
				this.TypesAttributs[cptAttribut] = new JTextField();

				this.visibiliteAttribut[cptAttribut] = new JTextField();
				this.finalAttribut     [cptAttribut] = new JCheckBox();
				this.statiqueAttribut  [cptAttribut] = new JCheckBox();

				this.Attributs     [cptAttribut].addActionListener(this);
				this.TypesAttributs[cptAttribut].addActionListener(this);

				this.visibiliteAttribut[cptAttribut].addActionListener(this);
				this.finalAttribut     [cptAttribut].addActionListener(this);
				this.statiqueAttribut  [cptAttribut].addActionListener(this);

				this.ajouterChamp(attribut, "Nom", this.Attributs[cptAttribut]);
				this.ajouterChamp(attribut, "Type", this.TypesAttributs[cptAttribut]);

				this.ajouterChamp(attribut, "Visibilite", this.visibiliteAttribut[cptAttribut]);
				this.ajouterChamp(attribut, "Final"     , this.finalAttribut     [cptAttribut]);
				this.ajouterChamp(attribut, "statique"  , this.statiqueAttribut  [cptAttribut]);

				sectionAttribut.add(carteAttribut);
			}

			if(nbAttribut > 0)
				sectionAttribut.add(this.btnAjouterAttribut);

			if(nbMethode == 0)
				sectionMethode.add(this.creerLigneVide("Aucune méthode", this.btnAjouterMethode));

			for (int cptMethode = 0 ; cptMethode < nbMethode ; cptMethode++)
			{
				int    nbParametre = this.ctrl.getNbParametre(indiceClasse, cptMethode);
				this.btnSupprimerMethode[cptMethode] = this.creerBoutonSupprimer("cette méthode");
				this.btnVisiMethode[cptMethode] = this.creerBoutonAction();
				this.actualiserBoutonVisibilite(
					this.btnVisiMethode[cptMethode],
					this.ctrl.estMethodeVisible(indiceClasse, cptMethode),
					"cette méthode");

				JPanel methode       = new JPanel(new GridLayout(0, 1, 5, 5));
				JPanel carteMethode  = this.creerCarte("Méthode " + (cptMethode + 1), "M" + cptMethode, methode, this.btnVisiMethode[cptMethode], this.btnSupprimerMethode[cptMethode]);

				this.Methodes       [cptMethode] = new JTextField();
				this.RetoursMethodes[cptMethode] = new JTextField();

				this.visibiliteMethode[cptMethode] = new JTextField();
				this.FeuilleMethode   [cptMethode] = new JCheckBox();
				this.GeleMethode      [cptMethode] = new JCheckBox();
				this.AbstraitMethode  [cptMethode] = new JCheckBox();
				this.statiqueMethode  [cptMethode] = new JCheckBox();

				this.Parametres     [cptMethode] = new JTextField[nbParametre];

				this.Methodes       [cptMethode].addActionListener(this);
				this.RetoursMethodes[cptMethode].addActionListener(this);
				this.visibiliteMethode[cptMethode].addActionListener(this);
				this.FeuilleMethode   [cptMethode].addActionListener(this);
                this.GeleMethode      [cptMethode].addActionListener(this);
				this.AbstraitMethode  [cptMethode].addActionListener(this);
				this.statiqueMethode  [cptMethode].addActionListener(this);

				this.ajouterChamp(methode, "Nom"       , this.Methodes         [cptMethode]);
				this.ajouterChamp(methode, "Retour"    , this.RetoursMethodes  [cptMethode]);

				this.ajouterChamp(methode, "visibilite ", this.visibiliteMethode[cptMethode] );
				this.ajouterChamp(methode, "Feuille "   , this.FeuilleMethode   [cptMethode] );
				this.ajouterChamp(methode, "Gele "      , this.GeleMethode      [cptMethode] );
				this.ajouterChamp(methode, "Abstrait"   , this.AbstraitMethode  [cptMethode] );
				this.ajouterChamp(methode, "statique"   , this.statiqueMethode  [cptMethode] );

				this.btnSupprimerParametre[cptMethode] = new JButton[nbParametre];
				for (int cptParametre = 0 ; cptParametre < nbParametre ; cptParametre++)
				{
					this.Parametres[cptMethode][cptParametre] = new JTextField();
					this.Parametres[cptMethode][cptParametre].addActionListener(this);

					this.btnSupprimerParametre[cptMethode][cptParametre] = this.creerBoutonSupprimer("ce paramètre");

					JPanel ligneParam = new JPanel(new BorderLayout(5, 0));
					ligneParam.add(this.Parametres[cptMethode][cptParametre], BorderLayout.CENTER);
					ligneParam.add(this.btnSupprimerParametre[cptMethode][cptParametre], BorderLayout.EAST);

					this.ajouterChamp(methode, "Paramètre " + (cptParametre + 1), ligneParam);

				}
				this.btnAjouterParametre[cptMethode] = new JButton("Ajouter un paramètre", iconeAjouter);
				this.btnAjouterParametre[cptMethode].setBorderPainted(false);
				this.btnAjouterParametre[cptMethode].setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
				this.btnAjouterParametre[cptMethode].setContentAreaFilled(false);
				this.btnAjouterParametre[cptMethode].setOpaque(false);
				this.btnAjouterParametre[cptMethode].setFocusPainted(false);
				this.btnAjouterParametre[cptMethode].setHorizontalAlignment(JButton.LEFT);
				this.btnAjouterParametre[cptMethode].addMouseListener(this);
				this.btnAjouterParametre[cptMethode].addActionListener(this);

				methode.add(this.btnAjouterParametre[cptMethode]);

				sectionMethode.add(carteMethode);
			}

			if(nbMethode > 0)
				sectionMethode.add(this.btnAjouterMethode);

			this.indicesLiens = new ArrayList<Integer>(this.ctrl.getIndicesLiensClasse(indiceClasse));
			this.btnLiens     = new JButton[this.indicesLiens.size()];

			if(this.btnLiens.length == 0)
				sectionLiens.add(new JLabel("Aucun lien"));

			for (int cptLien = 0 ; cptLien < this.btnLiens.length ; cptLien++)
			{
				this.btnLiens[cptLien] = this.creerBoutonLien();
				sectionLiens.add(this.btnLiens[cptLien]);
			}

			contenu.add(sectionAffichage);
			contenu.add(sectionClasse);
			contenu.add(sectionCoordonnees);
			contenu.add(this.creerRepliable("Attributs (" + nbAttribut + ")", "GA", sectionAttribut, null, 0));
			contenu.add(this.creerRepliable("Méthodes (" + nbMethode + ")" , "GM", sectionMethode  , null, 0));
			contenu.add(sectionLiens);

			this.rafraichirClasse();

			this.setVisible(true);
		}
	}

	private void rafraichirClasse()
	{
		int indice = this.indiceClasse;

		this.nomClasse.setText(this.ctrl.getNomClasse(indice));

		for (int cptAttribut = 0 ; cptAttribut < this.Attributs.length ; cptAttribut++)
		{
			metier.Attribut a = this.ctrl.getDiagramme().getClasse(indice).getAttribut(cptAttribut);

			this.Attributs         [cptAttribut].setText(this.ctrl.getNomAttribut(indice, cptAttribut));
			this.TypesAttributs    [cptAttribut].setText(this.ctrl.getTypeAttribut(indice, cptAttribut));
			this.visibiliteAttribut[cptAttribut].setText(a.getVisibiliteAttribut());
			this.finalAttribut     [cptAttribut].setSelected(a.estFinale());
			this.statiqueAttribut  [cptAttribut].setSelected(a.estStatique());
			this.actualiserBoutonVisibilite(this.btnVisiAttribut[cptAttribut], this.ctrl.estAttributVisible(indice, cptAttribut), "cet attribut");
		}

		this.Coordonees[0].setText(String.valueOf(this.ctrl.getDiagramme().getClasse(indice).getX()));
		this.Coordonees[1].setText(String.valueOf(this.ctrl.getDiagramme().getClasse(indice).getY()));

		for (int cptMethode = 0 ; cptMethode < this.Methodes.length ; cptMethode++)
		{
			String retour = this.ctrl.getRetourMethode(indice, cptMethode);

			if(retour == null)
				retour = "";

			this.Methodes       [cptMethode].setText(this.ctrl.getNomMethode(indice, cptMethode));
			this.RetoursMethodes[cptMethode].setText(retour);
			this.actualiserBoutonVisibilite(this.btnVisiMethode[cptMethode], this.ctrl.estMethodeVisible(indice, cptMethode), "cette méthode");
			metier.Methode methode = this.ctrl.getDiagramme().getClasse(indice).getMethode(cptMethode);
			this.visibiliteMethode[cptMethode].setText(methode.getVisibiliteMethode());
			this.FeuilleMethode[cptMethode].setSelected(methode.getEstFeuille());
			this.GeleMethode[cptMethode].setSelected(methode.getEstGele());
			this.AbstraitMethode[cptMethode].setSelected(methode.getEstAbstraite());
			this.statiqueMethode[cptMethode].setSelected(methode.getEstStatique());
			for (int cptParametre = 0 ; cptParametre < this.Parametres[cptMethode].length ; cptParametre++)
				this.Parametres[cptMethode][cptParametre].setText(this.ctrl.getParametreMethode(indice, cptMethode, cptParametre));
		}

		for (int cptLien = 0 ; cptLien < this.btnLiens.length ; cptLien++)
			this.btnLiens[cptLien].setText(this.libelleLien(this.indicesLiens.get(cptLien)));

		this.btnTousAttributs .setSelected(this.ctrl.tousAttributsAffiches(this.indiceClasse));
		this.btnToutesMethodes.setSelected(this.ctrl.tousMethodesAffiches (this.indiceClasse));
		this.btnTousLiens     .setSelected(this.ctrl.tousLiensAffiches    (this.indiceClasse));
		this.actualiserStyleBoutonAffichage(this.btnTousAttributs);
		this.actualiserStyleBoutonAffichage(this.btnToutesMethodes);
		this.actualiserStyleBoutonAffichage(this.btnTousLiens);
	}

	private boolean structureModifiee()
	{
		if(this.Attributs.length != this.ctrl.getNbAttribut(this.indiceClasse)
		|| this.Methodes.length != this.ctrl.getNbMethode(this.indiceClasse)
		|| !this.indicesLiens.equals(this.ctrl.getIndicesLiensClasse(this.indiceClasse)))
			return true;

		for(int cptMethode = 0; cptMethode < this.Parametres.length; cptMethode++)
			if(this.Parametres[cptMethode].length != this.ctrl.getNbParametre(this.indiceClasse, cptMethode))
				return true;

		return false;
	}

	private JPanel preparerContenu()
	{
		JPanel contenu = new JPanel();
		JPanel haut    = new JPanel(new BorderLayout())
		{
			public Dimension getPreferredSize()
			{
				return new Dimension(0, super.getPreferredSize().height);
			}
		};

		JScrollPane scroll = new JScrollPane(haut);

		contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
		haut.add(contenu, BorderLayout.NORTH);

		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(20);
		scroll.getVerticalScrollBar().setBlockIncrement(100);

		this.setLayout(new BorderLayout());
		this.setPreferredSize(new Dimension(340, 300));
		this.setMinimumSize(new Dimension(300, 300));
		this.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));
		this.setBorder(BorderFactory.createTitledBorder("Modifications"));
		this.add(scroll, BorderLayout.CENTER);

		return contenu;
	}

	private JPanel creerSection(String titre)
	{
		JPanel section = new JPanel(new GridLayout(0, 1, 5, 5));

		section.setAlignmentX(Component.LEFT_ALIGNMENT);
		section.setBorder(BorderFactory.createTitledBorder(titre));

		return section;
	}

	private void ajouterChamp(JPanel section, String titre, Component champ)
	{
		JPanel ligne   = new JPanel(new BorderLayout(5, 0));
		JLabel libelle = new JLabel(titre);

		libelle.setPreferredSize(new Dimension(LARGEUR_LIBELLE, libelle.getPreferredSize().height));

		ligne.add(libelle, BorderLayout.WEST);
		ligne.add(champ, champ instanceof JCheckBox ? BorderLayout.EAST : BorderLayout.CENTER);

		section.add(ligne);
	}

	private JPanel creerCarte(String titre, String cle, JPanel champs, JButton boutonVisi, JButton boutonSuppr)
	{
		JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

		boutons.add(boutonVisi);
		boutons.add(boutonSuppr);

		return this.creerRepliable(titre, cle, champs, boutons, 20);
	}

	private JPanel creerRepliable(String titre, String cle, JPanel contenu, JPanel boutons, int retrait)
	{
		JButton btnTitre  = new JButton(titre);
		JPanel  entete    = new JPanel(new BorderLayout());
		JPanel  repliable = new JPanel(new BorderLayout());

		btnTitre.setHorizontalAlignment(JButton.LEFT);
		btnTitre.setBorderPainted(false);
		btnTitre.setBorder(BorderFactory.createEmptyBorder(3, 3 + retrait, 3, 3));
		btnTitre.setContentAreaFilled(false);
		btnTitre.setOpaque(false);
		btnTitre.setFocusPainted(false);
		btnTitre.setIconTextGap(6);

		entete.add(btnTitre, BorderLayout.CENTER);

		if (boutons != null)
			entete.add(boutons, BorderLayout.EAST);

		repliable.setAlignmentX(Component.LEFT_ALIGNMENT);
		repliable.setBorder(BorderFactory.createEtchedBorder());
		repliable.add(entete  , BorderLayout.NORTH );
		repliable.add(contenu , BorderLayout.CENTER);

		this.appliquerRepli(btnTitre, contenu, repliees.contains(cle));

		btnTitre.addActionListener(this);
		this.btnTitres.add(btnTitre);
		this.contenusRepliables.add(contenu);
		this.clesRepliables.add(cle);

		return repliable;
	}

	private void basculerRepli(int indice)
	{
		JButton btnTitre = this.btnTitres.get(indice);
		JPanel  contenu  = this.contenusRepliables.get(indice);
		String  cle      = this.clesRepliables.get(indice);
		boolean replier  = contenu.isVisible();

		if (replier)
			repliees.add(cle);
		else
			repliees.remove(cle);

		this.appliquerRepli(btnTitre, contenu, replier);
		contenu.getParent().revalidate();
		contenu.getParent().repaint();
	}

	private void oublierRepliees(String prefixe)
	{
		for (int cpt = repliees.size() - 1; cpt >= 0; cpt--)
		{
			if (repliees.get(cpt).startsWith(prefixe))
				repliees.remove(cpt);
		}
	}

	private void appliquerRepli(JButton btnTitre, JPanel contenu, boolean replie)
	{
		contenu.setVisible(!replie);
		btnTitre.setIcon(replie ? ICONE_REPLIE : ICONE_DEPLIE);
		btnTitre.setToolTipText(replie ? "Déplier" : "Replier");
	}

	private static ImageIcon creerIconeFleche(boolean versDroite)
	{
		BufferedImage image   = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
		Graphics2D    g2      = image.createGraphics();
		Color         couleur = UIManager.getColor("Button.foreground");

		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(couleur != null ? couleur : Color.DARK_GRAY);

		if (versDroite)
			g2.fillPolygon(new int[] { 2, 2, 8 }, new int[] { 0, 10, 5 }, 3);
		else
			g2.fillPolygon(new int[] { 0, 10, 5 }, new int[] { 2, 2, 8 }, 3);

		g2.dispose();

		return new ImageIcon(image);
	}

	private JPanel creerSectionAffichage()
	{
		JPanel section = new JPanel(new GridLayout(1, 3, 5, 5));

		section.setAlignmentX(Component.LEFT_ALIGNMENT);
		section.setBorder(BorderFactory.createTitledBorder("Affichage de la classe"));

		return section;
	}

	private JToggleButton creerBoutonAffichage(String texte, String info)
	{
		JToggleButton bouton = new JToggleButton(texte, true);

		bouton.setUI(new BasicToggleButtonUI());
		bouton.setToolTipText(info);
		bouton.setFocusPainted(false);
		bouton.setMargin(new Insets(2, 4, 2, 4));
		bouton.setOpaque(true);
		this.actualiserStyleBoutonAffichage(bouton);
		bouton.addActionListener(this);

		return bouton;
	}

	private void actualiserStyleBoutonAffichage(JToggleButton bouton)
	{
		bouton.setBackground(bouton.isSelected() ? new Color(160, 190, 230) : Color.LIGHT_GRAY);
	}

	private JPanel creerListeEmpilee()
	{
		JPanel liste = new JPanel();

		liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
		liste.setAlignmentX(Component.LEFT_ALIGNMENT);

		return liste;
	}

	private JPanel creerSectionEmpilee(String titre)
	{
		JPanel section = new JPanel();

		section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
		section.setAlignmentX(Component.LEFT_ALIGNMENT);
		section.setBorder(BorderFactory.createTitledBorder(titre));

		return section;
	}

	private JButton creerBoutonAction()
	{
		JButton bouton = new JButton();

		bouton.setBorderPainted(false);
		bouton.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
		bouton.setContentAreaFilled(false);
		bouton.setOpaque(false);
		bouton.setFocusPainted(false);
		bouton.addActionListener(this);
		bouton.addMouseListener(this);

		return bouton;
	}

	private JButton creerBoutonLien()
	{
		JButton bouton = this.creerBoutonAction();

		bouton.setHorizontalAlignment(JButton.LEFT);
		bouton.setAlignmentX(Component.LEFT_ALIGNMENT);
		bouton.setMaximumSize(new Dimension(Integer.MAX_VALUE, bouton.getPreferredSize().height + 10));
		bouton.setToolTipText("Sélectionner ce lien");

		return bouton;
	}

	private String libelleLien(int indiceLien)
	{
		String libelle = this.ctrl.getNomSourceLien(indiceLien) + " → " + this.ctrl.getNomCibleLien(indiceLien) + " (" + this.libelle(this.ctrl.getTypeLien(indiceLien)) + ")";

		if(this.ctrl.getIndiceAssociationLien(indiceLien) == this.indiceClasse)
			libelle += " - classe-association";

		return libelle;
	}

	private JButton creerBoutonSupprimer(String element)
	{
		JButton bouton = this.creerBoutonAction();

		bouton.setIcon(ICONE_SUPPRIMER);
		bouton.setToolTipText("Supprimer " + element);

		return bouton;
	}

	private JPanel creerLigneVide(String texte, JButton bouton)
	{
		JPanel ligne = new JPanel();
		JLabel etiquette = new JLabel(texte);

		ligne.setLayout(new BoxLayout(ligne, BoxLayout.Y_AXIS));
		ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
		etiquette.setAlignmentX(Component.LEFT_ALIGNMENT);
		ligne.add(etiquette);
		ligne.add(bouton);

		return ligne;
	}

	private void ajouterAttribut()
	{
		this.ctrl.ajouterAttribut(this.indiceClasse);
		this.rafraichirPanelClasse();
	}

	private void ajouterMethode()
	{
		this.ctrl.ajouterMethode(this.indiceClasse);
		this.rafraichirPanelClasse();
	}

	private void supprimerAttribut(int indiceAttribut)
	{
		this.ctrl.supprimerAttribut(this.indiceClasse, indiceAttribut);
		this.oublierRepliees("A");
		this.rafraichirPanelClasse();
	}

	private void supprimerMethode(int indiceMethode)
	{
		this.ctrl.supprimerMethode(this.indiceClasse, indiceMethode);
		this.oublierRepliees("M");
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

		bouton.setIcon(visible ? ICONE_CACHER : ICONE_AFFICHER);
		bouton.setToolTipText(action + " " + element);
	}

	private void basculerVisibiliteAttribut(int indiceAttribut)
	{
		boolean visible = !this.ctrl.estAttributVisible(this.indiceClasse, indiceAttribut);
		this.ctrl.setVisibiliteAttribut(this.indiceClasse, indiceAttribut, visible);
		this.actualiserBoutonVisibilite(this.btnVisiAttribut[indiceAttribut], visible, "cet attribut");
		this.frameMere.actualiserPanelGraphique();
	}

	private void basculerVisibiliteMethode(int indiceMethode)
	{
		boolean visible = !this.ctrl.estMethodeVisible(this.indiceClasse, indiceMethode);
		this.ctrl.setVisibiliteMethode(this.indiceClasse, indiceMethode, visible);
		this.actualiserBoutonVisibilite(this.btnVisiMethode[indiceMethode], visible, "cette méthode");
		this.frameMere.actualiserPanelGraphique();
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

		this.cmbType            = new JComboBox<String>(this.libelles(this.ctrl.getTypesLien()));
		this.cmbSens            = new JComboBox<String>(this.libelles(this.ctrl.getSensPossibles()));
		this.cmbAssociation     = new JComboBox<String>();
		this.indicesAssociation = new ArrayList<Integer>();
		this.txtMultSource      = new JTextField();
		this.txtMultCible       = new JTextField();
		this.txtRoleSource      = new JTextField();
		this.txtRoleCible       = new JTextField();

		this.ajouterChamp(sectionLien, "Type", this.cmbType);
		this.ajouterChamp(sectionLien, "Sens", this.cmbSens);
		this.ajouterChamp(sectionSource, "Multiplicité", this.txtMultSource);
		this.ajouterChamp(sectionSource, "Rôle", this.txtRoleSource);
		this.ajouterChamp(sectionCible, "Multiplicité", this.txtMultCible);
		this.ajouterChamp(sectionCible, "Rôle", this.txtRoleCible);
		this.ajouterChamp(sectionAssociation, "Classe", this.cmbAssociation);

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
		this.remplirSens();
		this.remplirAssociation();
		this.txtMultSource .setText(this.ctrl.getMultSourceLien(this.indiceLien));
		this.txtMultCible  .setText(this.ctrl.getMultCibleLien (this.indiceLien));
		this.txtRoleSource .setText(this.ctrl.getRoleSourceLien(this.indiceLien));
		this.txtRoleCible  .setText(this.ctrl.getRoleCibleLien (this.indiceLien));

		boolean association = this.ctrl.getTypeLien(this.indiceLien).equals("ASSOCIATION");

		this.txtMultSource .setEnabled(association);
		this.txtMultCible  .setEnabled(association);
		this.txtRoleSource .setEnabled(association);
		this.txtRoleCible  .setEnabled(association);
		this.cmbAssociation.setEnabled(association);

		this.chargement = false;
	}

	private void remplirAssociation()
	{
		int indiceSource = this.ctrl.getIndiceSourceLien(this.indiceLien);
		int indiceCible  = this.ctrl.getIndiceCibleLien (this.indiceLien);

		this.cmbAssociation.removeAllItems();
		this.indicesAssociation.clear();

		this.cmbAssociation.addItem("(aucune)");
		this.indicesAssociation.add(-1);

		for(int cpt = 0; cpt < this.ctrl.getNbClasse(); cpt++)
		{
			if(cpt != indiceSource && cpt != indiceCible)
			{
				this.cmbAssociation.addItem(this.ctrl.getNomClasse(cpt));
				this.indicesAssociation.add(cpt);
			}
		}

		this.cmbAssociation.addItem("(nouvelle classe)");
		this.cmbAssociation.setSelectedIndex(this.indicesAssociation.indexOf(this.ctrl.getIndiceAssociationLien(this.indiceLien)));
	}

	private void modifierLien()
	{
		if(this.chargement) return;

		int choix = this.cmbAssociation.getSelectedIndex();

		if(choix == this.indicesAssociation.size())
		{
			this.ctrl.ajouterClasseAssociation(this.indiceLien);
			this.afficherValeurs();
			this.frameMere.actualiserPanelGraphique();
			return;
		}

		String erreur = this.ctrl.modifierLien(this.indiceLien,
		                                         this.cmbType.getSelectedIndex(),
		                                         this.indiceSens(),
		                                         this.txtMultSource.getText(),
		                                         this.txtMultCible .getText(),
		                                         this.txtRoleSource.getText(),
		                                         this.txtRoleCible .getText(),
		                                         this.indicesAssociation.get(choix));

		if(erreur != null)
			JOptionPane.showMessageDialog(this, erreur, "Modification impossible", JOptionPane.ERROR_MESSAGE);

		this.afficherValeurs();
		this.frameMere.actualiserPanelGraphique();
	}

	private void remplirSens()
	{
		boolean association = this.ctrl.getTypeLien(this.indiceLien).equals("ASSOCIATION");

		this.cmbSens.removeAllItems();

		for(String sens : this.ctrl.getSensPossibles())
			if(association || !sens.equals("AUCUN"))
				this.cmbSens.addItem(this.libelle(sens));

		this.cmbSens.setSelectedItem(this.libelle(this.ctrl.getSensLien(this.indiceLien)));
	}

	private int indiceSens()
	{
		String[] sens = this.ctrl.getSensPossibles();

		for(int cpt = 0; cpt < sens.length; cpt++)
			if(this.libelle(sens[cpt]).equals(this.cmbSens.getSelectedItem()))
				return cpt;

		return 0;
	}

	private String libelle(String nom)
	{
		return nom.toLowerCase(Locale.ROOT).replace('_', ' ');
	}

	private String sansAccent(String texte)
	{
		String decompose = Normalizer.normalize(texte, Normalizer.Form.NFD);

		return decompose.replaceAll("\\p{M}", "");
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
		for(int cpt = 0; cpt < this.btnTitres.size(); cpt++)
		{
			if(e.getSource() == this.btnTitres.get(cpt))
			{
				this.basculerRepli(cpt);
				return;
			}
		}

		if(e.getSource() == this.btnTousAttributs)
		{
			this.actualiserStyleBoutonAffichage(this.btnTousAttributs);
			this.ctrl.appliquerAffichageAttributs(this.indiceClasse, this.btnTousAttributs.isSelected());
			return;
		}
		if(e.getSource() == this.btnToutesMethodes)
		{
			this.actualiserStyleBoutonAffichage(this.btnToutesMethodes);
			this.ctrl.appliquerAffichageMethodes(this.indiceClasse, this.btnToutesMethodes.isSelected());
			return;
		}
		if(e.getSource() == this.btnTousLiens)
		{
			this.actualiserStyleBoutonAffichage(this.btnTousLiens);
			this.ctrl.appliquerAffichageLiens(this.indiceClasse, this.btnTousLiens.isSelected());
			return;
		}
		if (e.getSource() == this.stereotype)
		{
			this.ctrl.getDiagramme().getClasse(this.indiceClasse).setStereotype(this.stereotype.getText());
		}
		if (e.getSource() == this.propriete)
		{
			String proprietes = this.sansAccent(this.propriete.getText().toLowerCase());

			if(!proprietes.trim().isEmpty()
				&& !proprietes.contains("abstract")
				&& !proprietes.contains("feuille")
				&& !proprietes.contains("gele"))
			{
				JOptionPane.showMessageDialog(
					this,
					"Les propriétés doivent contenir « abstract », « feuille » ou « gelé ».",
					"Propriété invalide",
					JOptionPane.WARNING_MESSAGE
				);
				return;
			}

			this.ctrl.getDiagramme().getClasse(this.indiceClasse).setPropriete(proprietes);
		}

		if(e.getSource() == this.btnAjouterAttribut)
		{
			this.ajouterAttribut();
			return;
		}
		if(e.getSource() == this.btnAjouterMethode)
		{
			this.ajouterMethode();
			return;
		}
		if(this.modeLien)
		{
			this.modifierLien();
			return;
		}

		for(int cpt = 0; cpt < this.btnLiens.length; cpt++)
		{
			if(e.getSource() == this.btnLiens[cpt])
			{
				this.ctrl.setLienSelectionne(this.indicesLiens.get(cpt));
				this.frameMere.actualiserPanelGraphique();
				return;
			}
		}

		for(int cpt = 0; cpt < this.btnSupprimerAttribut.length; cpt++)
		{
			if(e.getSource() == this.btnSupprimerAttribut[cpt])
			{
				this.supprimerAttribut(cpt);
				return;
			}
			if(e.getSource() == this.btnVisiAttribut[cpt])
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
			if(e.getSource() == this.btnVisiMethode[cpt])
			{
				this.basculerVisibiliteMethode(cpt);
				return;
			}
			metier.Methode m = this.ctrl.getDiagramme().getClasse(this.indiceClasse).getMethode(cpt);

			if (e.getSource() == this.FeuilleMethode[cpt])
				m.setEstFeuille(this.FeuilleMethode[cpt].isSelected());

			if (e.getSource() == this.GeleMethode[cpt])
				m.setEstGele(this.GeleMethode[cpt].isSelected());

			if (e.getSource() == this.AbstraitMethode[cpt])
				m.setEstAbstraite(this.AbstraitMethode[cpt].isSelected());

			if (e.getSource() == this.statiqueMethode[cpt])
				m.setEstStatique(this.statiqueMethode[cpt].isSelected());

			if (e.getSource() == this.btnAjouterParametre[cpt])
			{
				this.ctrl.ajouterParametreMethode(this.indiceClasse, cpt);
				this.rafraichirPanelClasse();
				return;
			}
			for (int cptParam = 0; cptParam < this.btnSupprimerParametre[cpt].length; cptParam++)
			{
				if (e.getSource() == this.btnSupprimerParametre[cpt][cptParam])
				{
					this.ctrl.supprimerParametreMethode(this.indiceClasse, cpt, cptParam);
					this.rafraichirPanelClasse();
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
			metier.Attribut a = this.ctrl.getDiagramme().getClasse(this.indiceClasse).getAttribut(cptAttribut);

			if (e.getSource() == this.Attributs[cptAttribut])
				erreur = this.ctrl.modifierAttritbut(this.indiceClasse, cptAttribut, this.Attributs[cptAttribut].getText());

			if (e.getSource() == this.TypesAttributs[cptAttribut])
				erreur = this.ctrl.modifierTypeAttribut(this.indiceClasse, cptAttribut, this.TypesAttributs[cptAttribut].getText());

			if (e.getSource() == this.visibiliteAttribut[cptAttribut])
				 this.ctrl.setVisibiliteAttribut ( this.indiceClasse , a , Boolean.parseBoolean(this.visibiliteAttribut[cptAttribut].getText() ) ) ;

			if (e.getSource() == this.finalAttribut[cptAttribut])
				this.ctrl.setFinalAttribut ( this.indiceClasse , a , this.finalAttribut[cptAttribut].isSelected() )  ;

			if (e.getSource() == this.statiqueAttribut[cptAttribut])
				this.ctrl.setStatiqueAttribut ( this.indiceClasse , a , this.statiqueAttribut[cptAttribut].isSelected() )  ;
			
		}

		for( int cptMethode = 0 ; cptMethode < this.Methodes.length ; cptMethode++)
		{
			if (e.getSource() == this.Methodes[cptMethode])
				erreur = this.ctrl.modifierMethode(this.indiceClasse, cptMethode, this.Methodes[cptMethode].getText());

			if (e.getSource() == this.RetoursMethodes[cptMethode])
				erreur = this.ctrl.modifierRetourMethode(this.indiceClasse, cptMethode, this.RetoursMethodes[cptMethode].getText());

			if (e.getSource() == this.visibiliteMethode[cptMethode])
				this.ctrl.getDiagramme().getClasse(this.indiceClasse).getMethode(cptMethode).setvisibiliteMethode(this.visibiliteMethode[cptMethode].getText());

			for( int cptParametre = 0 ; cptParametre < this.Parametres[cptMethode].length ; cptParametre++)
			{
				if (e.getSource() == this.Parametres[cptMethode][cptParametre])
					erreur = this.ctrl.modifierParametre(this.indiceClasse, cptMethode, cptParametre, this.Parametres[cptMethode][cptParametre].getText());
			}
		}

		
		if (e.getSource() == this.Coordonees[0])
		{
			try
			{
				this.ctrl.deplacerClasse(this.indiceClasse, Integer.parseInt(this.Coordonees[0].getText()), Integer.parseInt(this.Coordonees[1].getText()));
			}
			catch(NumberFormatException exception)
			{
				erreur = "La coordonnée X doit être un entier.";
			}
		}

		if (e.getSource() == this.Coordonees[1])
		{
			try
			{
				this.ctrl.deplacerClasse(this.indiceClasse, Integer.parseInt(this.Coordonees[0].getText()), Integer.parseInt(this.Coordonees[1].getText()));
			}
			catch(NumberFormatException exception)
			{
				erreur = "La coordonnée Y doit être un entier.";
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
			if(this.indiceLien == this.ctrl.getIndiceLienSelectionne())
				this.afficherValeurs();
		}
		else if(this.ctrl != null
			&& this.indiceClasse >= 0
			&& this.indiceClasse < this.ctrl.getNbClasse()
			&& this.indiceClasse == this.ctrl.getIndClasseSelectionnee(indiceClasse))
		{
			if(this.structureModifiee())
			{
				this.frameMere.afficherModification(this.indiceClasse);
				return;
			}

			this.rafraichirClasse();
		}

		this.revalidate();
		this.repaint();
	}

	public void mouseEntered(MouseEvent e)
	{
		JButton bouton = (JButton) e.getSource();
		bouton.setBackground(new Color(220, 220, 220));
		bouton.setContentAreaFilled(true);
		bouton.setOpaque(true);
	}

	public void mouseExited(MouseEvent e)
	{
		JButton bouton = (JButton) e.getSource();
		bouton.setContentAreaFilled(false);
		bouton.setOpaque(false);
	}

	public void mouseClicked (MouseEvent e) {}
	public void mousePressed (MouseEvent e) {}
	public void mouseReleased(MouseEvent e) {}
}