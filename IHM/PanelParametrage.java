
package IHM;

import javax.swing.*;
import java.awt.*;

import metier.*;

public class PanelParametrage extends JPanel
{
    public JLabel txtNomCadre;
    public JButton btnAjouter;
    public JButton btnSupprimer;
    public JButton btnActualiser;

    private Frame frameMere;
    private JPanel panelArbre;


    public PanelParametrage(Frame frameMere)
    {
        this.frameMere = frameMere;

        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(350, 0));

        this.add(this.panelNord()  , BorderLayout.NORTH );
        this.add(this.panelMilieu(), BorderLayout.CENTER);

        this.setVisible(true);
    }

    public JPanel panelNord()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        this.txtNomCadre   = new JLabel ("Explorateur du diagramme");
        this.btnAjouter    = new JButton("Ajouter");
        this.btnSupprimer  = new JButton("Supprimer");
        this.btnActualiser = new JButton("Actualiser");

        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelBoutons.add(this.btnAjouter);
        panelBoutons.add(this.btnSupprimer);
        panelBoutons.add(this.btnActualiser);

        panel.add(this.txtNomCadre);
        panel.add(panelBoutons);

        return panel;
    }

    public JScrollPane panelMilieu()
    {
        this.panelArbre = new JPanel();
        this.panelArbre.setLayout(new BoxLayout(this.panelArbre, BoxLayout.Y_AXIS));
        this.panelArbre.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel labelNomDiagramme = new JLabel(this.frameMere.getControleur().getDiagramme().getNom());
               labelNomDiagramme.setFont(labelNomDiagramme.getFont().deriveFont(Font.BOLD));

        this.panelArbre.add(labelNomDiagramme);

        for (Classe classe : this.frameMere.getControleur().getDiagramme().getEnsClasse())
        {
            this.afficherClasse(classe);
        }

        return new JScrollPane(this.panelArbre);
    }

    public void afficherClasse(Classe classe)
    {

        JLabel lblClasse = new JLabel("  └── " + classe.getNom());

        lblClasse.setFont(lblClasse.getFont().deriveFont(Font.BOLD));
        // lblClasse.addMouseListener(...); // Tu pourras le rendre cliquable ici
        this.panelArbre.add(lblClasse);

        this.afficherAttribut(classe);
        this.afficherMethode(classe);
    }

    public void afficherAttribut(Classe classe)
    {
        JLabel lblAttributs = new JLabel("        └──  Attributs" );
        lblAttributs.setFont(lblAttributs.getFont().deriveFont(Font.BOLD));
        this.panelArbre.add(lblAttributs) ;
        
        for (Attribut attr : classe.getEnsAttribut())
        {
            JLabel lblAttr = new JLabel("                ├── " + attr.getNomAttribut() + " : " + attr.getRetourAttribut());
            // lblAttr.addMouseListener(...);
            this.panelArbre.add(lblAttr);
        }

    }

    public void afficherMethode(Classe classe)
    {
        JLabel lblMethode = new JLabel("        └──  Methodes" );
        lblMethode.setFont(lblMethode.getFont().deriveFont(Font.BOLD));
        this.panelArbre.add(lblMethode) ;

        for (Methode meth : classe.getEnsMethode())
        {
            JLabel lblAttr = new JLabel("                ├── " + meth.getNomString() + " : " + meth.getNomString());
            // lblAttr.addMouseListener(...);
            this.panelArbre.add(lblAttr);
        }
    }


    public void majArbre()
    {
        this.panelArbre.removeAll();

        JLabel labelNomDiagramme = new JLabel(this.frameMere.getControleur().getDiagramme().getNom());
        labelNomDiagramme.setFont(labelNomDiagramme.getFont().deriveFont(Font.BOLD));
        this.panelArbre.add(labelNomDiagramme);

        for (Classe classe : this.frameMere.getControleur().getDiagramme().getEnsClasse())
        {
            this.afficherClasse(classe);
        }

        this.panelArbre.revalidate();
        this.panelArbre.repaint();
    }
}