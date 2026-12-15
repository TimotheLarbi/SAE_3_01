package metier;

import java.util.ArrayList;
import java.util.List;

public class Chemin
{
    private static final int MARGE          = 10;
    private static final int PAS            = 10;
    private static final int ESPACE         = 30;
    private static final int BOUCLE         = 20;
    private static final int ECART          = 10;
    private static final int SEPARATION_MIN = 6;

    private Lien        lien;
    private List<Point> points;

    public Chemin(Lien lien)
    {
        this.lien = lien;
        this.points = new ArrayList<Point>();
    }

    public Lien  getLien   ()           { return this.lien;               }
    public Point getPoint  (int indice) { return this.points.get(indice); }
    public int   getNbPoint()           { return this.points.size();      }

    public void ajouterPoint(Point point)
    {
        this.points.add(point);
    }

    /**
     * Calcule les points du chemin entre la source et la cible du lien.
     * Les parametres serviront aux etapes suivantes (evitement).
     */
    public void calculer(List<Classe> classes, List<Chemin> cheminsDejaCalcules)
    {
        Classe source = this.lien.source();
        Classe cible  = this.lien.cible();

        // ecart vertical et horizontal entre les class
        int ecartH = Math.max(cible.getX() - (source.getX() + source.getLargeur()), source.getX() - (cible.getX() + cible.getLargeur()));
        int ecartV = Math.max(cible.getY() - (source.getY() + source.getHauteur()), source.getY() - (cible.getY() + cible.getHauteur()));

        //selectionne le plus grand ecart else les class se chevauchent ou lien sur la même class
        if(source == cible)
        {
            this.routeBoucle(source, cheminsDejaCalcules);
        }
        else if(ecartH <= 0 && ecartV <= 0)
        {
            this.routeDirecte(source, cible);
        }
        else
        {
            boolean horizontalDabord = ecartH >= ecartV;
            boolean autreAxe = (horizontalDabord ? ecartV : ecartH) > 0;

            boolean libre = this.chercherRoute(source, cible, classes, cheminsDejaCalcules, horizontalDabord);

            if(!libre && autreAxe)
                libre = this.chercherRoute(source, cible, classes, cheminsDejaCalcules, !horizontalDabord);

            if(!libre)
                this.choisirMeilleureRoute(source, cible, classes, cheminsDejaCalcules, horizontalDabord, autreAxe, ecartH > 0);
        }
    }


    /**
     *  Méthode permettant de chercher une route entre deux classes.
     * 
     */
    private boolean chercherRoute(Classe source, Classe cible, List<Classe> classes, List<Chemin> chemins, boolean horizontal)
    {
        List<Integer> candidats;

        if(horizontal)
            candidats = this.candidatsHorizontaux(source, cible);
        else
            candidats = this.candidatsVerticaux(source, cible);

        List<Integer> libres = new ArrayList<Integer>();

        for(int position : candidats)
        {
            if(horizontal)
                this.routeHorizontale(source, cible, position, chemins);
            else
                this.routeVerticale(source, cible, position, chemins);

            if(!this.traverseUneClass(this.points, source, cible, classes) && !this.croiseUnChemin(this.points, chemins))
                libres.add(position);
        }

        if(libres.isEmpty())
            return false;

        int position = this.centreDuGroupe(libres);

        if(horizontal)
            this.routeHorizontale(source, cible, position, chemins);
        else
            this.routeVerticale(source, cible, position, chemins);

        return true;
    }

    private int centreDuGroupe(List<Integer> libres)
    {
        int debut = libres.get(0);
        int fin   = libres.get(0);

        while(libres.contains(debut - PAS))
            debut -= PAS;

        while(libres.contains(fin + PAS))
            fin += PAS;

        return debut + (fin - debut) / PAS / 2 * PAS;
    }

    private void choisirMeilleureRoute(Classe source, Classe cible, List<Classe> classes, List<Chemin> chemins, boolean horizontalDabord, boolean autreAxe, boolean contournement)
    {
        List<Point> meilleure = new ArrayList<Point>();
        int         coutMin   = this.essayerAxe(meilleure, Integer.MAX_VALUE, source, cible, classes, chemins, horizontalDabord);

        if(autreAxe)
            coutMin = this.essayerAxe(meilleure, coutMin, source, cible, classes, chemins, !horizontalDabord);

        coutMin = this.essayerAttaches(meilleure, coutMin, source, cible, classes, chemins, horizontalDabord);

        if(autreAxe)
            coutMin = this.essayerAttaches(meilleure, coutMin, source, cible, classes, chemins, !horizontalDabord);

        if(contournement)
        {
            for(int yCouloir : this.couloirs(source, cible, classes))
            {
                this.routeContournement(source, cible, yCouloir, chemins);

                coutMin = this.garderSiMeilleure(meilleure, coutMin, source, cible, classes, chemins);
            }
        }

        this.points.clear();
        this.points.addAll(meilleure);
    }

