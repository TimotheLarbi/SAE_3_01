package SAE_3_01.metier;

import java.util.ArrayList;
import java.util.List;

public class Chemin
{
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

    public void calculer(List<Classe> classes, List<Chemin> cheminsDejaCalcules)
    {
        Classe source = this.lien.source();
        Classe cible  = this.lien.cible();

        this.points.clear();

        int ecartH = Math.max(cible.getX() - (source.getX() + source.getLargeur()), source.getX() - (cible.getX() + cible.getLargeur()));
        int ecartV = Math.max(cible.getY() - (source.getY() + source.getHauteur()), source.getY() - (cible.getY() + cible.getHauteur()));

        if(ecartH > 0 && ecartH >= ecartV)
            routeHorizontale(source, cible);
        else if(ecartV > 0)
            routeVerticale(source, cible);
        else
            routeDirecte(source, cible);
    }

    private void routeHorizontale(Classe source, Classe cible)
    {
        
    }

    private void routeVerticale(Classe source, Classe cible)
    {
        
    }

    private void routeDirecte(Classe source, Classe cible)
    {
        
    }
}