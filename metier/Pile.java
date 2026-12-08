package metier;

import java.util.ArrayList;

public class Pile 
{

    private ArrayList<Object> pile ;
    private int               nbrElementPile ;
    
    public Pile () 
    {
        this.pile = new ArrayList<Object>;
        this.nbrElementPile = 0 ;
    }

    public Object depiler ()
    {
        Object objet ;

        objet = this.pile.get( nbrElementPile ) ;
        this.nbrElementPile ++ ;

        return objet  ;
    }

    public void vider()
    {

    }

    public void estVide()
    {

    }

    public void empiler ( Object objet )
    {
        this.pile.add( objet ) ;
        this.nbrElementPile ++ ;
    }

    private void decomposeur( String res )
    {

    }

    private boolean estActionValide(String res)
    {

    }


}
