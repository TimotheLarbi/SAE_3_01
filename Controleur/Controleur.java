package controleur ;

import metier.* ;

public class Controleur 
{
    private Diagramme diagramme;

	public Controleur()
	{
		
	}

	/*------------------*
	 *  Guetters
	 *-----------------*/

	public Diagramme getDiagramme() { return this.diagramme; }

	/*------------------*
	 * Setters
	 *-----------------*/

	public void setDiagramme(Diagramme diagramme)
	{
		this.diagramme = diagramme;
	}
	
	public static void main(String[] args)
	{
		new Controleur();
	}
}