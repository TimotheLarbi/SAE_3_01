package IHM;

import javax.swing.*;
import java.awt.*;

import java.util.List;

public class PanelParametrage extends JPanel  
{
    public JLabel    txtNomCadre ;
    public JButton   btnAjouter ;
    public JButton   btnModifier ;
    public JButton   btnActualiser ;

    private Frame frameMere;
    
    public PanelParametrage ( Frame frameMere )
    {
        this.frameMere = frameMere;
        this.setLayout(new BorderLayout(10, 10));

        this.add(this.panelNord() , BorderLayout.NORTH ) ;
        this.add(this.panelMilieux(frameMere) ) ;

        this.setVisible(true);
    }

    public JPanel panelNord ()
    {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        this.txtNomCadre   = new JLabel("Cadre Parametrage") ;
        this.btnAjouter    = new JButton("ajouter");
        this.btnModifier   = new JButton("modifier");
        this.btnActualiser = new JButton("actualiser");

        panel.add(this.txtNomCadre) ;
        panel.add(this.btnAjouter ) ;
        panel.add(this.btnModifier) ;
        panel.add(this.btnActualiser) ;

        return panel;
    }

    public JPanel panelMilieux( Frame frameMere )
    {
        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);


		for (List<String> classe : frameMere.getControleur().getArbre())
		{
			for (String ligne : classe)
				panel.add(new JLabel(ligne));

			panel.add(Box.createVerticalGlue());
		}

        return panel;

    }
}
