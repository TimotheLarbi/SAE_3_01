
package IHM;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class PanelParametrage extends JPanel implements ActionListener, MouseListener
{
    public JLabel  txtNomCadre;
    public JButton btnAjouter;
    public JButton btnSupprimer;
    public JButton btnActualiser;

    private Frame  frameMere;
    private JPanel panelArbre;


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

        this.setPreferredSize(new Dimension(
            Math.max(this.getPreferredSize().width, panel.getPreferredSize().width),
            this.getPreferredSize().height
        ));

        return panel;
    }

    public JScrollPane panelMilieu()
    {
        this.panelArbre = new JPanel();
        this.panelArbre.setLayout(new BoxLayout(this.panelArbre, BoxLayout.Y_AXIS));
        this.panelArbre.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        this.panelArbre.addMouseListener(this);

        Controleur.Controleur ctrl = this.frameMere.getControleur();
        JLabel labelNomDiagramme = new JLabel(ctrl.getNomDiagramme());
               labelNomDiagramme.setFont(labelNomDiagramme.getFont().deriveFont(Font.BOLD));

        this.panelArbre.add(labelNomDiagramme);

        for(int indiceClasse = 0; indiceClasse < ctrl.getNbClasse(); indiceClasse++)
            this.afficherClasse(indiceClasse);

        JScrollPane scroll = new JScrollPane(this.panelArbre);
        scroll.getVerticalScrollBar().setUnitIncrement(10);
        scroll.getHorizontalScrollBar().setUnitIncrement(10);

        return scroll;
    }

    public void afficherClasse(int indiceClasse)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        boolean selectionnee = indiceClasse == ctrl.getIndiceClasseSelectionnee();
        JLabel lblClasse = new JLabel("  └── " + ctrl.getNomClasse(indiceClasse));
        
        this.configurerLabelLigne(lblClasse, selectionnee);
        lblClasse.setFont(new Font("Monospaced", Font.BOLD, 12));
        if(selectionnee)
            lblClasse.setBackground(new Color(160, 190, 230));

        this.panelArbre.add(lblClasse);

        this.afficherAttribut(indiceClasse);
        this.afficherMethode(indiceClasse);
        this.afficherLien(indiceClasse);
    }

    public void afficherAttribut(int indiceClasse)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        boolean selectionnee = indiceClasse == ctrl.getIndiceClasseSelectionnee();
        int taillemaxAttribut = 1 ;
        for ( int cpt = 0 ; cpt < ctrl.getNbAttribut(indiceClasse) ; cpt++ )
        {
            int cpttailleAttribut = 0 ;
            String res = ctrl.getNomAttribut(indiceClasse, cpt);

            cpttailleAttribut = res.length() ;

            if ( cpttailleAttribut > taillemaxAttribut ) taillemaxAttribut = cpttailleAttribut ;

        }

        JLabel lblAttributs = new JLabel("    └──  Attributs" );
        this.configurerLabelLigne(lblAttributs, selectionnee);
        this.panelArbre.add(lblAttributs) ;

        for ( int cpt = 0 ; cpt < ctrl.getNbAttribut(indiceClasse) ; cpt++ )
        {
            JLabel lblAttr ;
            if ( cpt == ctrl.getNbAttribut(indiceClasse) -1 )
            {
                lblAttr = new JLabel("        └── " + String.format("%-" + taillemaxAttribut + "s", ctrl.getNomAttribut(indiceClasse, cpt)) + " : " + ctrl.getTypeAttribut(indiceClasse, cpt));
            }
            else 
            {
                lblAttr = new JLabel("        ├── " + String.format("%-" + taillemaxAttribut + "s", ctrl.getNomAttribut(indiceClasse, cpt)) + " : " + ctrl.getTypeAttribut(indiceClasse, cpt));
            }
            
            this.configurerLabelLigne(lblAttr, selectionnee);
            this.panelArbre.add(lblAttr);
        }
    }

    public void afficherMethode(int indiceClasse)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        boolean selectionnee = indiceClasse == ctrl.getIndiceClasseSelectionnee();
        int taillemaxMethode = 1 ;
        for ( int cpt = 0 ; cpt < ctrl.getNbMethode(indiceClasse) ; cpt++ )
        {
            String signature = ctrl.getNomMethode(indiceClasse, cpt) + "(" ;

            for ( int cpt2 = 0 ; cpt2 < ctrl.getNbParametre(indiceClasse, cpt) ; cpt2++ )
            {
                if ( cpt2 == ctrl.getNbParametre(indiceClasse, cpt) - 1 )
                    signature += ctrl.getParametreMethode(indiceClasse, cpt, cpt2);
                else 
                    signature += ctrl.getParametreMethode(indiceClasse, cpt, cpt2) + ", ";
            }
            signature += ")" ;

            if ( signature.length() > taillemaxMethode )
                taillemaxMethode = signature.length() ;
        }

        JLabel lblMethode = new JLabel("    └──  Methodes" );
        this.configurerLabelLigne(lblMethode, selectionnee);
        this.panelArbre.add(lblMethode) ;

        for ( int cpt = 0 ; cpt < ctrl.getNbMethode(indiceClasse) ; cpt++ )
        {
            String branche = ( cpt == ctrl.getNbMethode(indiceClasse) - 1 ) ? "        └── " : "        ├── " ;
            String signature = ctrl.getNomMethode(indiceClasse, cpt) + "(" ;

            for ( int cpt2 = 0 ; cpt2 < ctrl.getNbParametre(indiceClasse, cpt) ; cpt2++ )
            {
                if ( cpt2 == ctrl.getNbParametre(indiceClasse, cpt) - 1 )
                    signature += ctrl.getParametreMethode(indiceClasse, cpt, cpt2);
                else 
                    signature += ctrl.getParametreMethode(indiceClasse, cpt, cpt2) + ", ";
            }
            signature += ")" ;

            String res = branche + String.format("%-" + taillemaxMethode + "s", signature) ;

            String retour = ctrl.getRetourMethode(indiceClasse, cpt);
            if (retour != null && !retour.isEmpty())
                res += " : " + retour;

            JLabel lblMeth = new JLabel(res) ;
            this.configurerLabelLigne(lblMeth, selectionnee);
            this.panelArbre.add(lblMeth);
        }
    }

    public void afficherLien(int indiceClasse)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        boolean selectionnee = indiceClasse == ctrl.getIndiceClasseSelectionnee();
        String  nomClasse    = ctrl.getNomClasse(indiceClasse);

        JLabel lblTitreLien = new JLabel("    └──  Liens");
        this.configurerLabelLigne(lblTitreLien, selectionnee);
        this.panelArbre.add(lblTitreLien);

        java.util.List<String> liensClasse = new java.util.ArrayList<String>();
        int tailleMaxSource = 1;

        for (int cpt = 0; cpt < ctrl.getNbLien(); cpt++)
        {
            String source = ctrl.getNomSourceLien(cpt);
            String cible  = ctrl.getNomCibleLien(cpt);

            if (source.equals(nomClasse) || cible.equals(nomClasse))
            {
                liensClasse.add(source + ";" + cible);
                if (source.length() > tailleMaxSource)
                    tailleMaxSource = source.length();
            }
        }

        for (int cpt = 0; cpt < liensClasse.size(); cpt++)
        {
            String[] parties = liensClasse.get(cpt).split(";");
            String   branche = (cpt == liensClasse.size() - 1) ? "        └── " : "        ├── ";
            String   texte   = branche + String.format("%-" + tailleMaxSource + "s", parties[0]) + " -- " + parties[1];

            JLabel lblLien = new JLabel(texte);
            this.configurerLabelLigne(lblLien, selectionnee);
            this.panelArbre.add(lblLien);
        }
    }


    private void configurerLabelLigne(JLabel lbl)
    {
        this.configurerLabelLigne(lbl, false);
    }

    private void configurerLabelLigne(JLabel lbl, boolean selectionnee)
    {
        lbl.setFont(new Font("Monospaced", Font.BOLD, 12));
              
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, lbl.getPreferredSize().height + 4));
        if(selectionnee)
        {
            lbl.setOpaque(true);
            lbl.setBackground(new Color(200, 220, 255));
        }
        lbl.addMouseListener(this);
    }


    public void majArbre()
    {
        this.panelArbre.removeAll();

        Controleur.Controleur ctrl = this.frameMere.getControleur();
        JLabel labelNomDiagramme = new JLabel(ctrl.getNomDiagramme());
        labelNomDiagramme.setFont(labelNomDiagramme.getFont().deriveFont(Font.BOLD));
        this.panelArbre.add(labelNomDiagramme);

        for(int indiceClasse = 0; indiceClasse < ctrl.getNbClasse(); indiceClasse++)
            this.afficherClasse(indiceClasse);

        this.panelArbre.revalidate();
        this.panelArbre.repaint();
    }

    public void actionPerformed(ActionEvent e)
    {
        if(e.getSource() == this.btnAjouter)
        {
            this.frameMere.getControleur().appliquerAjout();
            //actualiser le mode actif aussi
        }
        else if(e.getSource() == this.btnSupprimer)
        {
            this.frameMere.getControleur().appliquerSuppression();
            // Il y aura surement besoin d'actualiser le dernier mode actif dans panelDiagramme quand mode selection et lien seront fais
        }
        else if(e.getSource() == this.btnActualiser)
        {
            Controleur.Controleur ctrl = this.frameMere.getControleur();
            try
            {
                if(ctrl.estFichierModifie())
                {
                    Object[] options = {"Enregistrer et actualiser", "Annuler", "Ne pas enregistrer" };
                    int choix = JOptionPane.showOptionDialog(
                        this.frameMere,
                        "Le fichier " + ctrl.getFichierCourant().getName() + " contient des modifications non enregistré \n\n" +
                        "Voulez vous enregistrer avant d'actualiser ?",
                        "Veuillez confirmez...",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null, options, options[0]
                    );

                    switch(choix)
                    {
                        case 0  -> this.frameMere.enregistrerFichier();
                        case 2  -> { }
                        default -> { return; }
                    }
                }

                ctrl.chargerDiagramme(ctrl.getFichierCourant());
                this.frameMere.actualiserPanelGraphique();
            }
            catch (IOException e1)
            {
                JOptionPane.showMessageDialog(this.frameMere,
                    "Impossible de vérifier ou d'actualiser le diagramme : " + e1.getMessage(),
                    "Erreur de lecture", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void mouseClicked(MouseEvent e)
    {
        Component compClique = (Component) e.getSource();

        if (compClique == this.panelArbre)
        {
            compClique = this.panelArbre.getComponentAt(15, e.getY());
        }

        int indiceClique = this.panelArbre.getComponentZOrder(compClique);
        if (indiceClique < 1) return;

        int indiceDebut = 1;

        Controleur.Controleur ctrl = this.frameMere.getControleur();
        for (int indiceClasse = 0; indiceClasse < ctrl.getNbClasse(); indiceClasse++)
        {
            String nomClasse = ctrl.getNomClasse(indiceClasse);
            int nbLiensClasse = 0;

            for (int cpt = 0; cpt < ctrl.getNbLien(); cpt++)
            {
                if (ctrl.getNomSourceLien(cpt).equals(nomClasse) || ctrl.getNomCibleLien(cpt).equals(nomClasse))
                    nbLiensClasse++;
            }
            
            int indiceFin = indiceDebut + 4 + ctrl.getNbAttribut(indiceClasse) + ctrl.getNbMethode(indiceClasse) + nbLiensClasse;

            if (indiceClique >= indiceDebut && indiceClique < indiceFin)
            {
                ctrl.setClasseSelectionnee(indiceClasse);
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