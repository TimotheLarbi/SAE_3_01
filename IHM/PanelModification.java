package IHM;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import java.awt.event.*;


import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;


public class PanelModification extends JPanel  implements ActionListener
{
	

	private Frame frameMere;
	private JTextField[] Attributs;
	private JTextField[] Methodes;

	public PanelModification(Frame frameMere, int indiceClasse)
	{
		this.frameMere = frameMere;

		if (indiceClasse != -1)
		{

			System.out.println(this.frameMere.getControleur().getDiagramme().getEnsClasse().size());

			this.setLayout(new GridLayout(10, 2));
			this.setPreferredSize(new Dimension(100, 200));
			this.setBorder(BorderFactory.createTitledBorder("Modifications"));

			

			this.add(new JLabel("Nom classe"));
			this.add(new JTextArea(this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse).getNom()));

			int nbAttribut = this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse).getNbAttribut();
			int nbMethode  = this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse).getNbMethode();

			this.Attributs = new JTextField[nbAttribut];
			this.Methodes = new JTextField[nbMethode];

			for (int cptAttribut = 0 ; cptAttribut < nbAttribut ; cptAttribut++)
			{
				this.add(new JLabel("Nom attribut " + cptAttribut));
				this.Attributs[cptAttribut] = new JTextField(this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse).getAttribut(cptAttribut).getNomAttribut());
				this.Attributs[cptAttribut].addActionListener(this);
				this.add(this.Attributs[cptAttribut]);
			}

			for (int cptMethode = 0 ; cptMethode < nbMethode ; cptMethode++)
			{
				this.add(new JLabel("Nom méthode " + cptMethode));
				this.Methodes[cptMethode] = new JTextField(this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse).getMethode(cptMethode).getNomString());
				this.Methodes[cptMethode].addActionListener(this);
				this.add(this.Methodes[cptMethode]);
			}

			this.setVisible(true);
		}
	}

	public void actionPerformed(ActionEvent e)
	{
		for( int cptAttribut = 0 ; cptAttribut < this.Attributs.length ; cptAttribut++)
		{
			if (e.getSource() == this.Attributs[cptAttribut])
			{
				
			}
		}

		for( int cptMethode = 0 ; cptMethode < this.Attributs.length ; cptMethode++)
		{
			if (e.getSource() == this.Methodes[cptMethode])
			{
				
			}
		}

	}


}






