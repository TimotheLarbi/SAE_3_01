package metier;

import java.util.List;
import java.util.ArrayList;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;


public class Diagramme 
{
    private String                nom;
    private List<Class>           ensClass;
    private List<Lien>            ensLiens;
    private PropertyChangeSupport pcs;

    public Diagramme(String nom)
    {
        this.nom      = nom;
        this.ensClass = new ArrayList<Class>();
        this.ensLiens = new ArrayList<Lien>();
        this.pcs      = new PropertyChangeSupport(this);
    }

    public String      getNom()         { return this.nom;              }
    public List<Class> getEnsClass()    { return this.ensClass;         }
    public List<Lien>  getEnsLiens()    { return this.ensLiens;         }
    public Class       getClasse(int id) { return this.ensClass.get(id); }
    
    public Class       getClasseParId(String id)
    {
        for(Class c : this.ensClass)
            if(c.getId().equals(id))
                return c;

        return null;
    }

    public boolean ajouterClasse(Class classe)
    {
        if(classe == null) return false;

        for(Class c : this.ensClass)
            if(c.getNom().equals(classe.getNom()))
                return false;

        this.ensClass.add(classe);
        this.notifierChangement();
        return true;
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