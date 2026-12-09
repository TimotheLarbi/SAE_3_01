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
	private JTextField   nomClasse;
	private JTextField[] Attributs;
	private JTextField[] Methodes;
	private int indiceClasse;

	public PanelModification(Frame frameMere, int indiceClasse)
	{
		this.frameMere    = frameMere;
		this.indiceClasse = indiceClasse;

		if (indiceClasse != -1)
		{

			System.out.println(this.frameMere.getControleur().getDiagramme().getEnsClasse().size());

			this.setLayout(new GridLayout(10, 2));
			this.setPreferredSize(new Dimension(100, 200));
			this.setBorder(BorderFactory.createTitledBorder("Modifications"));

			

			this.add(new JLabel("Nom classe"));

			this.nomClasse = new JTextField(this.frameMere.getControleur().getDiagramme().getClasse(indiceClasse).getNom());
			this.add(this.nomClasse);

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

	}


}






