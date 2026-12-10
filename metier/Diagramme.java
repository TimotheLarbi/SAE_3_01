package metier;

import java.util.List;
import java.util.ArrayList;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class Diagramme 
{
    private static final int ECART_MIN = 20;
    private static final int ECART_PLACEMENT = 40;

    private String                nom;
    private List<Classe>          ensClasse;
    private List<Lien>            ensLiens;
    private List<Chemin>          ensChemins;
    private PropertyChangeSupport pcs;

    public Diagramme(String nom)
    {
        this.nom        = nom;
        this.ensClasse  = new ArrayList<Classe>();
        this.ensLiens   = new ArrayList<Lien>();
        this.ensChemins = new ArrayList<Chemin>();
        this.pcs        = new PropertyChangeSupport(this);
    }

    public String       getNom()           { return this.nom;             }
    public List<Classe> getEnsClasse()     { return this.ensClasse;       }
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
                    lien.cible() == classeSupprimee ||
                    lien.classeAssociation() == classeSupprimee
                );
                this.recalculerChemins();
                return;
            }
        }
    }
    public boolean supprimerLien(Lien l)
	{
		if (l == null)
			return false;

		boolean supprime = this.ensLiens.remove(l);
		if (supprime)
		{
			this.recalculerChemins();
			this.notifierChangement();
		}
		return supprime;
	}

    public boolean deplacerClass(Classe classe, int x, int y)
    {
        if(classe == null || !this.ensClasse.contains(classe)) return false;
        if(this.tropProche(classe, x, y))                      return false;

        classe.setX(x);
        classe.setY(y);

        return true;
    }

    public boolean tropProche(Classe classe, int x, int y)
    {
        return this.tropProche(classe, x, y, ECART_MIN, this.ensClasse.size());
    }

    private boolean tropProche(Classe classe, int x, int y, int ecartMin, int nbClasses)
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

    private void ecarterClasses()
    {
        for(int cpt = 1; cpt < this.ensClasse.size(); cpt++)
        {
            Classe classe = this.ensClasse.get(cpt);

            if(classe.getLargeur() > 0 && this.tropProche(classe, classe.getX(), classe.getY(), ECART_MIN, cpt))
                this.placerAilleurs(classe, cpt);
        }
    }

    private void placerAilleurs(Classe classe, int nbPlacees)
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

    public void renommerClasse(Classe classe, String nouveauNom)
    {
        String ancienNom = classe.getNom();

        classe.setNom(nouveauNom);

        for(Classe c : this.ensClasse)
        {
            for(Attribut attribut : c.getEnsAttribut())
                attribut.setRetourAttribut(this.remplacerNomType(attribut.getRetourAttribut(), ancienNom, nouveauNom));

            for(Methode methode : c.getEnsMethode())
            {
                String[] parametres = methode.getParametreMethode();

                methode.setRetourMethode(this.remplacerNomType(methode.getRetourMethode(), ancienNom, nouveauNom));

                for(int cpt = 0; parametres != null && cpt < parametres.length; cpt++)
                {
                    int separateur = parametres[cpt].indexOf(" : ");

                    if(separateur != -1)
                        parametres[cpt] = parametres[cpt].substring(0, separateur + 3) + this.remplacerNomType(parametres[cpt].substring(separateur + 3), ancienNom, nouveauNom);
                }
            }
        }

        this.notifierChangement();
    }

    private String remplacerNomType(String type, String ancienNom, String nouveauNom)
    {
        if(type == null || ancienNom.isEmpty())
            return type;

        String caractereNom = "[\\p{L}\\p{N}_$]";
        String motif        = "(?<!" + caractereNom + ")" + Pattern.quote(ancienNom) + "(?!" + caractereNom + ")";

        return type.replaceAll(motif, Matcher.quoteReplacement(nouveauNom));
    }
}