    private int essayerAttaches(List<Point> meilleure, int coutMin, Classe source, Classe cible, List<Classe> classes, List<Chemin> chemins, boolean horizontal)
    {
        List<Integer> milieux = horizontal ? this.candidatsHorizontaux(source, cible) : this.candidatsVerticaux(source, cible);

        boolean sourceAvant = horizontal ? source.getX() + source.getLargeur() < cible.getX() : source.getY() + source.getHauteur() < cible.getY();

        int fixeDepart  = horizontal ? (sourceAvant ? source.getX() + source.getLargeur() : source.getX()) : (sourceAvant ? source.getY() + source.getHauteur() : source.getY());
        int fixeArrivee = horizontal ? (sourceAvant ? cible.getX() : cible.getX() + cible.getLargeur()) : (sourceAvant ? cible.getY() : cible.getY() + cible.getHauteur());

        List<Integer> departs  = this.positionsAttache(horizontal ? source.getY() : source.getX(), horizontal ? source.getHauteur() : source.getLargeur(), this.attachesUtilisees(source, horizontal, fixeDepart,  chemins));
        List<Integer> arrivees = this.positionsAttache(horizontal ? cible.getY()  : cible.getX(),  horizontal ? cible.getHauteur()  : cible.getLargeur(),  this.attachesUtilisees(cible,  horizontal, fixeArrivee, chemins));

        int meilleurDepart  = departs.get(0);
        int meilleurArrivee = arrivees.get(0);
        int coutAttaches    = Integer.MAX_VALUE;

        for(int depart : departs)
        {
            for(int arrivee : arrivees)
            {
                this.routeEscalier(horizontal, fixeDepart, fixeArrivee, milieux.get(0), depart, arrivee);

                int cout = this.cout(this.points, source, cible, classes, chemins);

                if(cout < coutAttaches)
                {
                    coutAttaches    = cout;
                    meilleurDepart  = depart;
                    meilleurArrivee = arrivee;
                }
            }
        }

        if(coutAttaches >= coutMin)
            return coutMin;

        List<Integer> meilleurs = new ArrayList<Integer>();
        int           coutAxe   = Integer.MAX_VALUE;

        for(int milieu : milieux)
        {
            this.routeEscalier(horizontal, fixeDepart, fixeArrivee, milieu, meilleurDepart, meilleurArrivee);

            int cout = this.cout(this.points, source, cible, classes, chemins);

            if(cout < coutAxe)
            {
                coutAxe = cout;
                meilleurs.clear();
            }

            if(cout == coutAxe)
                meilleurs.add(milieu);
        }

        this.routeEscalier(horizontal, fixeDepart, fixeArrivee, this.centreDuGroupe(meilleurs), meilleurDepart, meilleurArrivee);

        meilleure.clear();
        meilleure.addAll(this.points);

        return coutAxe;
    }

    private void routeEscalier(boolean horizontal, int fixeDepart, int fixeArrivee, int milieu, int depart, int arrivee)
    {
        this.points.clear();

        if(horizontal)
        {
            ajouterPoint(new Point(fixeDepart,  depart ));
            ajouterPoint(new Point(milieu,      depart ));
            ajouterPoint(new Point(milieu,      arrivee));
            ajouterPoint(new Point(fixeArrivee, arrivee));
        }
        else
        {
            ajouterPoint(new Point(depart,  fixeDepart ));
            ajouterPoint(new Point(depart,  milieu     ));
            ajouterPoint(new Point(arrivee, milieu     ));
            ajouterPoint(new Point(arrivee, fixeArrivee));
        }
    }

