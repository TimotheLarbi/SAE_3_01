package metier;

public class Methode 
{
    private String   visibiliteMethode ;
    private String   nomMethode ;
    private String[] parametreMethode ;
    private String   retourMethode ;

    private int      nbParametre ;
   
    private boolean  estVisible ;
    private boolean  estStatique;
    private boolean  estAbstraite;

    public Methode( String visibiliteMethode , String nomMethode , String[] parametreMethode , String retourMethode , int nbParametre , boolean estVisible  )
    {
        this(visibiliteMethode, nomMethode, parametreMethode, retourMethode, nbParametre, estVisible, false, false);
    }

    public Methode( String visibiliteMethode , String nomMethode , String[] parametreMethode , String retourMethode , int nbParametre , boolean estVisible, boolean estStatique, boolean estAbstraite )
    {
        this.visibiliteMethode = visibiliteMethode ;
        this.nomMethode        = nomMethode ;
        this.parametreMethode  = parametreMethode ;
        this.retourMethode     = retourMethode ;

        this.nbParametre       = nbParametre ;

        this.estVisible        = estVisible ;
        this.estStatique       = estStatique;
        this.estAbstraite      = estAbstraite;
    }

    public String   getVisibiliteMethode ()        { return this.visibiliteMethode ;}
    public String   getNomString         ()        { return this.nomMethode ;}
    public String[] getParametreMethode  ()        { return this.parametreMethode ;}
    public String   getStringParametre   ( int i ) { return  this.parametreMethode[i] ; }
    public String   getRetourMethode     ()        { return this.retourMethode ;}
    public int      getNbParametre       ()        { return this.nbParametre ;}
    public boolean  estVisible           ()        { return this.estVisible ;}
    public boolean  getEstStatique       ()        { return this.estStatique ;}
    public boolean  getEstAbstraite      ()        { return this.estAbstraite ;}

    public void setvisibiliteMethode (String   visibiliteMethode ) { this.visibiliteMethode = visibiliteMethode ;}
    public void setNomString         (String   nomMethode        ) { this.nomMethode        = nomMethode        ;}
    public void setParametreMethode  (String[] parametreMethode  ) { this.parametreMethode  = parametreMethode  ;}
    public void setRetourMethode     (String   retourMethode     ) { this.retourMethode     = retourMethode     ;}
    public void setNbParametre       (int      nbParametre       ) { this.nbParametre       = nbParametre       ;}
    public void setEstVisible        (boolean  estVisible        ) { this.estVisible        = estVisible        ;}
    public void setEstStatique       (boolean  estStatique        ) { this.estStatique       = estStatique ;}
    public void setEstAbstraite      (boolean  estAbstraite       ) { this.estAbstraite      = estAbstraite ;}

    public void ajoutParametreMethode ( String parametre) { this.parametreMethode[this.nbParametre ++] = parametre ;}
}
