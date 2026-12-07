package metier;

import java.util.List;
import java.util.ArrayList;


public class Diagramme 
{
    private String      nom;
    private List<Class> ensClass;
    private List<Lien>  ensLiens;

    public Diagramme(String nom)
    {
        this.nom      = nom;
        this.ensClass = new ArrayList<Class>();
        this.ensLiens = new ArrayList<Lien>();
    }

    public String      getNom()        { return this.nom;      }
    public List<Class> getEnsClasses() { return this.ensClass; }
    public List<Lien>  getEnsLiens()   { return this.ensLiens; }
    
}
