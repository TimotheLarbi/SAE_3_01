package metier;

import java.util.List;
import java.util.ArrayList;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Diagramme 
{
    private static final int ECART_MIN       = 20;
    private static final int ECART_PLACEMENT = 40;
    private static final int MARGE_PLACEMENT = 40;
    private static final int ESPACE_GRILLE   = 60;

    private static final int    ECART_REORGANISATION     = 80;
    private static final int    DUREE_MAX_REORGANISATION = 3000;
    private static final double DISTANCE_MIN_CLASSE      = 0.3;

    private String                nom;
    private List<Classe>          ensClasse;
    private List<Classe>          classesAPlacer;
    private List<Lien>            ensLiens;
    private List<Chemin>          ensChemins;
    private PropertyChangeSupport pcs;

    public Diagramme(String nom)
    {
        this.nom            = nom;
        this.ensClasse      = new ArrayList<Classe>();
        this.ensLiens       = new ArrayList<Lien>  ();
        this.ensChemins     = new ArrayList<Chemin>();
        this.classesAPlacer = new ArrayList<Classe>();
        this.pcs            = new PropertyChangeSupport(this);
    }

    /*------------------*
	 *  Guetters
	 *-----------------*/

    public String       getNom        ()         { return this.nom              ;}
    public List<Classe> getEnsClasse  ()         { return this.ensClasse        ;}
    public List<Lien>   getEnsLiens   ()         { return this.ensLiens         ;}
    public List<Chemin> getEnsChemins ()         { return this.ensChemins       ;}
    public Classe       getClasse     (int id)   { return this.ensClasse.get(id);}
    public Classe       getClasseParId(String id)
    {
        for(Classe c : this.ensClasse)
            if(c.getId().equals(id))
                return c;

        return null;
    }
    public Chemin       getChemin     (Lien lien)
    {
        for(Chemin c : this.ensChemins)
            if(c.getLien().equals(lien))
                return c;

        return null;
    }

    /*------------------*
	 * Methodes
	 *-----------------*/

    /*---------------------*
	 * Gestion des Classe
	 *---------------------*/

    public boolean  ajouterClasse  (Classe classe)
    {
        if(classe == null) return false;

        for(Classe c : this.ensClasse)
            if(c.getNom().equals(classe.getNom()))
                return false;

        this.ensClasse.add(classe);
        this.notifierChangement();
        return true;
    }
    public void     supprimerClasse(Classe classe)
    {
        if(classe == null)
        {
            return;
        }

        for(int i = 0; i < this.ensClasse.size(); i++)
        {
            if(this.ensClasse.get(i).getNom().equals(classe.getNom()))
            {
                Classe classeSupprimee = this.ensClasse.remove(i);
                this.ensLiens.removeIf(lien ->
                    lien.source() == classeSupprimee ||
                    lien.cible() == classeSupprimee
                );

                for(int cpt = 0; cpt < this.ensLiens.size(); cpt++)
                    if(this.ensLiens.get(cpt).classeAssociation() == classeSupprimee)
                        this.ensLiens.set(cpt, this.ensLiens.get(cpt).sansClasseAssociation());

                this.recalculerChemins();
                return;
            }
        }
    }
    public boolean  deplacerClass  (Classe classe, int x, int y)
    {
        if(classe == null || !this.ensClasse.contains(classe)) return false;
        if(this.tropProche(classe, x, y))                      return false;

        classe.setX(x);
        classe.setY(y);

        return true;
    }
    public void     renommerClasse (Classe classe, String nouveauNom)
    {
        String ancienNom = classe.getNom();

        classe.setNom(nouveauNom);

        for(Classe c : this.ensClasse)
        {
            for(Attribut attribut : c.getEnsAttribut())
                attribut.setRetourAttribut(this.remplacerNomType(attribut.getRetourAttribut(), ancienNom, nouveauNom));

            for(Methode methode : c.getEnsMethode())
            {
                ArrayList<String> parametres = methode.getParametreMethode();

                methode.setRetourMethode(this.remplacerNomType(methode.getRetourMethode(), ancienNom, nouveauNom));

                for(int cpt = 0; parametres != null && cpt < parametres.size() ; cpt++)
                {
                    int separateur = parametres.get(cpt).indexOf(" : ");

                    if(separateur != -1)
                        parametres.set(cpt ,  parametres.get(cpt).substring(0, separateur + 3) + this.remplacerNomType(parametres.get(cpt).substring(separateur + 3), ancienNom, nouveauNom) );
                }
            }
        }

        this.notifierChangement();
    }
    public void     marquerAPlacer (Classe classe)                   { this.classesAPlacer.add(classe); }
    public boolean  tropProche     (Classe classe, int x, int y)     { return this.tropProche(classe, x, y, ECART_MIN, this.ensClasse.size()); }
    

    
    /**
     * Éloigne les classes qui se chevauchent ou sont trop proches des classes précédentes.
     */
    private void    ecarterClasses ()
    {
        for(int cpt = 1; cpt < this.ensClasse.size(); cpt++)
        {
            Classe classe = this.ensClasse.get(cpt);

            if(classe.getLargeur() > 0 && this.tropProche(classe, classe.getX(), classe.getY(), ECART_MIN, cpt))
                this.placerAilleurs(classe, cpt);
        }
    }

    /**
     * Indique si la position proposée pour une classe est trop proche d'une autre classe.
     *
     */
    private boolean tropProche     (Classe classe, int x, int y, int ecartMin, int nbClasses)
    {
        for(int cpt = 0; cpt < nbClasses; cpt++)
        {
            Classe autre = this.ensClasse.get(cpt);

            if(autre != classe)
            {
                int ecartH = Math.max(autre.getX() - (x + classe.getLargeur()), x - (autre.getX() + autre.getLargeur()));
                int ecartV = Math.max(autre.getY() - (y + classe.getHauteur()), y - (autre.getY() + autre.getHauteur()));

                if(ecartH < ecartMin && ecartV < ecartMin) return true;
            }
        }
        return false;
    }
    
    /*---------------------------*
	 * Reorganisation des Classe
	 *---------------------------*/

    public void reorganiserClasses()
    {
        int nbClasses = this.ensClasse.size();

        if(nbClasses == 0) return;

        this.classesAPlacer.clear();

        int nbColonnes = (int) Math.ceil(Math.sqrt(nbClasses));
        int nbLignes   = (nbClasses + nbColonnes - 1) / nbColonnes;
        int[] place    = new int[nbClasses];

        for(int cpt = 0; cpt < nbClasses; cpt++)
            place[cpt] = cpt;

        List<int[]> listeLiens = new ArrayList<int[]>();

        for(Lien lien : this.ensLiens)
        {
            int source = this.ensClasse.indexOf(lien.source());
            int cible  = this.ensClasse.indexOf(lien.cible ());

            if(source != -1 && cible != -1)
                listeLiens.add(new int[] { source, cible });
        }

        int[][] liens = listeLiens.toArray(new int[0][]);

        long    fin          = System.currentTimeMillis() + DUREE_MAX_REORGANISATION;
        int     meilleur     = this.compterCroisements(place, nbColonnes, liens, Integer.MAX_VALUE);
        boolean amelioration = true;

        while(amelioration && meilleur > 0)
        {
            amelioration = false;

            for(int a = 0; a < nbClasses; a++)
            {
                for(int b = a + 1; b < nbClasses && System.currentTimeMillis() < fin; b++)
                {
                    this.echanger(place, a, b);

                    int nb = this.compterCroisements(place, nbColonnes, liens, meilleur);

                    if(nb < meilleur)
                    {
                        meilleur     = nb;
                        amelioration = true;
                    }
                    else
                    {
                        this.echanger(place, a, b);
                    }
                }
            }
        }

        int[] largeurColonne = new int[nbColonnes];
        int[] hauteurLigne   = new int[nbLignes];

        for(int cpt = 0; cpt < nbClasses; cpt++)
        {
            Classe classe  = this.ensClasse.get(cpt);
            int    colonne = place[cpt] % nbColonnes;
            int    ligne   = place[cpt] / nbColonnes;

            largeurColonne[colonne] = Math.max(largeurColonne[colonne], classe.getLargeur());
            hauteurLigne  [ligne  ] = Math.max(hauteurLigne  [ligne  ], classe.getHauteur());
        }

        int[] xColonne = new int[nbColonnes];
        int[] yLigne   = new int[nbLignes];

        xColonne[0] = MARGE_PLACEMENT;
        yLigne  [0] = MARGE_PLACEMENT;

        for(int cpt = 1; cpt < nbColonnes; cpt++)
            xColonne[cpt] = xColonne[cpt - 1] + largeurColonne[cpt - 1] + ECART_REORGANISATION;

        for(int cpt = 1; cpt < nbLignes; cpt++)
            yLigne[cpt] = yLigne[cpt - 1] + hauteurLigne[cpt - 1] + ECART_REORGANISATION;

        for(int cpt = 0; cpt < nbClasses; cpt++)
        {
            this.ensClasse.get(cpt).setX(xColonne[place[cpt] % nbColonnes]);
            this.ensClasse.get(cpt).setY(yLigne  [place[cpt] / nbColonnes]);
        }
    }

    private int compterCroisements(int[] place, int nbColonnes, int[][] liens, int limite)
    {
        int nb = 0;

        for(int cpt1 = 0; cpt1 < liens.length && nb < limite; cpt1++)
        {
            int a = liens[cpt1][0];
            int b = liens[cpt1][1];

            for(int k = 0; k < place.length; k++)
                if(k != a && k != b && a != b && this.passeSur(place[a], place[b], place[k], nbColonnes))
                    nb++;

            for(int cpt2 = cpt1 + 1; cpt2 < liens.length; cpt2++)
            {
                int c = liens[cpt2][0];
                int d = liens[cpt2][1];

                if(a == c || a == d || b == c || b == d) continue;

                if(this.cote(place[a], place[b], place[c], nbColonnes) * this.cote(place[a], place[b], place[d], nbColonnes) <= 0
                && this.cote(place[c], place[d], place[a], nbColonnes) * this.cote(place[c], place[d], place[b], nbColonnes) <= 0)
                    nb++;
            }
        }

        return nb;
    }

    /**
     * Indique si le lien de la case a à la case b passe à moins de DISTANCE_MIN_CLASSE case de la case p.
     */
    private boolean passeSur(int a, int b, int p, int nbColonnes)
    {
        int dx = b % nbColonnes - a % nbColonnes;
        int dy = b / nbColonnes - a / nbColonnes;
        int px = p % nbColonnes - a % nbColonnes;
        int py = p / nbColonnes - a / nbColonnes;

        int longueur = dx * dx + dy * dy;
        int avance   = px * dx + py * dy;
        int ecart    = px * dy - py * dx;

        return avance > 0 && avance < longueur && ecart * ecart < DISTANCE_MIN_CLASSE * DISTANCE_MIN_CLASSE * longueur;
    }

    /**
     * Donne le côté du lien de la case a à la case b où se trouve la case p : -1 ou 1, et 0 si elle est sur le lien.
     */
    private int cote(int a, int b, int p, int nbColonnes)
    {
        int dx = b % nbColonnes - a % nbColonnes;
        int dy = b / nbColonnes - a / nbColonnes;
        int px = p % nbColonnes - a % nbColonnes;
        int py = p / nbColonnes - a / nbColonnes;

        int ecart = px * dy - py * dx;

        if(ecart != 0) return Integer.signum(ecart);

        int avance = px * dx + py * dy;

        if(avance < 0) return -1;

        return avance > dx * dx + dy * dy ? 1 : 0;
    }

    private void echanger(int[] tab, int a, int b)
    {
        int temp = tab[a];

        tab[a] = tab[b];
        tab[b] = temp;
    }

    /*----------------------*
	 * Gestion des Chemin
	 *----------------------*/

     public void recalculerChemins()
    {
        this.positionnerClassesSansCoordonnees();
        this.ecarterClasses();
        
        List<Chemin> nouveauxChemins = new ArrayList<Chemin>();

        for(Lien lien : this.ensLiens)
        {
            Chemin chemin = new Chemin(lien);

            chemin.calculer(this.ensClasse, nouveauxChemins);
            nouveauxChemins.add(chemin);
        }

        for(int cpt = 0; cpt < nouveauxChemins.size(); cpt++)
        {
            List<Chemin> autres = new ArrayList<Chemin>(nouveauxChemins);

            autres.remove(cpt);
            nouveauxChemins.get(cpt).calculer(this.ensClasse, autres);
        }

        this.ensChemins = nouveauxChemins;
        this.notifierChangement();
    }

    /**
     * Recalcule seulement les chemins des liens qui partent ou arrivent sur une des classes déplacées.
     */
    public void recalculerCheminsClasses(List<Classe> classesDeplacees)
    {
        for(int cpt = 0; cpt < this.ensChemins.size(); cpt++)
        {
            Chemin chemin = this.ensChemins.get(cpt);
            Lien   lien   = chemin.getLien();

            if(classesDeplacees.contains(lien.source()) || classesDeplacees.contains(lien.cible()))
            {
                List<Chemin> autres = new ArrayList<Chemin>(this.ensChemins);

                autres.remove(cpt);
                chemin.calculer(this.ensClasse, autres);
            }
        }

        this.notifierChangement();
    }

    /*----------------------*
	 * Gestion des Lien
	 *----------------------*/

    public boolean supprimerLien(Lien lien)
    {
        if(lien == null || !this.ensLiens.remove(lien)) return false;

        this.notifierChangement();

        return true;
    }
    public boolean ajouterLien  (Lien lien)
    {
        return this.ajouterLien(lien, this.ensLiens.size());
    }
    public boolean ajouterLien  (Lien lien, int indice)
    {
        if(lien == null || this.ensLiens.contains(lien)) return false;

        this.ensLiens.add(Math.max(0, Math.min(indice, this.ensLiens.size())), lien);
        this.notifierChangement();

        return true;
    }
    public boolean remplacerLien(Lien ancien, Lien nouveau)
    {
        if(ancien == null || nouveau == null) return false;

        int indice = this.ensLiens.indexOf(ancien);

        if(indice == -1) return false;

        this.ensLiens.set(indice, nouveau);
        this.notifierChangement();

        return true;
    }


    public void ajouterObservateur  (PropertyChangeListener ecouteur) { this.pcs.addPropertyChangeListener   (ecouteur) ;}
    public void supprimerObservateur(PropertyChangeListener ecouteur) { this.pcs.removePropertyChangeListener(ecouteur) ;}
    
    public void notifierChangement() { this.pcs.firePropertyChange("majDiagramme", null, this) ;}

    /*------------------*
	 * Methodes Private
	 *-----------------*/


    /**
     *  Méthode permettant de donner des cordonnées aux classe qui n'en ont pas.
     */
    private void positionnerClassesSansCoordonnees()
    {
        if(this.classesAPlacer.isEmpty()) return;

        double aire       = 0;
        int    largeurMax = 0;

        for(Classe classe : this.classesAPlacer)
        {
            if(classe.getLargeur() <= 0) return;

            aire      += (classe.getLargeur() + ESPACE_GRILLE) * (classe.getHauteur() + ESPACE_GRILLE);
            largeurMax = Math.max(largeurMax, classe.getLargeur());
        }

        int largeurLigne = Math.max(largeurMax, (int) (Math.sqrt(aire) * 1.5));
        int xDepart      = MARGE_PLACEMENT;
        int yDepart      = MARGE_PLACEMENT;
        boolean premiere = true;

        for(Classe classe : this.ensClasse)
        {
            if(this.classesAPlacer.contains(classe)) continue;

            if(premiere)
            {
                xDepart  = classe.getX();
                yDepart  = classe.getY() + classe.getHauteur() + ESPACE_GRILLE;
                premiere = false;
            }
            else
            {
                xDepart = Math.min(xDepart, classe.getX());
                yDepart = Math.max(yDepart, classe.getY() + classe.getHauteur() + ESPACE_GRILLE);
            }
        }

        int x            = xDepart;
        int y            = yDepart;
        int hauteurLigne = 0;

        for(Classe classe : this.classesAPlacer)
        {
            if(x > xDepart && x + classe.getLargeur() > xDepart + largeurLigne)
            {
                x            = xDepart;
                y           += hauteurLigne + ESPACE_GRILLE;
                hauteurLigne = 0;
            }

            classe.setX(x);
            classe.setY(y);

            x           += classe.getLargeur() + ESPACE_GRILLE;
            hauteurLigne = Math.max(hauteurLigne, classe.getHauteur());
        }

        this.classesAPlacer.clear();
    }


    /**
     * Methode qui place les classes ailleurs que sur les autres classes (évite le superposition)
     */
    private void    placerAilleurs(Classe classe, int nbPlacees)
    {
        List<Integer> listeX = new ArrayList<Integer>();
        List<Integer> listeY = new ArrayList<Integer>();

        listeX.add(classe.getX());
        listeY.add(classe.getY());

        for(int cpt = 0; cpt < nbPlacees; cpt++)
        {
            Classe autre = this.ensClasse.get(cpt);

            listeX.add(autre.getX() + autre.getLargeur() + ECART_PLACEMENT);
            listeX.add(autre.getX() - classe.getLargeur() - ECART_PLACEMENT);
            listeY.add(autre.getY() + autre.getHauteur() + ECART_PLACEMENT);
            listeY.add(autre.getY() - classe.getHauteur() - ECART_PLACEMENT);
        }

        int meilleurX     = classe.getX();
        int meilleurY     = classe.getY();
        int meilleurEcart = Integer.MAX_VALUE;

        for(int x : listeX)
        {
            for(int y : listeY)
            {
                int ecart = Math.abs(x - classe.getX()) + Math.abs(y - classe.getY());

                if(ecart < meilleurEcart && !this.tropProche(classe, x, y, ECART_PLACEMENT, nbPlacees))
                {
                    meilleurX     = x;
                    meilleurY     = y;
                    meilleurEcart = ecart;
                }
            }
        }

        classe.setX(meilleurX);
        classe.setY(meilleurY);
    }


    /**
     * Méthode qui remplace le Type de la classe
     */
    private String remplacerNomType(String type, String ancienNom, String nouveauNom)
    {
        if(type == null || ancienNom.isEmpty())
            return type;

        String caractereNom = "[\\p{L}\\p{N}_$]";
        String motif        = "(?<!" + caractereNom + ")" + Pattern.quote(ancienNom) + "(?!" + caractereNom + ")";

        return type.replaceAll(motif, Matcher.quoteReplacement(nouveauNom));
    }

}