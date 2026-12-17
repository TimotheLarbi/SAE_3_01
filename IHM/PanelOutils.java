package IHM;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.event.*;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelOutils extends JPanel implements ActionListener, MouseListener
{
	private Frame frameMere;

	private JButton btnAnnuler;
	private JButton btnRefaire;
	private JButton btnAjouter;
	private JButton btnSupprimer;
	private JButton btnDeplacement;
	private JButton btnSelecMulti;
	private JButton btnRelier;

	private JButton modeActif;
	private ImageIcon iconeDeplacement;
	private ImageIcon iconeDeplacementSelectionne;
	private ImageIcon iconeSelectionMultiple;
	private ImageIcon iconeSelectionMultipleSelectionnee;
	private ImageIcon iconeRelier;
	private ImageIcon iconeRelierSelectionne;

	private JLabel    labelX;
	private JLabel    labelY;

	public PanelOutils(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
		this.setPreferredSize(new Dimension(0, 55));
		this.setBorder(BorderFactory.createTitledBorder("Outils"));

		this.ajouterBoutons();
	}

	private void ajouterBoutons()
	{
		this.iconeDeplacement = this.chargerIcone("deplacement.png");
		this.iconeDeplacementSelectionne = this.chargerIcone("deplacement_selectionne.png");
		this.iconeSelectionMultiple = this.chargerIcone("selectionMultiple.png");
		this.iconeSelectionMultipleSelectionnee = this.chargerIcone("selectionMultiple_selectionne.png");
		this.iconeRelier = this.chargerIcone("lien.png");
		this.iconeRelierSelectionne = this.chargerIcone("lien_selectionne.png");

		this.btnDeplacement = new JButton(this.iconeDeplacementSelectionne);
		this.btnSelecMulti  = new JButton(this.iconeSelectionMultiple);
		this.btnRelier      = new JButton(this.iconeRelier);
		this.btnAjouter     = new JButton(new ImageIcon(new ImageIcon("./images/ajouter.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnSupprimer   = new JButton(new ImageIcon(new ImageIcon("./images/supprimer.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnAnnuler     = new JButton(new ImageIcon(new ImageIcon("./images/annuler.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnRefaire     = new JButton(new ImageIcon(new ImageIcon("./images/refaire.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));

		this.btnDeplacement.setToolTipText("Déplacement");
		this.btnSelecMulti .setToolTipText("Sélection multiple");
		this.btnRelier     .setToolTipText("Relier");
		this.btnAjouter    .setToolTipText("Ajouter une classe");
		this.btnSupprimer  .setToolTipText("Supprimer l'élément");
		this.btnAnnuler    .setToolTipText("Annuler la dernière action");
		this.btnRefaire    .setToolTipText("Rétablir");

		this.labelX = new JLabel();
		this.labelY = new JLabel();

		this.modeActif = this.btnDeplacement;

		JButton[] tabBtn = {
			this.btnDeplacement,
			this.btnSelecMulti,
			this.btnRelier,
			this.btnAjouter,
			this.btnSupprimer,
			this.btnAnnuler,
			this.btnRefaire,			
		};


		for(JButton btn : tabBtn )
		{
			btn.setSize(new Dimension(32, 32));
			btn.setBorderPainted(false);
			btn.setContentAreaFilled(false);
			btn.setOpaque(false);
			btn.setFocusPainted(false);
			btn.addActionListener(this);
			btn.addMouseListener(this);
			this.add(btn);
		}

		this.actualiserFondBoutonsMode();

		this.add(this.labelX);
		this.add(this.labelY);

	}

	private ImageIcon chargerIcone(String nomFichier)
	{
		return new ImageIcon(
			new ImageIcon("./images/" + nomFichier).getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)
		);
	}

	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource() == this.btnDeplacement || e.getSource() == this.btnSelecMulti || e.getSource() == this.btnRelier)
		{
			this.modeActif = (JButton) e.getSource();
			this.updateMode();
			return;
		}
		else if(e.getSource() == this.btnAjouter)
		{
			this.frameMere.getControleur().appliquerAjout();
			this.updateMode();
		}
		else if(e.getSource() == this.btnSupprimer)
		{
			this.frameMere.getControleur().appliquerSuppression();
			this.updateMode();
		}
		else if(e.getSource() == this.btnAnnuler)
		{
			this.frameMere.getControleur().appliquerAnnulation();
			this.updateMode();
		}
		else if(e.getSource() == this.btnRefaire)
		{
			this.frameMere.getControleur().appliquerRefaire();
			this.updateMode();
		}
	}
	
	private void updateMode()
	{
		this.frameMere.getControleur().setMode(this.modeActif == this.btnDeplacement, this.modeActif == this.btnSelecMulti, this.modeActif == this.btnRelier);
		this.btnDeplacement.setIcon(this.modeActif == this.btnDeplacement ? this.iconeDeplacementSelectionne : this.iconeDeplacement);
		this.btnSelecMulti.setIcon(this.modeActif == this.btnSelecMulti ? this.iconeSelectionMultipleSelectionnee : this.iconeSelectionMultiple);
		this.btnRelier.setIcon(this.modeActif == this.btnRelier ? this.iconeRelierSelectionne : this.iconeRelier);
		this.actualiserFondBoutonsMode();
	}

	private void actualiserFondBoutonsMode()
	{
		JButton[] boutonsMode = {this.btnDeplacement, this.btnSelecMulti, this.btnRelier};

		for(JButton bouton : boutonsMode)
		{
			boolean actif = bouton == this.modeActif;
			bouton.setBackground(new Color(220, 220, 220));
			bouton.setContentAreaFilled(actif);
			bouton.setOpaque(actif);
		}
	}

	public void coordSouris(int x, int y)
	{
		this.labelX.setText("X : " + x);
		this.labelY.setText("Y : " + y);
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
		boolean actif = bouton == this.modeActif;
		bouton.setContentAreaFilled(actif);
		bouton.setOpaque(actif);
	}

	public void mouseClicked (MouseEvent e) {}
	public void mousePressed (MouseEvent e) {}
	public void mouseReleased(MouseEvent e) {}
}