    private List<Integer> positionsAttache(int debut, int longueur, List<Integer> utilisees)
    {
        int marge  = Math.min(MARGE, longueur / 2);
        int milieu = debut + longueur / 2;
        int min    = debut + marge;
        int max    = debut + longueur - marge;
        int pas    = Math.max(PAS, longueur / 10);

        List<Integer> positions = new ArrayList<Integer>();

        for(int decalage = 0; milieu - decalage >= min || milieu + decalage <= max; decalage += pas)
        {
            if(milieu + decalage <= max && this.positionLibre(milieu + decalage, 2 * SEPARATION_MIN, utilisees))
                positions.add(milieu + decalage);

            if(decalage > 0 && milieu - decalage >= min && this.positionLibre(milieu - decalage, 2 * SEPARATION_MIN, utilisees))
                positions.add(milieu - decalage);
        }

        if(positions.isEmpty())
            positions.add(this.positionAttache(debut, longueur, utilisees));

        return positions;
    }

    private int essayerAxe(List<Point> meilleure, int coutMin, Classe source, Classe cible, List<Classe> classes, List<Chemin> chemins, boolean horizontal)
    {
        List<Integer> candidats;

        if(horizontal)
            candidats = this.candidatsHorizontaux(source, cible);
        else
            candidats = this.candidatsVerticaux(source, cible);

        List<Integer> meilleurs = new ArrayList<Integer>();
        int           coutAxe   = Integer.MAX_VALUE;

        for(int position : candidats)
        {
            if(horizontal)
                this.routeHorizontale(source, cible, position, chemins);
            else
                this.routeVerticale(source, cible, position, chemins);

            int cout = this.cout(this.points, source, cible, classes, chemins);

            if(cout < coutAxe)
            {
                coutAxe = cout;
                meilleurs.clear();
            }

            if(cout == coutAxe)
                meilleurs.add(position);
        }

        if(coutAxe >= coutMin)
            return coutMin;

        int position = this.centreDuGroupe(meilleurs);

        if(horizontal)
            this.routeHorizontale(source, cible, position, chemins);
        else
            this.routeVerticale(source, cible, position, chemins);

        meilleure.clear();
        meilleure.addAll(this.points);

        return coutAxe;
    }

    private int garderSiMeilleure(List<Point> meilleure, int coutMin, Classe source, Classe cible, List<Classe> classes, List<Chemin> chemins)
    {
        int cout = this.cout(this.points, source, cible, classes, chemins);

        if(cout >= coutMin)
            return coutMin;

        meilleure.clear();
        meilleure.addAll(this.points);

        return cout;
    }

        private int cout(List<Point> trace, Classe source, Classe cible, List<Classe> classes, List<Chemin> chemins)
    {
        int cout = 0;

        for(int cpt = 1; cpt < trace.size(); cpt++)
        {
            Point a = trace.get(cpt - 1);
            Point b = trace.get(cpt);

            cout += (Math.abs(b.x() - a.x()) + Math.abs(b.y() - a.y())) / 20;

            for(Classe classe : classes)
            {
                if(classe != source && classe != cible && segmentCoupe(a, b, classe))
                    cout += 10000;
                else if(classe != source && classe != cible && segmentProche(a, b, classe))
                    cout += 30;
            }

            for(Chemin chemin : chemins)
            {
                for(int cpt2 = 1; cpt2 < chemin.getNbPoint(); cpt2++)
                {
                    Point c = chemin.getPoint(cpt2 - 1);
                    Point d = chemin.getPoint(cpt2);

                    if(segmentsSeCoupent(a, b, c, d, 0))
                        cout += 100;
                    else if(segmentsSeCoupent(a, b, c, d, ECART))
                        cout += 300;
                }
            }
        }
        return cout;
    }

    private List<Integer> couloirs(Classe source, Classe cible, List<Classe> classes)
    {
        boolean sourceAGauche = source.getX() + source.getLargeur() < cible.getX();

        int xDepart  = sourceAGauche ? source.getX() + source.getLargeur() : source.getX();
        int xArrivee = sourceAGauche ? cible.getX() : cible.getX() + cible.getLargeur();

        int xMin = Math.min(xDepart, xArrivee);
        int xMax = Math.max(xDepart, xArrivee);

        List<Integer> couloirs = new ArrayList<Integer>();

        for(Classe classe : classes)
        {
            boolean dansLeCouloir = classe.getX() < xMax && classe.getX() + classe.getLargeur() > xMin;

            if(classe != source && classe != cible && dansLeCouloir)
            {
                couloirs.add(classe.getY() - 2 * MARGE);
                couloirs.add(classe.getY() + classe.getHauteur() + 2 * MARGE);
            }
        }
        return couloirs;
    }

