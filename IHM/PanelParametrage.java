
package IHM;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

import metier.*;

public class PanelParametrage extends JPanel implements ActionListener, MouseListener
{
    public JLabel txtNomCadre;
    public JButton btnAjouter;
    public JButton btnSupprimer;
    public JButton btnActualiser;

    private Frame frameMere;
    private JPanel panelArbre;
    //private Classe classeSelectionnee;


    public PanelParametrage(Frame frameMere)
    {
        this.frameMere = frameMere;

        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(280, 0));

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

        this.btnAjouter   .addActionListener(this);
        this.btnSupprimer  .addActionListener(this);
        this.btnActualiser.addActionListener(this);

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

        JScrollPane scroll = new JScrollPane(this.panelArbre);
        scroll.getVerticalScrollBar().setUnitIncrement(10);
        scroll.getHorizontalScrollBar().setUnitIncrement(10);

        return scroll;
    }

    public void afficherClasse(Classe classe)
    {

        JLabel lblClasse = new JLabel("  └── " + classe.getNom());

        lblClasse.setFont(lblClasse.getFont().deriveFont(Font.BOLD));
        if (classe == this.frameMere.getControleur().getClasseSelectionnee())
        {
            lblClasse.setOpaque(true);
            lblClasse.setBackground(new Color(200, 220, 255));
        }
        lblClasse.addMouseListener(this);
        this.panelArbre.add(lblClasse);

        this.afficherAttribut(classe);
        this.afficherMethode(classe);
    }

    public void afficherAttribut(Classe classe)
    {
        JLabel lblAttributs = new JLabel("        └──  Attributs" );
        lblAttributs.setFont(lblAttributs.getFont().deriveFont(Font.BOLD));
        lblAttributs.addMouseListener(this);
        this.panelArbre.add(lblAttributs) ;

         for ( int cpt = 0 ; cpt < classe.getNbAttribut() ; cpt++ )
        {
            JLabel lblAttr ;
            if ( cpt == classe.getNbAttribut() -1 )
            {
                lblAttr = new JLabel("                └── " + classe.getAttribut(cpt).getNomAttribut() + " : " + classe.getAttribut(cpt).getRetourAttribut());
            }
            else 
            {
                lblAttr = new JLabel("                ├── " +classe.getAttribut(cpt).getNomAttribut() + " : " + classe.getAttribut(cpt).getRetourAttribut());
            }
            
            lblAttr.addMouseListener(this);
            this.panelArbre.add(lblAttr);
        }
    }

    public void afficherMethode(Classe classe)
    {
        JLabel lblMethode = new JLabel("        └──  Methodes" );
        lblMethode.setFont(lblMethode.getFont().deriveFont(Font.BOLD));
        lblMethode.addMouseListener(this);
        this.panelArbre.add(lblMethode) ;

        for ( int cpt = 0 ; cpt < classe.getNbMethode() ; cpt++ )
        {
            JLabel lblMeth ;
            String res ;

            if ( cpt ==  classe.getNbMethode()-1 )
                res = "               └── " + classe.getMethode(cpt).getNomString() ;
            else 
                res = "               ├── " + classe.getMethode(cpt).getNomString()  ;

            res += "(";

            for ( int cpt2 = 0 ; cpt2 < classe.getMethode(cpt).getParametreMethode().length ; cpt2 ++ )
            {
                if ( cpt2 == ( classe.getMethode(cpt).getParametreMethode().length -1 ) )
                    res += classe.getMethode(cpt).getStringParametre(cpt2)  ;
                else 
                    res += classe.getMethode(cpt).getStringParametre(cpt2) + ", "  ;
            }
            
            res += ")";

            String retour = classe.getMethode(cpt).getRetourMethode();

            if (retour != null && !retour.isEmpty() && !retour.equals("void"))
                res += " : " + retour;


            lblMeth = new JLabel(res) ;

            lblMeth.addMouseListener(this);
            this.panelArbre.add(lblMeth);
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

    public void actionPerformed(ActionEvent e)
    {
        if(e.getSource() == this.btnAjouter)
        {

        }
        else if(e.getSource() == this.btnSupprimer)
        {

        }
        else if(e.getSource() == this.btnActualiser)
        {
            Controleur.Controleur ctrl = this.frameMere.getControleur();
            try
            {
                ctrl.chargerDiagramme(ctrl.getFichierCourant());
                this.frameMere.actualiserPanelGraphique();
            }
            catch (IOException e1)
            {
                e1.printStackTrace();
            }
        }
    }

    public void mouseClicked(MouseEvent e)
    {
        int indiceClique = this.panelArbre.getComponentZOrder((Component) e.getSource());
        int indiceDebut = 1;

        for (Classe classe : this.frameMere.getControleur().getDiagramme().getEnsClasse())
        {
            int indiceFin = indiceDebut + 3 + classe.getNbAttribut() + classe.getNbMethode();

            if (indiceClique >= indiceDebut && indiceClique < indiceFin)
            {
                this.frameMere.getControleur().setClasseSelectionnee(classe);
                this.majArbre();
                return;
            }

            indiceDebut = indiceFin;
        }
    }
    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
}