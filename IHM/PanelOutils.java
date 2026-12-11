package IHM;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.*;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

public class PanelOutils extends JPanel implements ActionListener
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
		this.btnDeplacement = new JButton(new ImageIcon(new ImageIcon("./images/deplacement.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnSelecMulti  = new JButton(new ImageIcon(new ImageIcon("./images/selectionMultiple.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnRelier      = new JButton(new ImageIcon(new ImageIcon("./images/lien.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnAjouter     = new JButton(new ImageIcon(new ImageIcon("./images/ajouter.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnSupprimer   = new JButton(new ImageIcon(new ImageIcon("./images/supprimer.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnAnnuler     = new JButton(new ImageIcon(new ImageIcon("./images/annuler.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));
		this.btnRefaire     = new JButton(new ImageIcon(new ImageIcon("./images/rafraichir.png").getImage().getScaledInstance(16, 16, java.awt.Image.SCALE_SMOOTH)));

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
			btn.setFocusPainted(false);
			btn.addActionListener(this);
			this.add(btn);
		}
	}

	public void actionPerformed(ActionEvent e)
	{
		this.frameMere.getControleur().setMode(e.getSource() == this.btnDeplacement, e.getSource() == this.btnSelecMulti, e.getSource() == this.btnRelier);

		if(e.getSource() == this.btnRelier)
		{
			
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
			
		}
	}

	private void updateMode()
	{
		this.frameMere.getControleur().setMode(this.modeActif == this.btnDeplacement, this.modeActif == this.btnSelecMulti, this.modeActif == this.btnRelier);
	}
}