    private List<Integer> candidatsHorizontaux(Classe source, Classe cible)
    {
        boolean sourceAGauche = source.getX() + source.getLargeur() < cible.getX();

        int xDepart  = sourceAGauche ? source.getX() + source.getLargeur() : source.getX();
        int xArrivee = sourceAGauche ? cible.getX() : cible.getX() + cible.getLargeur();

        int xMilieu = (xDepart + xArrivee) / 2;

        int xMin = Math.min(xDepart, xArrivee) + MARGE;
        int xMax = Math.max(xDepart, xArrivee) - MARGE;

        List<Integer> candidats = new ArrayList<Integer>();

        for(int decalage = 0; xMilieu - decalage >= xMin || xMilieu + decalage <= xMax; decalage += PAS)
        {
            if(xMilieu + decalage <= xMax)
            {
                candidats.add(xMilieu + decalage);
            }

            if(decalage > 0 && xMilieu - decalage >= xMin)
            {
                candidats.add(xMilieu - decalage);
            }
        }

        if(candidats.isEmpty())
        {
            candidats.add(xMilieu);
        }

        return candidats;
    }

    private List<Integer> candidatsVerticaux(Classe source, Classe cible)
    {
        boolean sourceEnHaut = source.getY() + source.getHauteur() < cible.getY();

        int yDepart  = sourceEnHaut ? source.getY() + source.getHauteur() : source.getY();
        int yArrivee = sourceEnHaut ? cible.getY() : cible.getY() + cible.getHauteur();

        int yMilieu = (yDepart + yArrivee) / 2;

        int yMin = Math.min(yDepart, yArrivee) + MARGE;
        int yMax = Math.max(yDepart, yArrivee) - MARGE;

        List<Integer> candidats = new ArrayList<Integer>();

        for(int decalage = 0; yMilieu - decalage >= yMin || yMilieu + decalage <= yMax; decalage += PAS)
        {
            if(yMilieu + decalage <= yMax)
            {
                candidats.add(yMilieu + decalage);
            }

            if(decalage > 0 && yMilieu - decalage >= yMin)
            {
                candidats.add(yMilieu - decalage);
            }
        }

        if(candidats.isEmpty())
        {
            candidats.add(yMilieu);
        }

        return candidats;
    }

    /**
     * Escalier horizontal, vertical, horizontal.
     */
    private void routeHorizontale(Classe source, Classe cible, int xMilieu, List<Chemin> chemins)
    {
        this.points.clear();

        boolean sourceAGauche = source.getX() + source.getLargeur() < cible.getX();

        int xDepart  = sourceAGauche ? source.getX() + source.getLargeur() : source.getX();
        int xArrivee = sourceAGauche ? cible.getX() : cible.getX() + cible.getLargeur();

        int yDepart  = this.positionAttache(source.getY(), source.getHauteur(), this.attachesUtilisees(source, true, xDepart,  chemins));
        int yArrivee = this.positionAttache(cible.getY(),  cible.getHauteur(),  this.attachesUtilisees(cible,  true, xArrivee, chemins));

        ajouterPoint(new Point(xDepart,  yDepart ));
        ajouterPoint(new Point(xMilieu,  yDepart ));
        ajouterPoint(new Point(xMilieu,  yArrivee));
        ajouterPoint(new Point(xArrivee, yArrivee));

    }

    /**
     * Escalier vertical, horizontal, vertical.
     */
    private void routeVerticale(Classe source, Classe cible, int yMilieu, List<Chemin> chemins)
    {
        this.points.clear();

        boolean sourceEnHaut = source.getY() + source.getHauteur() < cible.getY();

        int yDepart  = sourceEnHaut ? source.getY() + source.getHauteur() : source.getY();
        int yArrivee = sourceEnHaut ? cible.getY() : cible.getY() + cible.getHauteur();

        int xDepart  = this.positionAttache(source.getX(), source.getLargeur(), this.attachesUtilisees(source, false, yDepart,  chemins));
        int xArrivee = this.positionAttache(cible.getX(),  cible.getLargeur(),  this.attachesUtilisees(cible,  false, yArrivee, chemins));

        ajouterPoint(new Point(xDepart,  yDepart ));
        ajouterPoint(new Point(xDepart,  yMilieu ));
        ajouterPoint(new Point(xArrivee, yMilieu ));
        ajouterPoint(new Point(xArrivee, yArrivee));
    }

