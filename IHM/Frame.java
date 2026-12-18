package IHM;

import Controleur.Controleur;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.JFileChooser;
import javax.swing.JSplitPane;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.File;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;

public class Frame extends JFrame
{
	private Controleur ctrl;
	private PanelGraphique panelGraphique;
	private PanelParametrage panelParametrage;

	public Frame(Controleur ctrl)
	{
		this.ctrl = ctrl;

		this.setTitle("XUML");
		this.setExtendedState(this.getExtendedState() | JFrame.MAXIMIZED_BOTH);
		this.setMinimumSize(new Dimension(1100, 700));
		this.setLocationRelativeTo(null);

		this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		this.addWindowListener(new java.awt.event.WindowAdapter()
		{
			public void windowClosing(java.awt.event.WindowEvent e)
			{
				fermerFenetre();
			}
		});

		this.setJMenuBar(this.creerMenuBar());

		this.panelParametrage = new PanelParametrage(this);
		this.panelGraphique   = new PanelGraphique(this);

		JSplitPane splitParamGraph = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, this.panelParametrage, this.panelGraphique);
		splitParamGraph.setContinuousLayout(true);
		splitParamGraph.setResizeWeight(0.15);
		splitParamGraph.setDividerLocation(this.panelParametrage.getPreferredSize().width);

