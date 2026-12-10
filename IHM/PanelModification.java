package IHM;

import Controleur.Controleur;
import metier.Classe;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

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


public class PanelModification extends JPanel  implements ActionListener
{
	

	private Frame frameMere;
	private JTextField   nomClasse;
	private JTextField[] Attributs;
	private JTextField[] Methodes;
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

		this.formulaire = new JPanel(new GridLayout(0, 2, 5, 5));

		JPanel panelHaut = new JPanel(new BorderLayout());
		panelHaut.add(this.formulaire, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(panelHaut);
		scroll.setBorder(BorderFactory.createEmptyBorder());

		this.setLayout(new BorderLayout());
		this.setPreferredSize(new Dimension(280, 0));
		this.setBorder(BorderFactory.createTitledBorder("Modifications"));
		this.add(scroll, BorderLayout.CENTER);

		if (indiceClasse != -1)
		{
			Classe classe = this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse);

			this.formulaire.add(new JLabel("Nom classe"));

			this.nomClasse = new JTextField(classe.getNom());
			this.nomClasse.addActionListener(this);
			this.formulaire.add(this.nomClasse);

			int nbAttribut = classe.getNbAttribut();
			int nbMethode  = classe.getNbMethode();

			this.Attributs = new JTextField[nbAttribut];
			this.Methodes  = new JTextField[nbMethode];

			for (int cptAttribut = 0 ; cptAttribut < nbAttribut ; cptAttribut++)
			{
				this.formulaire.add(new JLabel("Nom attribut " + cptAttribut));
				this.Attributs[cptAttribut] = new JTextField(classe.getAttribut(cptAttribut).getNomAttribut());
				this.Attributs[cptAttribut].addActionListener(this);
				this.formulaire.add(this.Attributs[cptAttribut]);
			}

			for (int cptMethode = 0 ; cptMethode < nbMethode ; cptMethode++)
			{
				this.formulaire.add(new JLabel("Nom méthode " + cptMethode));
				this.Methodes[cptMethode] = new JTextField(classe.getMethode(cptMethode).getNomString());
				this.Methodes[cptMethode].addActionListener(this);
				this.formulaire.add(this.Methodes[cptMethode]);
			}
		}
	}

	public void afficherLien(int indiceLien)
	{
		this.ctrl       = this.frameMere.getControleur();
		this.modeLien   = true;
		this.indiceLien = indiceLien;

		this.setLayout(new GridLayout(10, 2));
		this.setPreferredSize(new Dimension(260, 200));
		this.setBorder(BorderFactory.createTitledBorder("Modifications"));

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

		this.add(new JLabel("Source"));
		this.add(new JLabel(this.ctrl.getNomClasse(this.ctrl.getIndiceSourceLien(indiceLien))));

		this.add(new JLabel("Cible"));
		this.add(new JLabel(this.ctrl.getNomClasse(this.ctrl.getIndiceCibleLien(indiceLien))));

		this.add(new JLabel("Type"));
		this.add(this.cmbType);

		this.add(new JLabel("Sens"));
		this.add(this.cmbSens);

		this.add(new JLabel("Mult. source"));
		this.add(this.txtMultSource);

		this.add(new JLabel("Mult. cible"));
		this.add(this.txtMultCible);

		this.add(new JLabel("Rôle source"));
		this.add(this.txtRoleSource);

		this.add(new JLabel("Rôle cible"));
		this.add(this.txtRoleCible);

		this.add(new JLabel("Classe-association"));
		this.add(this.cmbAssociation);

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

		boolean modifie = this.ctrl.modifierLien(this.indiceLien,
		                                         this.cmbType.getSelectedIndex(),
		                                         this.cmbSens.getSelectedIndex(),
		                                         this.txtMultSource.getText(),
		                                         this.txtMultCible .getText(),
		                                         this.txtRoleSource.getText(),
		                                         this.txtRoleCible .getText(),
		                                         this.cmbAssociation.getSelectedIndex() - 1);

		if(!modifie)
		{
			JOptionPane.showMessageDialog(this, "Un lien identique existe déjà.", "Modification impossible", JOptionPane.ERROR_MESSAGE);
			this.afficherValeurs();
		}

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
		if(this.modeLien)
		{
			this.modifierLien();
			return;
		}

		boolean attribut = false;
		boolean methode  = false;
		for( int cptAttribut = 0 ; cptAttribut < this.Attributs.length ; cptAttribut++)
		{
			if (e.getSource() == this.Attributs[cptAttribut])
			{
				attribut = true;
				this.frameMere.modifierAttritbut(this.indiceClasse, cptAttribut, this.Attributs[cptAttribut].getText());
			}
		}

		for( int cptMethode = 0 ; cptMethode < this.Methodes.length ; cptMethode++)
		{
			if (e.getSource() == this.Methodes[cptMethode])
			{
				methode = true;
				this.frameMere.modifierMethode(this.indiceClasse, cptMethode, this.Methodes[cptMethode].getText());
			}
		}

		if (attribut == false && methode == false)
		{
			this.frameMere.modifierClasse(this.indiceClasse, this.nomClasse.getText() );
		}

		this.frameMere.actualiserPanelGraphique();
		this.frameMere.getPanelParametrage().majArbre();

	}


}