    private void routeContournement(Classe source, Classe cible, int yCouloir, List<Chemin> chemins)
    {
        this.points.clear();

        boolean sourceAGauche = source.getX() + source.getLargeur() < cible.getX();

        int xDepart  = sourceAGauche ? source.getX() + source.getLargeur() : source.getX();
        int xArrivee = sourceAGauche ? cible.getX() : cible.getX() + cible.getLargeur();
        int saillie  = sourceAGauche ? 2 * MARGE : -2 * MARGE;

        int yDepart  = this.positionAttache(source.getY(), source.getHauteur(), this.attachesUtilisees(source, true, xDepart,  chemins));
        int yArrivee = this.positionAttache(cible.getY(),  cible.getHauteur(),  this.attachesUtilisees(cible,  true, xArrivee, chemins));

        ajouterPoint(new Point(xDepart,            yDepart ));
        ajouterPoint(new Point(xDepart + saillie,  yDepart ));
        ajouterPoint(new Point(xDepart + saillie,  yCouloir));
        ajouterPoint(new Point(xArrivee - saillie, yCouloir));
        ajouterPoint(new Point(xArrivee - saillie, yArrivee));
        ajouterPoint(new Point(xArrivee,           yArrivee));
    }


    /**
     * Ligne provisoire entre les centres des deux classes.
     */
    private void routeDirecte(Classe source, Classe cible)
    {
        this.points.clear();

        ajouterPoint(new Point(source.getX() + source.getLargeur() / 2, source.getY() + source.getHauteur() / 2));
        ajouterPoint(new Point(cible.getX()  + cible.getLargeur()  / 2, cible.getY()  + cible.getHauteur()  / 2));
    }

    private void routeBoucle(Classe classe, List<Chemin> chemins)
    {
        this.points.clear();

        int nbBoucles = 0;

        for(Chemin chemin : chemins)
            if(chemin.getLien().source() == classe && chemin.getLien().cible() == classe)
                nbBoucles++;

        int xDroite = classe.getX() + classe.getLargeur();
        int yHaut   = classe.getY();

        List<Integer> utiliseesHaut   = this.attachesUtilisees(classe, false, yHaut,   chemins);
        List<Integer> utiliseesDroite = this.attachesUtilisees(classe, true,  xDroite, chemins);

        int taille    = BOUCLE * (nbBoucles + 1);
        int tailleMax = Math.min(classe.getLargeur(), classe.getHauteur()) - MARGE;

        for(int essai = taille; essai < tailleMax; essai += PAS)
        {
            if(this.positionLibre(xDroite - essai, 2 * SEPARATION_MIN, utiliseesHaut) && this.positionLibre(yHaut + essai, 2 * SEPARATION_MIN, utiliseesDroite))
            {
                taille = essai;
                break;
            }
        }

        ajouterPoint(new Point(xDroite - taille, yHaut         ));
        ajouterPoint(new Point(xDroite - taille, yHaut - taille));
        ajouterPoint(new Point(xDroite + taille, yHaut - taille));
        ajouterPoint(new Point(xDroite + taille, yHaut + taille));
        ajouterPoint(new Point(xDroite,          yHaut + taille));
    }

    private List<Integer> attachesUtilisees(Classe classe, boolean comparerX, int valeur, List<Chemin> chemins)
    {
        List<Integer> utilisees = new ArrayList<Integer>();

        for(Chemin chemin : chemins)
        {
            Point premier = chemin.getPoint(0);
            Point dernier = chemin.getPoint(chemin.getNbPoint() - 1);

            if(chemin.getLien().source() == chemin.getLien().cible())
            {
                if(chemin.getLien().source() == classe)
                    this.ajouterZoneBoucle(utilisees, premier, dernier, comparerX, valeur);
            }
            else
            {
                if(chemin.getLien().source() == classe && (comparerX ? premier.x() : premier.y()) == valeur)
                    utilisees.add(comparerX ? premier.y() : premier.x());

                if(chemin.getLien().cible() == classe && (comparerX ? dernier.x() : dernier.y()) == valeur)
                    utilisees.add(comparerX ? dernier.y() : dernier.x());
            }
        }
        return utilisees;
    }

    private void ajouterZoneBoucle(List<Integer> utilisees, Point premier, Point dernier, boolean comparerX, int valeur)
    {
        if((comparerX ? dernier.x() : premier.y()) != valeur)
            return;

        int debut = comparerX ? premier.y() : premier.x();
        int fin   = comparerX ? dernier.y() : dernier.x();

        for(int position = debut; position <= fin; position += SEPARATION_MIN)
            utilisees.add(position);

        utilisees.add(fin);
    }

