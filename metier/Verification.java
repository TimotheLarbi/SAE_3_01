package metier;

import java.util.List;

public class Verification
{
	public static boolean estIdentifiant(String texte)
	{
		if(texte.isEmpty())
			return false;

		int cpt = 0;

		while(cpt < texte.length())
		{
			int     caractere = texte.codePointAt(cpt);
			boolean valide    = (cpt == 0) ? Character.isJavaIdentifierStart(caractere) : Character.isJavaIdentifierPart(caractere);

			if(!valide || Character.isIdentifierIgnorable(caractere))
				return false;

			cpt += Character.charCount(caractere);
		}

		return true;
	}

	public static String verifierNomClasse(String texte, List<String> autresNoms)
	{
		if(texte.isEmpty())
			return "Le nom de la classe ne peut pas être vide.";

		if(texte.contains(";"))
			return "Le nom de la classe ne peut pas contenir de point-virgule.";

		if(autresNoms.contains(texte))
			return "Une autre classe porte déjà le nom \"" + texte + "\".";

		return null;
	}

	public static String verifierNomMembre(String texte, String libelle, List<String> autresNoms)
	{
		if(texte.isEmpty())
			return "Le nom " + libelle + " ne peut pas être vide.";

		if(!Verification.estIdentifiant(texte))
			return "Le nom " + libelle + " doit être un identifiant : lettres, chiffres, _ ou $, sans espace et sans commencer par un chiffre.";

		if(autresNoms != null && autresNoms.contains(texte))
			return "Le nom \"" + texte + "\" est déjà utilisé.";

		return null;
	}

	public static String verifierType(String texte, boolean obligatoire, String libelle)
	{
		if(texte.isEmpty())
		{
			if(obligatoire)
				return "Le " + libelle + " est obligatoire.";

			return null;
		}

		String sansEspace = texte.replace(", ", ",").replace("? extends ", "?").replace("? super ", "?");

		if(sansEspace.contains(" "))
			return "Le " + libelle + " ne doit pas contenir d'espace (sauf après une virgule).";

		if(!Character.isJavaIdentifierStart(sansEspace.codePointAt(0)))
			return "Le " + libelle + " doit commencer par une lettre.";

		int profondeur = 0;

		for(int cpt = 0; cpt < sansEspace.length(); cpt++)
		{
			char c = sansEspace.charAt(cpt);

			if(!(Character.isJavaIdentifierPart(c) && !Character.isIdentifierIgnorable(c)) && ".<>,?[]".indexOf(c) == -1)
				return "Le " + libelle + " contient un caractère interdit : " + c;

			if(c == '<') profondeur++;
			if(c == '>') profondeur--;

			if(profondeur < 0)
				return "Le " + libelle + " est mal formé : '>' sans '<'.";

			if(c == '[' && (cpt + 1 >= sansEspace.length() || sansEspace.charAt(cpt + 1) != ']'))
				return "Le " + libelle + " est mal formé : '[' doit être suivi de ']'.";

			if(c == ']' && (cpt == 0 || sansEspace.charAt(cpt - 1) != '['))
				return "Le " + libelle + " est mal formé : ']' sans '['.";
		}

		if(profondeur != 0)
			return "Le " + libelle + " est mal formé : '<' sans '>'.";

		if(sansEspace.contains("<>") || sansEspace.contains(",,") || sansEspace.contains("<,") || sansEspace.contains(",>") || sansEspace.endsWith(",") || sansEspace.endsWith("."))
			return "Le " + libelle + " est mal formé.";

		return null;
	}

	public static String verifierParametre(String texte, List<String> autresParametres)
	{
		int separateur = texte.indexOf(':');

		if(separateur == -1)
			return "Un paramètre s'écrit \"nom : type\".";

		String nom  = texte.substring(0, separateur).trim();
		String type = texte.substring(separateur + 1).trim();

		String erreur = Verification.verifierNomMembre(nom, "du paramètre", null);

		if(erreur == null)
			erreur = Verification.verifierType(type, true, "type du paramètre");

		if(erreur == null)
		{
			for(String autre : autresParametres)
			{
				int fin = autre.indexOf(" : ");

				if(fin != -1 && autre.substring(0, fin).equals(nom))
					erreur = "Un autre paramètre s'appelle déjà \"" + nom + "\".";
			}
		}

		return erreur;
	}

	public static String normaliserParametre(String texte)
	{
		int separateur = texte.indexOf(':');

		return texte.substring(0, separateur).trim() + " : " + texte.substring(separateur + 1).trim();
	}

	public static String verifierMultiplicite(String texte, String libelle)
	{
		if(texte.isEmpty())
			return null;

		if(!texte.matches("(\\*|[0-9]+)(\\.\\.(\\*|[0-9]+))?"))
			return "La multiplicité " + libelle + " doit être de la forme 1, *, 0..1, 1..* ou 2..5.";

		if(texte.matches("[0-9]+\\.\\.[0-9]+"))
		{
			String[] bornes = texte.split("\\.\\.");

			if(Long.parseLong(bornes[0]) > Long.parseLong(bornes[1]))
				return "La multiplicité " + libelle + " : la borne basse doit être inférieure ou égale à la borne haute.";
		}

		if(texte.matches("\\*\\.\\.[0-9*]+"))
			return "La multiplicité " + libelle + " ne peut pas commencer par * dans un intervalle.";

		return null;
	}

	public static String verifierRole(String texte, String libelle)
	{
		if(texte.isEmpty())
			return null;

		if(!Verification.estIdentifiant(texte))
			return "Le rôle " + libelle + " doit être un identifiant : lettres, chiffres, _ ou $, sans espace.";

		return null;
	}
}