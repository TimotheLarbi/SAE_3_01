package IHM;

import Controleur.Controleur;
import metier.Classe;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Component;

import java.awt.event.*;


import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.BoxLayout;
import javax.swing.JScrollPane;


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
	private JPanel            formulaire;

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

			this.Attributs       = new JTextField[nbAttribut];
			this.TypesAttributs  = new JTextField[nbAttribut];
			this.Methodes        = new JTextField[nbMethode];
			this.RetoursMethodes = new JTextField[nbMethode];
			this.Parametres      = new JTextField[nbMethode][];

			this.nomClasse = new JTextField();
			this.nomClasse.addActionListener(this);

			sectionClasse.add(new JLabel("Nom"));
			sectionClasse.add(this.nomClasse);

			if(nbAttribut == 0)
				sectionAttribut.add(this.creerEtiquette("Aucun attribut"));

			for (int cptAttribut = 0 ; cptAttribut < nbAttribut ; cptAttribut++)
			{
				JPanel attribut = this.creerSection("Attribut " + (cptAttribut + 1));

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

			if(nbMethode == 0)
				sectionMethode.add(this.creerEtiquette("Aucune méthode"));

			for (int cptMethode = 0 ; cptMethode < nbMethode ; cptMethode++)
			{
				int    nbParametre = this.ctrl.getDiagramme().getClasse(indiceClasse).getMethode(cptMethode).getNbParametre();
				JPanel methode     = this.creerSection("Méthode " + (cptMethode + 1));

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
			this.Attributs     [cptAttribut].setText(this.ctrl.getDiagramme().getClasse(indice).getAttribut(cptAttribut).getNomAttribut());
			this.TypesAttributs[cptAttribut].setText(this.ctrl.getDiagramme().getClasse(indice).getAttribut(cptAttribut).getRetourAttribut());
		}

		for (int cptMethode = 0 ; cptMethode < this.Methodes.length ; cptMethode++)
		{
			String retour = this.ctrl.getDiagramme().getClasse(indice).getMethode(cptMethode).getRetourMethode();

			if(retour == null)
				retour = "";

			this.Methodes       [cptMethode].setText(this.ctrl.getDiagramme().getClasse(indice).getMethode(cptMethode).getNomString());
			this.RetoursMethodes[cptMethode].setText(retour);

			for (int cptParametre = 0 ; cptParametre < this.Parametres[cptMethode].length ; cptParametre++)
				this.Parametres[cptMethode][cptParametre].setText(this.ctrl.getDiagramme().getClasse(indice).getMethode(cptMethode).getParametreMethode()[cptParametre]);
		}
	}

	private JPanel preparerContenu()
	{
		JPanel contenu = new JPanel();
		JPanel haut    = new JPanel(new BorderLayout());

		contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
		haut.add(contenu, BorderLayout.NORTH);

		this.setLayout(new BorderLayout());
		this.setPreferredSize(new Dimension(340, 200));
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
		this.remplirSens();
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
		                                         this.indiceSens(),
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

	private String[] libelles(String[] noms)
	{
		String[] libelles = new String[noms.length];

		for(int cpt = 0; cpt < noms.length; cpt++)
			libelles[cpt] = this.libelle(noms[cpt]);

		return libelles;
	}

	public void actionPerformed(ActionEvent e)
	{
		if(this.modeLien)
		{
			this.modifierLien();
			return;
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


}