package IHM;

import Controleur.Controleur;
import IHM.PanelParametrage;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.File;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;

public class Frame extends JFrame
{
	private Controleur ctrl;

	public Frame(Controleur ctrl)
	{
		this.ctrl = ctrl;

		this.setTitle("FrameUML");
		this.setSize(900, 600);
		this.setMinimumSize(new Dimension(600, 300));
		this.setLocationRelativeTo(null);

		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		

		this.setJMenuBar(this.creerMenuBar());

		this.add(new PanelParametrage(this), BorderLayout.WEST);
		this.add(new PanelGraphique(this), BorderLayout.CENTER);

		this.setVisible(true);
	}

	private JMenuBar creerMenuBar()
	{
		// Menu bar
		JMenuBar menuBar = new JMenuBar();
		menuBar.setOpaque(true);

		// Menu Fichier
		JMenu menuFichier = new JMenu("Fichier");
		menuFichier.setMnemonic('F');
		menuFichier.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuNvFichier = new JMenuItem("Nouveau Fichier");
		menuNvFichier.setMnemonic('N');
		menuNvFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK));
		menuFichier.add(menuNvFichier);

		JMenuItem menuOuvrirFichier = new JMenuItem("Ouvrir un fichier...");
		menuOuvrirFichier.setMnemonic('O');
		menuOuvrirFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
		menuOuvrirFichier.addActionListener(e -> this.ouvrirFichier());		
		menuFichier.add(menuOuvrirFichier);

		menuFichier.addSeparator();

		JMenuItem menuEnrFichier = new JMenuItem("Enregistrer");
		menuEnrFichier.setMnemonic('E');
		menuEnrFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
		menuFichier.add(menuEnrFichier);
		
		JMenuItem menuEnrSousFichier = new JMenuItem("Enregistrer sous...");
		menuEnrSousFichier.setMnemonic('S');
		menuEnrSousFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
		menuFichier.add(menuEnrSousFichier);

		menuBar.add(menuFichier);

		// Menu Edition
		JMenu menuEdition = new JMenu("Édition");
		menuEdition.setMnemonic('E');
		menuEdition.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuEditAnnuler = new JMenuItem("Annuler");
		menuEditAnnuler.setMnemonic('A');
		menuEditAnnuler.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
		menuEdition.add(menuEditAnnuler);

		JMenuItem menuEditRefaire = new JMenuItem("Refaire");
		menuEditRefaire.setMnemonic('R');
		menuEditRefaire.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, KeyEvent.CTRL_DOWN_MASK));
		menuEdition.add(menuEditRefaire);

		menuBar.add(menuEdition);

		// Menu Aide
		JMenu menuAide = new JMenu("Aide");
		menuAide.setMnemonic('H');
		menuAide.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuDoc = new JMenuItem("Documentation");
		menuDoc.setMnemonic('D');
		menuDoc.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, KeyEvent.CTRL_DOWN_MASK));

		menuBar.add(menuAide);

		return menuBar;
	}

	private void ouvrirFichier()
	{
		JFileChooser fileChooser = new JFileChooser(".");
		fileChooser.setDialogTitle("Ouvrir un diagramme UML");

		int resultat = fileChooser.showOpenDialog(this);

		if (resultat == JFileChooser.APPROVE_OPTION)
		{
			File fichierSelectionne = fileChooser.getSelectedFile();
			
			this.ctrl.chargerDiagramme(fichierSelectionne);
		}
	}

	public Controleur getControleur()
	{
		return this.ctrl;
	}
}