    private int positionAttache(int debut, int longueur, List<Integer> utilisees)
    {
        int marge  = Math.min(MARGE, longueur / 2);
        int milieu = debut + longueur / 2;
        int min    = debut + marge;
        int max    = debut + longueur - marge;

        for(int separation = ESPACE; separation >= SEPARATION_MIN; separation -= SEPARATION_MIN)
        {
            for(int decalage = 0; milieu - decalage >= min || milieu + decalage <= max; decalage++)
            {
                if(milieu + decalage <= max && this.positionLibre(milieu + decalage, separation, utilisees))
                    return milieu + decalage;

                if(milieu - decalage >= min && this.positionLibre(milieu - decalage, separation, utilisees))
                    return milieu - decalage;
            }
        }
        return milieu;
    }

    private boolean positionLibre(int position, int separation, List<Integer> utilisees)
    {
        for(int utilisee : utilisees)
            if(Math.abs(position - utilisee) < separation)
                return false;

        return true;
    }

    private boolean traverseUneClass(List<Point> trace, Classe source, Classe cible, List<Classe> classes)
    {
        for(int cpt = 1; cpt < trace.size(); cpt++)
        {
            for(Classe classe : classes)
            {
                if(classe != source && classe != cible && segmentCoupe(trace.get(cpt-1), trace.get(cpt), classe))
                    return true;
            }
        }
        return false;
    }

    private boolean croiseUnChemin(List<Point> trace, List<Chemin> chemins)
    {
        for(int cpt = 1; cpt < trace.size(); cpt++)
        {
            for(Chemin chemin : chemins)
            {
                for(int cpt2 = 1; cpt2 < chemin.getNbPoint(); cpt2++)
                {
                    if(segmentsSeCoupent(trace.get(cpt-1), trace.get(cpt), chemin.getPoint(cpt2-1), chemin.getPoint(cpt2), ECART))
                        return true;
                }
            }
        }
        return false;
    }

    private boolean segmentsSeCoupent(Point a, Point b, Point c, Point d, int ecart)
    {
        int xMin1 = Math.min(a.x(), b.x());
        int xMax1 = Math.max(a.x(), b.x());
        int yMin1 = Math.min(a.y(), b.y());
        int yMax1 = Math.max(a.y(), b.y());

        int xMin2 = Math.min(c.x(), d.x());
        int xMax2 = Math.max(c.x(), d.x());
        int yMin2 = Math.min(c.y(), d.y());
        int yMax2 = Math.max(c.y(), d.y());

        int ecartX = ecart;
        int ecartY = ecart;

        if(ecart > 0 && yMin1 == yMax1 && yMin2 == yMax2) ecartX = 3 * ecart;
        if(ecart > 0 && xMin1 == xMax1 && xMin2 == xMax2) ecartY = 3 * ecart;

        return xMax1 + ecartX > xMin2 && xMin1 - ecartX < xMax2 && yMax1 + ecartY > yMin2 && yMin1 - ecartY < yMax2;
    }

    private boolean segmentProche(Point a, Point b, Classe classe)
    {
        int gauche = classe.getX() - 2 * MARGE;
        int droite = classe.getX() + classe.getLargeur() + 2 * MARGE;
        int haut   = classe.getY() - 2 * MARGE;
        int bas    = classe.getY() + classe.getHauteur() + 2 * MARGE;

        int xMin = Math.min(a.x(), b.x());
        int xMax = Math.max(a.x(), b.x());
        int yMin = Math.min(a.y(), b.y());
        int yMax = Math.max(a.y(), b.y());

        return xMax > gauche && xMin < droite && yMax > haut && yMin < bas;
    }

    private boolean segmentCoupe(Point a, Point b, Classe classe)
    {

        int gauche = classe.getX() - MARGE;
        int droite = classe.getX() + classe.getLargeur() + MARGE;
        int haut   = classe.getY() - MARGE;
        int bas    = classe.getY() + classe.getHauteur() + MARGE;

        int xMin = Math.min(a.x(), b.x());
        int xMax = Math.max(a.x(), b.x());
        int yMin = Math.min(a.y(), b.y());
        int yMax = Math.max(a.y(), b.y());

        return xMax > gauche && xMin < droite && yMax > haut && yMin < bas;
    }

}