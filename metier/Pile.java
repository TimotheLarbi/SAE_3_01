package SAE_3_01.metier;

import java.util.ArrayList;

public class Pile 
{

    private ArrayList<Object> pile ;
    private int               nbrElementPile ;
    
    public Pile () 
    {
        this.pile = new ArrayList<Object>();
        this.nbrElementPile = 0 ;
    }

    public void vider()
    {
        this.pile = new ArrayList<Object>();
        this.nbrElementPile = 0 ;
    }

    public boolean estVide()
    {
        if ( this.nbrElementPile == 0 ) return true ;
        return false ;
    }

    public Object depiler ()
    {
        Object objet ;

        objet = this.pile.get( nbrElementPile ) ;
        this.nbrElementPile ++ ;

        return objet  ;
    }

    public void empiler ( Object objet )
    {
        this.pile.add( objet ) ;
        this.nbrElementPile ++ ;
    }

    private boolean estActionValide(String res)  // TODO : methode qui verifie l action depiler 
    {

        return true ;
    }

    private void decomposeur( String res ) // TODO : methode qui fait l action depiler 
    {

    }

    
}
