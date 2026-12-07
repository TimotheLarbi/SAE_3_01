import metier.Diagramme;

public class Controleur 
{
    private Diagramme diagramme;

	public Controleur()
	{
		
	}

	/*------------------*
	 *  Guetters
	 *-----------------*/

	public Diagramme getDiagramme()
	{
		return this.diagramme;
	}

	/*------------------*
	 *  Guetters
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