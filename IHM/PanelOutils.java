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
	private JButton btnRelier;

	public PanelOutils(Frame frameMere)
	{
		this.frameMere = frameMere;

		this.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
		this.setPreferredSize(new Dimension(0, 60));
		this.setBorder(BorderFactory.createTitledBorder("Outils"));

		this.ajouterBoutons();
	}

	private void ajouterBoutons()
	{
		this.btnAnnuler   = new JButton("Annuler"  );
		this.btnRefaire   = new JButton("Refaire"  );
		this.btnAjouter   = new JButton("Ajouter"  );
		this.btnSupprimer = new JButton("Supprimer");
		this.btnRelier    = new JButton("Relier"   );

		JButton[] tabBtn = {this.btnAnnuler, this.btnRefaire, this.btnAjouter, this.btnSupprimer, this.btnRelier };

		for(JButton btn : tabBtn )
		{
			btn.addActionListener(this);
			this.add(btn);
		}
	}

	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource() == this.btnAnnuler)
		{

		}
		else if(e.getSource() == this.btnRefaire)
		{

		}
		else if(e.getSource() == this.btnAjouter)
		{

		}
		else if(e.getSource() == this.btnSupprimer)
		{
			
		}
		else if(e.getSource() == this.btnRelier)
		{

		}
	}
}