		this.add(splitParamGraph, BorderLayout.CENTER);
		this.setVisible(true);
	}

	public PanelParametrage getPanelParametrage () { return this.panelParametrage ; }
	public PanelGraphique   getPanelGraphique   () { return this.panelGraphique   ; }

	private JMenuBar creerMenuBar()
	{
		// Menu bar
		JMenuBar menuBar = new JMenuBar();
		menuBar.setOpaque(true);

		// Menu Fichier
		JMenu menuFichier = new JMenu("Fichier");
		menuFichier.setMnemonic('F');
		menuFichier.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuOuvrirFichier = new JMenuItem("Ouvrir un fichier...");
		menuOuvrirFichier.setMnemonic('O');
		menuOuvrirFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
		menuOuvrirFichier.addActionListener(e -> this.ouvrirFichier());		
		menuFichier.add(menuOuvrirFichier);

		menuFichier.addSeparator();

		JMenuItem menuEnrFichier = new JMenuItem("Enregistrer");
		menuEnrFichier.setMnemonic('E');
		menuEnrFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
		menuEnrFichier.addActionListener(e -> this.enregistrerFichier());
		menuFichier.add(menuEnrFichier);
		
		JMenuItem menuEnrSousFichier = new JMenuItem("Enregistrer sous...");
		menuEnrSousFichier.setMnemonic('E');
		menuEnrSousFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
		menuEnrSousFichier.addActionListener(e -> this.enregistrerSousFichier());
		menuFichier.add(menuEnrSousFichier);

		JMenuItem menuExpPdf = new JMenuItem("Exporter sous format PDF");
		menuExpPdf.setMnemonic('E');
		menuExpPdf.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
		menuExpPdf.addActionListener(e -> this.exporterPDF());
		menuFichier.add(menuExpPdf);

		menuFichier.addSeparator();

		JMenuItem menuQuitter = new JMenuItem("Quitter");
		menuQuitter.setMnemonic('Q');
		menuQuitter.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));
		menuQuitter.addActionListener(e -> this.fermerFenetre());
		menuFichier.add(menuQuitter);

		menuBar.add(menuFichier);

		// Menu Edition
		JMenu menuEdition = new JMenu("Édition");
		menuEdition.setMnemonic(KeyEvent.VK_E);
		menuEdition.setDisplayedMnemonicIndex(0);
		menuEdition.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuAjouter = new JMenuItem("Nouvelle classe");
		menuAjouter.setMnemonic('A');
		menuAjouter.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
		menuAjouter.addActionListener(e -> this.getControleur().appliquerAjout());
		menuEdition.add(menuAjouter);

		JMenuItem menuSupprimer = new JMenuItem("Supprimer la classe");
		menuSupprimer.setMnemonic('S');
		menuSupprimer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
		menuSupprimer.addActionListener(e -> this.getControleur().appliquerSuppression());
		menuEdition.add(menuSupprimer);
		
		menuEdition.addSeparator();
		
		JMenuItem menuAnnuler = new JMenuItem("Annuler");
		menuAnnuler.setMnemonic('A');
		menuAnnuler.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
		menuAnnuler.addActionListener(e -> this.getControleur().appliquerAnnulation());
		menuEdition.add(menuAnnuler);

		JMenuItem menuEditRefaire = new JMenuItem("Refaire");
		menuEditRefaire.setMnemonic('R');
		menuEditRefaire.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
		menuEditRefaire.addActionListener(e -> this.getControleur().appliquerRefaire());
		menuEdition.add(menuEditRefaire);

		menuEdition.addSeparator();

		JMenuItem menuReorganiser = new JMenuItem("Réorganiser les classes");
		menuReorganiser.setMnemonic('O');
		menuReorganiser.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK));
		menuReorganiser.addActionListener(e -> this.reorganiserClasses());
		menuEdition.add(menuReorganiser);

		menuBar.add(menuEdition);

		// Menu Affichage
		JMenu menuAffichage = new JMenu("Affichage");
		menuAffichage.setMnemonic('A');
		menuAffichage.setCursor(new Cursor(Cursor.HAND_CURSOR));

		
		JMenuItem menuCentrer = new JMenuItem("Centrer");
		menuCentrer.setMnemonic('C');
		menuCentrer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, KeyEvent.CTRL_DOWN_MASK));
		menuCentrer.addActionListener(e -> this.panelGraphique.centrer());
		menuAffichage.add(menuCentrer);

		JMenuItem menuLimiteParametres = new JMenuItem("Limiter les paramètres...");
		menuLimiteParametres.setMnemonic('L');
		menuLimiteParametres.addActionListener(e -> this.choisirLimiteParametres());
		menuAffichage.add(menuLimiteParametres);

		menuBar.add(menuAffichage);

		// Menu Aide
		JMenu menuAide = new JMenu("Aide");
		menuAide.setMnemonic('A');
		menuAide.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuDoc = new JMenuItem("Documentation");
		menuDoc.setMnemonic('D');
		menuDoc.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, KeyEvent.CTRL_DOWN_MASK));
		menuAide.add(menuDoc);

		menuBar.add(menuAide);


		return menuBar;
	}

	private void reorganiserClasses()
	{
		Cursor curseurPrecedent = this.getCursor();

		this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

		try
		{
			this.getControleur().appliquerReorganisation();
		}
		finally
		{
			this.setCursor(curseurPrecedent);
		}
	}

	private void choisirLimiteParametres()
	{
		Object saisie = JOptionPane.showInputDialog(
			this,
			"Nombre maximum de paramètres affichés par méthode (0 = tous) :",
			"Limiter les paramètres",
			JOptionPane.QUESTION_MESSAGE,
			null,
			null,
			String.valueOf(this.getControleur().getNbParametresMax())
		);

		if(saisie == null)
			return;

		String texte = saisie.toString().trim();

		if(!texte.matches("\\d{1,3}"))
		{
			this.afficherErreur("Veuillez saisir un nombre entier entre 0 et 999.", "Valeur invalide");
			return;
		}

		this.getControleur().setNbParametresMax(Integer.parseInt(texte));
		this.actualiserPanelGraphique();
	}

	private void ouvrirFichier()
	{
		JFileChooser fileChooser = new JFileChooser("./data");
		fileChooser.setDialogTitle("Ouvrir un diagramme UML");
		fileChooser.setFileFilter(new FileNameExtensionFilter("Diagrammes UML (*.xml)", "xml"));

		int resultat = fileChooser.showOpenDialog(this);

		if (resultat == JFileChooser.APPROVE_OPTION)
		{
			File fichierSelectionne = fileChooser.getSelectedFile();

			if (!this.confirmerAbandon("Enregistrer et ouvrir", "d'ouvrir un autre fichier"))
				return;

			try
			{
				this.ctrl.chargerDiagramme(fichierSelectionne);
				this.actualiserPanelGraphique();
				this.setTitle("XUML - " + fichierSelectionne.getName());
			}
			catch (java.io.IOException e)
			{
				this.afficherErreur("Impossible d'ouvrir le diagramme : " + e.getMessage(), "Erreur d'ouverture");
			}
		}
	}


	public void setPosition(int x, int y)
	{
		this.panelGraphique.setPosition(x, y);
	}

	public void actualiserPanelGraphique()
	{
		this.panelGraphique.actualiser();
	}

	public void afficherModification(int indiceClasse)
	{
		this.panelGraphique.afficherModification(indiceClasse);
	}

	public void afficherModificationLien(int indiceLien)
	{
		this.panelGraphique.afficherModificationLien(indiceLien);
	}

	public void coordSouris(int x, int y) // Methode permettant de transmettre les coordonnées de la souris au panelOutils afin de les afficher
	{
		this.panelGraphique.getPanelOutils().coordSouris(x, y);
	}

	protected void enregistrerFichier()
	{
		if (this.ctrl.getFichierCourant() == null)
		{
			this.enregistrerSousFichier();
			return;
		}

		try
		{
			this.ctrl.enregistrerDiagramme();
		}
		catch (java.io.IOException e)
		{
			this.afficherErreur("Impossible d'enregistrer le diagramme : " + e.getMessage(), "Erreur d'enregistrement");
		}
	}

	private void enregistrerSousFichier()
	{
		JFileChooser fileChooser = new JFileChooser("./data");
		fileChooser.setDialogTitle("Enregistrer le diagramme UML");
		fileChooser.setFileFilter(new FileNameExtensionFilter("Diagrammes UML (*.xml)", "xml"));

		if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
			return;

		File fichier = fileChooser.getSelectedFile();
		if (!fichier.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".xml"))
			fichier = new File(fichier.getParentFile(), fichier.getName() + ".xml");

		if (fichier.exists())
		{
			int confirmation = JOptionPane.showConfirmDialog(this,
				"Le fichier existe déjà. Voulez-vous le remplacer ?",
				"Confirmer l'enregistrement",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);

			if (confirmation != JOptionPane.YES_OPTION)
				return;
		}

		try
		{
			this.ctrl.enregistrerDiagramme(fichier);
			this.setTitle("XUML - " + fichier.getName());
		}
		catch (java.io.IOException e)
		{
			this.afficherErreur("Impossible d'enregistrer le diagramme : " + e.getMessage(), "Erreur d'enregistrement");
		}
	}

	public void exporterPDF()
	{
		JFileChooser selecteur = new JFileChooser("./data");
		selecteur.setDialogTitle("Exporter le diagramme en PDF");
		selecteur.setFileFilter(new FileNameExtensionFilter("Documents PDF (*.pdf)", "pdf"));

		if (selecteur.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
			return;

		File fichier = selecteur.getSelectedFile();
		if (!fichier.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))
			fichier = new File(fichier.getParentFile(), fichier.getName() + ".pdf");

		if (fichier.exists())
		{
			int confirmation = JOptionPane.showConfirmDialog(this,
				"Le fichier existe déjà. Voulez-vous le remplacer ?",
				"Confirmer l'export",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);

			if (confirmation != JOptionPane.YES_OPTION)
				return;
		}

		try
		{
			this.panelGraphique.exporterPDF(fichier);
		}
		catch (java.io.IOException e)
		{
			this.afficherErreur("Impossible d'exporter le diagramme : " + e.getMessage(), "Erreur d'export");
		}
	}

	private void afficherErreur(String message, String titre)
	{
		JOptionPane.showMessageDialog(this, message, titre, JOptionPane.ERROR_MESSAGE);
	}


	public void modifierAttritbut(int indiceClasse, int indiceAttribut, String TexteChange )
	{
		this.ctrl.modifierAttritbut(indiceClasse, indiceAttribut, TexteChange);
	}

	public void modifierMethode(int indiceClasse, int indiceMethode, String TexteChange )
	{
		this.ctrl.modifierMethode(indiceClasse, indiceMethode, TexteChange);
	}

	public void modifierClasse(int indiceClasse, String TexteChange)
	{
		this.ctrl.modifierClasse(indiceClasse, TexteChange);
	}

	private boolean confirmerAbandon(String libelleEnregistrer, String finMessage)
	{
		try
		{
			if (!this.ctrl.estFichierModifie())
				return true;

			Object[] options = {libelleEnregistrer, "Annuler", "Ne pas enregistrer"};
			int choix = JOptionPane.showOptionDialog(
					this,
					"Le fichier " + this.ctrl.getFichierCourant().getName() + " contient des modifications non enregistrées \n\n" +
					"Voulez vous enregistrer avant " + finMessage + " ?",
					"Veuillez confirmez...",
					JOptionPane.DEFAULT_OPTION,
					JOptionPane.QUESTION_MESSAGE,
					null, options, options[0]
				);

			switch (choix)
			{
				case 0  ->
				{
					this.enregistrerFichier();
					return !this.ctrl.estFichierModifie();
				}
				case 2  -> { return true; }
				default -> { return false; }
			}
		}
		catch (java.io.IOException e)
		{
			this.afficherErreur("Impossible de vérifier les modifications du diagramme : " + e.getMessage(), "Erreur de lecture");
			return false;
		}
	}

	private void fermerFenetre()
	{
		if (this.confirmerAbandon("Enregistrer et quitter", "de quitter"))
			this.dispose();
	}

	public Controleur getControleur()
	{
		return this.ctrl;
	}
}