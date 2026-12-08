package SAE_3_01.IHM;

import javax.swing.*;
import java.awt.*;

public class PanelParametrage extends JPanel  
{
    JLabel    txtNomCadre ;
    JButton   btnAjouter ;
    JButton   btnModifier ;
    JButton   btnActualiser ;
    
    public PanelParametrage ()
    {
        this.setLayout(new BorderLayout(10, 10));

        this.add(this.panelNord() , BorderLayout.NORTH ) ;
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
}
