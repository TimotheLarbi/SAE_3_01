package IHM;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.*;

import javax.swing.BorderFactory;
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

		this.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
		this.setPreferredSize(new Dimension(0, 55));
		this.setBorder(BorderFactory.createTitledBorder("Outils"));

		this.ajouterBoutons();
	}

	private void ajouterBoutons()
	{
		this.btnDeplacement = new JButton("Déplacement" );
		this.btnSelecMulti  = new JButton("Selectionner");
		this.btnRelier      = new JButton("Relier"      );
		this.btnAjouter     = new JButton("Ajouter"     );
		this.btnSupprimer   = new JButton("Supprimer"   );
		this.btnAnnuler     = new JButton("Annuler"     );
		this.btnRefaire     = new JButton("Refaire"     );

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
			btn.addActionListener(this);
			this.add(btn);
		}
	}

	public void actionPerformed(ActionEvent e)
	{
		this.frameMere.getControleur().setMode(e.getSource() == this.btnDeplacement, e.getSource() == this.btnSelecMulti);

		if(e.getSource() == this.btnRelier)
		{

		}
		else if(e.getSource() == this.btnAjouter)
		{
			this.frameMere.getControleur().ajouterClasse("null", "Nouvelle Classe", null, false, 0, 0, true, true);
			this.frameMere.getPanelParametrage().majArbre();
			this.frameMere.actualiserPanelGraphique();

			this.frameMere.getControleur().setMode(this.modeActif == this.btnDeplacement, this.modeActif == this.btnSelecMulti);
		}
		else if(e.getSource() == this.btnSupprimer)
		{
			Controleur.Controleur ctrl = this.frameMere.getControleur();
			if(ctrl.getClasseSelectionnee() != null)
			{
				ctrl.supprimerClasse(ctrl.getClasseSelectionnee());
				ctrl.setClasseSelectionnee(null);
				this.frameMere.getPanelParametrage().majArbre();
				this.frameMere.actualiserPanelGraphique();
			}
			this.frameMere.getControleur().setMode(this.modeActif == this.btnDeplacement, this.modeActif == this.btnSelecMulti);
		}
		else if(e.getSource() == this.btnAnnuler)
		{
			this.frameMere.getControleur().depiler();
			this.frameMere.getPanelParametrage().majArbre();
			this.frameMere.actualiserPanelGraphique();
			this.frameMere.getControleur().setMode(this.modeActif == this.btnDeplacement, this.modeActif == this.btnSelecMulti);
		}
		else if(e.getSource() == this.btnRefaire)
		{
			
		}
	}
}
