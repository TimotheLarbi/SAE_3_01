package IHM;

import Controleur.Controleur;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;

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
		this.setVisible(true);

		this.setJMenuBar(this.creerMenuBar());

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
		
		JMenuItem menuEnrFichier = new JMenuItem("Enregistrer");
		menuEnrFichier.setMnemonic('E');
		menuEnrFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
		menuFichier.add(menuEnrFichier);
		
		JMenuItem menuEnrSousFichier = new JMenuItem("Enregistrer sous...");
		menuEnrSousFichier.setMnemonic('S');
		menuEnrSousFichier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
		menuFichier.add(menuEnrSousFichier);

		// Menu Edition
		JMenu menuEdition = new JMenu("Édition");
		menuEdition.setMnemonic('E');
		menuEdition.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JMenuItem menuEditAnnuler = new JMenuItem("Annuler");
		menuEditAnnuler.setMnemonic('A');
		menuEditAnnuler.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
		menuEdition.add(menuEditAnnuler);

		JMenu menuAide = new JMenu("Aide");
		menuAide.setMnemonic('H');
		menuAide.setCursor(new Cursor(Cursor.HAND_CURSOR));

		menuFichier.addSeparator();


		menuBar.add(menuFichier);
		menuBar.add(menuEdition);
		menuBar.add(menuAide   );

		return menuBar;
	}
}
