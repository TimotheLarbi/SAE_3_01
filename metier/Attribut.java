package metier;

/**
 * Permet de créer les différents attributs du diagramme
 * et de connaître leurs propriétés.
 */

public class Attribut 
{
    private String   visibiliteAttribut ;
    private String   retourAttribut     ;
    private String   nomAttribut        ;

    private boolean  statique  ;
    private boolean  visible   ;
    private boolean  finale    ;

    /**
 	 * Permet de créer les différente Attribut du diagramme
     * et de connaitre leur propriete.
 	 */

    public Attribut ( String visibiliteAttribut , String retourAttribut , String nomAttribut , boolean statique , boolean visible , boolean finale )
    {
        this.visibiliteAttribut = visibiliteAttribut ;
        this.retourAttribut     = retourAttribut     ;
        this.nomAttribut        = nomAttribut        ;

        this.statique           = statique           ;
        this.visible            = visible            ;
        this.finale             = finale             ;
    }

    /*------------------*
	 *  Guetters
	 *-----------------*/

    public String  getVisibiliteAttribut () { return this.visibiliteAttribut ;}
    public String  getRetourAttribut     () { return this.retourAttribut     ;}
    public String  getNomAttribut        () { return this.nomAttribut        ;}

    public boolean estStatique           () { return this.statique           ;}
    public boolean estVisible            () { return this.visible            ;}
    public boolean estFinale             () { return this.finale             ;}

    /*------------------*
	 * Setters
	 *-----------------*/

    public void setVisibiliteAttribut    (String  visibiliteAttribut) { this.visibiliteAttribut = visibiliteAttribut ;}
    public void setRetourAttribut        (String  retourAttribut    ) { this.retourAttribut     = retourAttribut     ;}
    public void setNomAttribut           (String  nomAttribut       ) { this.nomAttribut        = nomAttribut        ;}
   

    public void modifierEstStatique ( boolean statique ) { this.statique = statique ;}
    public void modifierEstVisible  ( boolean visible  ) { this.visible  = visible  ;}
    public void modiferEstFinale    ( boolean finale   ) { this.finale   = finale   ;}

}
