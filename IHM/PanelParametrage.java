package IHM;

import java.util.ArrayList;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class PanelParametrage extends JPanel implements ActionListener, MouseListener
{
    private static final int LARGEUR_FLECHE = 18;

    private Frame             frameMere;
    private JPanel            panelArbre;
    private ArrayList<String> repliees = new ArrayList<String>();

    public JLabel  txtNomCadre;
    public JButton btnActualiser;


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
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        this.txtNomCadre   = new JLabel ("Explorateur du diagramme");
        this.btnActualiser = new JButton(new ImageIcon(new ImageIcon("./images/rafraichir.png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));
        this.btnActualiser.setToolTipText("Actualiser");
        this.btnActualiser.setBorderPainted(false);
        this.btnActualiser.setContentAreaFilled(false);
        this.btnActualiser.setOpaque(false);
        this.btnActualiser.setFocusPainted(false);
        this.btnActualiser.addActionListener(this);
        this.btnActualiser.addMouseListener(this);

        panel.add(this.txtNomCadre, BorderLayout.WEST);
        panel.add(this.btnActualiser, BorderLayout.EAST);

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
        int debut = this.panelArbre.getComponentCount();
        boolean selectionnee = ctrl.estClasseSelectionnee(indiceClasse);
        JLabel lblClasse = new JLabel("  └── " + ctrl.getNomClasse(indiceClasse));
        
        this.configurerLabelLigne(lblClasse, selectionnee);
        lblClasse.setFont(new Font("Monospaced", Font.BOLD, 12));
        if(selectionnee)
            lblClasse.setBackground(new Color(160, 190, 230));

        this.panelArbre.add(lblClasse);

        this.afficherAttribut(indiceClasse);
        this.afficherMethode(indiceClasse);
        this.afficherLien(indiceClasse);

        this.appliquerRepli(indiceClasse, debut);
    }

    public void afficherAttribut(int indiceClasse)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        boolean selectionnee = ctrl.estClasseSelectionnee(indiceClasse);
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
        boolean selectionnee = ctrl.estClasseSelectionnee(indiceClasse);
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
        Controleur.Controleur ctrl         = this.frameMere.getControleur();
        boolean               selectionnee = ctrl.estClasseSelectionnee( indiceClasse );
        String                nomClasse    = ctrl.getNomClasse(indiceClasse);

        JLabel lblTitreLien = new JLabel("    └──  Liens");
        this.configurerLabelLigne(lblTitreLien, selectionnee);
        this.panelArbre.add(lblTitreLien);

        ArrayList<Integer> liensClasse = new ArrayList<Integer>();
        int tailleMaxSource = 1;

        for (int cpt = 0; cpt < ctrl.getNbLien(); cpt++)
        {
            String source = ctrl.getNomSourceLien(cpt);
            String cible  = ctrl.getNomCibleLien(cpt);

            if (source.equals(nomClasse) || cible.equals(nomClasse))
            {
                liensClasse.add(cpt);
                if (source.length() > tailleMaxSource)
                    tailleMaxSource = source.length();
            }
        }

        for (int cpt = 0; cpt < liensClasse.size(); cpt++)
        {
            String branche    = (cpt == liensClasse.size() - 1) ? "        └── " : "        ├── ";
            int    indiceLien = liensClasse.get(cpt);

            String source   = ctrl.getNomSourceLien(indiceLien);
            String cible    = ctrl.getNomCibleLien(indiceLien);
            String multSrc  = ctrl.getMultSourceLien(indiceLien);
            String multCibl = ctrl.getMultCibleLien(indiceLien);

            String texte = "";
            if (source.equals(nomClasse))
            {
                texte = branche + source
                                + " [" + multSrc  + "]"
                                + " -- "
                                + "[" + multCibl + "] "
                                + cible;
            }
            else
            {
                texte = branche + cible
                                + " [" + multCibl + "]"
                                + " -- "
                                + "[" + multSrc  + "] "
                                + source;
            }

            JLabel lblLien = new JLabel(texte);
            this.configurerLabelLigne(lblLien, selectionnee);
            this.panelArbre.add(lblLien);
        }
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


    private boolean estReplie(String cle)
    {
        return this.repliees.contains(cle);
    }

    private void basculerRepli(String cle)
    {
        if (this.repliees.contains(cle))
            this.repliees.remove(cle);
        else
            this.repliees.add(cle);
    }

    private void ajouterFleche(JLabel lbl, boolean replie)
    {
        String texte     = lbl.getText();
        int    nbEspaces = 0;

        while (texte.charAt(nbEspaces) == ' ')
            nbEspaces++;

        int largeur = nbEspaces * lbl.getFontMetrics(lbl.getFont()).charWidth(' ');

        lbl.setIcon(this.creerIconeFleche(replie, largeur));
        lbl.setIconTextGap(0);
        lbl.setText(texte.substring(nbEspaces));
    }

    private ImageIcon creerIconeFleche(boolean replie, int largeur)
    {
        int           largeurIcone = Math.max(largeur, 14);
        int           x            = largeurIcone - 14;
        BufferedImage image        = new BufferedImage(largeurIcone, 14, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    g2           = image.createGraphics();
        Color         couleur      = UIManager.getColor("Label.foreground");

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(couleur != null ? couleur : Color.DARK_GRAY);

        if (replie)
            g2.fillPolygon(new int[] { x + 3, x + 3, x + 11 }, new int[] { 1, 13, 7 }, 3);
        else
            g2.fillPolygon(new int[] { x + 1, x + 13, x + 7 }, new int[] { 3, 3, 11 }, 3);

        g2.dispose();

        return new ImageIcon(image);
    }

    private void appliquerRepli(int indiceClasse, int debut)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        String  nomClasse     = ctrl.getNomClasse(indiceClasse);
        boolean classeRepliee = this.estReplie(nomClasse + "#C");
        int     debutAttribut = debut + 1;
        int     debutMethode  = debutAttribut + 1 + ctrl.getNbAttribut(indiceClasse);
        int     debutLien     = debutMethode  + 1 + ctrl.getNbMethode (indiceClasse);
        int     fin           = this.panelArbre.getComponentCount();

        this.ajouterFleche((JLabel) this.panelArbre.getComponent(debut), classeRepliee);

        this.appliquerRepliSection(nomClasse + "#A", debutAttribut, debutMethode, classeRepliee);
        this.appliquerRepliSection(nomClasse + "#M", debutMethode , debutLien   , classeRepliee);
        this.appliquerRepliSection(nomClasse + "#L", debutLien    , fin         , classeRepliee);
    }

    private void appliquerRepliSection(String cle, int debut, int fin, boolean classeRepliee)
    {
        boolean replie = this.estReplie(cle);

        if (fin - debut > 1)
            this.ajouterFleche((JLabel) this.panelArbre.getComponent(debut), replie);

        this.panelArbre.getComponent(debut).setVisible(!classeRepliee);

        for (int cpt = debut + 1; cpt < fin; cpt++)
            this.panelArbre.getComponent(cpt).setVisible(!classeRepliee && !replie);
    }

    private boolean clicSurFleche(JLabel lbl, int x)
    {
        Icon fleche = lbl.getIcon();
        if (fleche == null)
            return false;

        int debutFleche = Math.max(fleche.getIconWidth(), 14) - 14;
        return x >= debutFleche && x < debutFleche + 14;
    }

    private boolean basculerSiTitre(int indiceClasse, int decalage, JLabel lbl, int x, int nbLiens)
    {
        Controleur.Controleur ctrl = this.frameMere.getControleur();
        String nomClasse = ctrl.getNomClasse(indiceClasse);
        int    nbAttribut = ctrl.getNbAttribut(indiceClasse);
        int    nbMethode  = ctrl.getNbMethode (indiceClasse);

        if (decalage == 0 && x < LARGEUR_FLECHE)
        {
            this.basculerRepli(nomClasse + "#C");
            return true;
        }
        if (decalage == 1 && nbAttribut > 0 && this.clicSurFleche(lbl, x))
        {
            this.basculerRepli(nomClasse + "#A");
            return true;
        }
        if (decalage == 2 + nbAttribut && nbMethode > 0 && this.clicSurFleche(lbl, x))
        {
            this.basculerRepli(nomClasse + "#M");
            return true;
        }
        if (decalage == 3 + nbAttribut + nbMethode && nbLiens > 0 && this.clicSurFleche(lbl, x))
        {
            this.basculerRepli(nomClasse + "#L");
            return true;
        }

        return false;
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
        if(e.getSource() == this.btnActualiser)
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
            return;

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
                if (this.basculerSiTitre(indiceClasse, indiceClique - indiceDebut, (JLabel) compClique, e.getX(), nbLiensClasse))
                {
                    this.majArbre();
                    return;
                }

                 if(e.isControlDown())
                {
                    java.util.List<Integer> indices = new java.util.ArrayList<Integer>();

                    for(int cpt = 0; cpt < ctrl.getNbClasseSelectionnee(); cpt++)
                        indices.add(ctrl.getIndClasseSelectionnee(cpt));

                    if(indices.contains(indiceClasse))
                        indices.remove(Integer.valueOf(indiceClasse));
                    else
                        indices.add(indiceClasse);

                    ctrl.setClassesSelectionnees(indices);
                }
                else
                {
                    ctrl.setClasseSelectionnee(indiceClasse);

                    if(indiceClique == indiceDebut)
                        this.basculerRepli(ctrl.getNomClasse(indiceClasse) + "#C");

                    if(e.getClickCount() == 2)
                        ctrl.setPosition(indiceClasse);
                    
                }

                this.majArbre();
                return;
            }

            indiceDebut = indiceFin;
        }
    }
    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e)
    {
        if(e.getSource() == this.btnActualiser)
        {
            this.btnActualiser.setBackground(new Color(220, 220, 220));
            this.btnActualiser.setContentAreaFilled(true);
            this.btnActualiser.setOpaque(true);
        }
    }

    public void mouseExited(MouseEvent e)
    {
        if(e.getSource() == this.btnActualiser)
        {
            this.btnActualiser.setContentAreaFilled(false);
            this.btnActualiser.setOpaque(false);
        }
    }
}