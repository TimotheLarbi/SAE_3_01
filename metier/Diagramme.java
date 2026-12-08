package metier;

import java.util.List;
import java.util.ArrayList;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;


public class Diagramme 
{
    private static final int ECART_MIN = 20;

    private String                nom;
    private List<Classe>           ensClasse;
    private List<Lien>            ensLiens;
    private List<Chemin>          ensChemins;
    private PropertyChangeSupport pcs;

    public Diagramme(String nom)
    {
        this.nom        = nom;
        this.ensClasse   = new ArrayList<Classe>();
        this.ensLiens   = new ArrayList<Lien>();
        this.ensChemins = new ArrayList<Chemin>();
        this.pcs        = new PropertyChangeSupport(this);
    }

    public String       getNom()           { return this.nom;             }
    public List<Classe> getensClasse()      { return this.ensClasse;        }
    public List<Lien>   getEnsLiens()      { return this.ensLiens;        }
    public List<Chemin> getEnsChemins()    { return this.ensChemins;      }
    public Classe       getClasse(int id)  { return this.ensClasse.get(id);}
    
    public Classe       getClasseParId(String id)
    {
        for(Classe c : this.ensClasse)
            if(c.getId().equals(id))
                return c;

        return null;
    }

    public Chemin getChemin(Lien lien)
    {
        for(Chemin c : this.ensChemins)
            if(c.getLien().equals(lien))
                return c;

        return null;
    }

    public boolean ajouterClasse(Classe classe)
    {
        if(classe == null) return false;

        for(Classe c : this.ensClasse)
            if(c.getNom().equals(classe.getNom()))
                return false;

        this.ensClasse.add(classe);
        this.notifierChangement();
        return true;
    }

    public void supprimerClasse(Classe classe)
    {
        for(Classe c : this.ensClasse)
            if(c.getNom().equals(classe.getNom()))
                 this.ensClasse.remove(classe);
                
        this.notifierChangement();
    }

    public boolean deplacerClass(Classe classe, int x, int y)
    {
        if(classe == null || !this.ensClasse.contains(classe)) return false;
        if(this.tropProche(classe, x, y))                      return false;

        classe.setX(x);
        classe.setY(y);

        this.recalculerChemins();

        return true;
    }

    public boolean tropProche(Classe classe, int x, int y)
    {
        for(Classe autre : this.ensClasse)
        {
            if(autre != classe)
            {
                int ecartH = Math.max(autre.getX() - (x + classe.getLargeur()), x - (autre.getX() + autre.getLargeur()));
                int ecartV = Math.max(autre.getY() - (y + classe.getHauteur()), y - (autre.getY() + autre.getHauteur()));

                if(ecartH < ECART_MIN && ecartV < ECART_MIN) return true;
            }
        }
        return false;
    }

    public boolean ajouterLien(Lien lien)
    {
        if(lien == null || this.ensLiens.contains(lien)) return false;

        this.ensLiens.add(lien);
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

    public void recalculerChemins()
    {
        List<Chemin> nouveauxChemins = new ArrayList<Chemin>();

        for(Lien lien : this.ensLiens)
        {
            Chemin chemin = new Chemin(lien);

            chemin.calculer(this.ensClasse, nouveauxChemins);
            nouveauxChemins.add(chemin);
        }

        this.ensChemins = nouveauxChemins;
        this.notifierChangement();
    }

    public void ajouterObservateur(PropertyChangeListener ecouteur)
    {
        this.pcs.addPropertyChangeListener(ecouteur);
    }

    public void supprimerObservateur(PropertyChangeListener ecouteur)
    {
        this.pcs.removePropertyChangeListener(ecouteur);
    }

    public void notifierChangement()
    {
        this.pcs.firePropertyChange("majDiagramme", null, this);
    }
}