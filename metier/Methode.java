package metier;
import java.util.ArrayList ;

public class Methode 
{
    private String   visibiliteMethode ;
    private String   nomMethode ;
    private ArrayList<String> parametreMethode ;
    private String   retourMethode ;

    private int      nbParametre ;
   
    private boolean  estVisible ;
    private boolean  estStatique;
    private boolean  estAbstraite;
    private boolean  estGele;
    private boolean  estFeuille;

    public Methode( String visibiliteMethode , String nomMethode , String[] parametreMethode , String retourMethode , int nbParametre , boolean estVisible  )
    {
        this(visibiliteMethode, nomMethode, parametreMethode, retourMethode, nbParametre, estVisible, false, false);
    }

    public Methode( String visibiliteMethode , String nomMethode , String[] parametreMethode , String retourMethode , int nbParametre , boolean estVisible, boolean estStatique, boolean estAbstraite )
    {
        this.visibiliteMethode = visibiliteMethode ;
        this.nomMethode        = nomMethode ;
        this.parametreMethode  = new ArrayList<>() ;
        this.retourMethode     = retourMethode ;

        this.estVisible        = estVisible ;
        this.estStatique       = estStatique;
        this.estAbstraite      = estAbstraite;
    }

    /*-------------------------------------------------------------------------------*/
    /*------------------------------------Getters------------------------------------*/
    /*-------------------------------------------------------------------------------*/
    

    public String            getVisibiliteMethode ()        { return this.visibiliteMethode ;}
    public String            getNomString         ()        { return this.nomMethode ;}
    public ArrayList<String> getParametreMethode  ()        { return this.parametreMethode ;}
    public String            getStringParametre   ( int i ) { return  this.parametreMethode.get(i) ; }
    public String            getRetourMethode     ()        { return this.retourMethode ;}
    public int               getNbParametre       ()        { return this.parametreMethode.size() ;}
    public boolean           estVisible           ()        { return this.estVisible ;}
    public boolean           getEstStatique       ()        { return this.estStatique ;}
    public boolean           getEstAbstraite      ()        { return this.estAbstraite ;}
    public boolean           getEstGele           ()        { return this.estGele ;}
    public boolean           getEstFeuille        ()        { return this.estFeuille ;}


    /*-------------------------------------------------------------------------------*/
    /*------------------------------------Setters------------------------------------*/
    /*-------------------------------------------------------------------------------*/
    
    public void setvisibiliteMethode (String            visibiliteMethode  ) { this.visibiliteMethode = visibiliteMethode ;}
    public void setNomString         (String            nomMethode         ) { this.nomMethode        = nomMethode        ;}
    public void setParametreMethode  (ArrayList<String> parametreMethode   ) { this.parametreMethode  = parametreMethode  ;}
    public void setRetourMethode     (String            retourMethode      ) { this.retourMethode     = retourMethode     ;}
    public void setNbParametre       (int               nbParametre        ) { this.nbParametre       = nbParametre       ;}
    public void setEstVisible        (boolean           estVisible         ) { this.estVisible        = estVisible        ;}
    public void setEstStatique       (boolean           estStatique        ) { this.estStatique       = estStatique       ;}
    public void setEstAbstraite      (boolean           estAbstraite       ) { this.estAbstraite      = estAbstraite      ;}
    public void setEstGele           (boolean           estGele            ) { this.estGele           = estGele           ;}
    public void setEstFeuille        (boolean           estFeuille         ) { this.estFeuille        = estFeuille        ;}

    public void ajoutParametreMethode     ( String parametre) { this.parametreMethode.add   (parametre);}
    public void supprimerParametreMethode ( String parametre) { this.parametreMethode.remove(parametre);}
    public void supprimerParametreMethode (int indice)
    {
        if (indice < 0 || indice >= this.parametreMethode.size())
            return;

        this.parametreMethode.remove(indice);
        this.nbParametre = this.parametreMethode.size();
    }

}
