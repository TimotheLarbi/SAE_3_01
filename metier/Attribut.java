package SAE_3_01.metier;

public class Attribut 
{
    private String   visibiliteAttribut ;
    private String   retourAttribut ;
    private String   nomAttribut ;

    private boolean  estStatique ;
    private boolean  estVisible ;
    private boolean  estFinal ;

    public Attribut ( String visibiliteAttribut , String retourAttribut , String nomAttribut , boolean estStatique , boolean estVisible , boolean estFinal )
    {
        this.visibiliteAttribut = visibiliteAttribut ;
        this.retourAttribut     = retourAttribut     ;
        this.nomAttribut        = nomAttribut        ;
        this.estStatique        = estStatique        ;
        this.estVisible         = estVisible         ;
        this.estFinal           = estFinal           ;
    }

    public String  getVisibiliteAttribut () { return this.visibiliteAttribut ;}
    public String  getRetourAttribut     () { return this.retourAttribut     ;}
    public String  getNomAttribut        () { return this.nomAttribut        ;}
    public boolean getEstStatique        () { return this.estStatique        ;}
    public boolean getEstVisible         () { return this.estVisible         ;}
    public boolean getEstFinal           () { return this.estFinal           ;}

    public void setVisibiliteAttribut    (String  visibiliteAttribut) { this.visibiliteAttribut = visibiliteAttribut ;}
    public void setRetourAttribut        (String  retourAttribut    ) { this.retourAttribut     = retourAttribut     ;}
    public void setNomAttribut           (String  nomAttribut       ) { this.nomAttribut        = nomAttribut        ;}
    public void setEstStatique           (boolean estStatique       ) { this.estStatique        = estStatique        ;}
    public void setEstVisible            (boolean estVisible        ) { this.estVisible         = estVisible         ;}
    public void setEstFinal              (boolean estFinal          ) { this.estFinal           = estFinal           ;}
    
}
