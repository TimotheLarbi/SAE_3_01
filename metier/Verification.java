package metier;

import java.util.List;
import java.math.BigInteger;
import java.util.ArrayList;

public class Verification
{
	/*--------------------------------------------------------------------------------------*/
	/*-----------------------------Vérification des attributs-------------------------------*/
	/*------------------------------Normalisation des Strings-------------------------------*/
	/*--------------------------------------------------------------------------------------*/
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

		if(!Verification.estIdentifiant(texte))
			return "Le nom de la classe doit être un identifiant : lettres, chiffres, _ ou $, sans espace et sans commencer par un chiffre.";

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

		if(texte.matches("0+(\\.\\.0+)?"))
			return "La multiplicité " + libelle + " ne peut pas être 0 (ni 0..0).";

		if(texte.matches("[0-9]+\\.\\.[0-9]+"))
		{
			String[] bornes = texte.split("\\.\\.");

			if(new BigInteger(bornes[0]).compareTo(new BigInteger(bornes[1])) > 0)
				return "La multiplicité " + libelle + " : la borne basse doit être inférieure ou égale à la borne haute.";
		}

		if(texte.matches("\\*\\.\\.[0-9*]+"))
			return "La multiplicité " + libelle + " ne peut pas commencer par * dans un intervalle.";

		return null;
	}

	public static String normaliserMultiplicite(String texte)
	{
		if(texte == null)
			return null;

		String propre = texte.trim();

		if(propre.matches("[0-9]+\\.\\.[0-9]+"))
		{
			String[] bornes = propre.split("\\.\\.");

			if(new BigInteger(bornes[0]).equals(new BigInteger(bornes[1])))
				return new BigInteger(bornes[0]).toString();
		}

		return propre;
	}

	public static String verifierRole(String texte, String libelle)
	{
		if(texte.isEmpty())
			return null;

		if(!Verification.estIdentifiant(texte))
			return "Le rôle " + libelle + " doit être un identifiant : lettres, chiffres, _ ou $, sans espace.";

		return null;
	}

	public static List<String> verifierDiagramme(Diagramme diagramme)
	{
		List<String> erreurs    = new ArrayList<String>();
		List<String> nomsClasse = new ArrayList<String>();

		for(Classe classe : diagramme.getEnsClasse())
		{
			String       lieuClasse   = "Classe " + Verification.afficher(classe.getNom());
			String       erreur       = Verification.verifierNomClasse(classe.getNom(), nomsClasse);
			List<String> nomsAttribut = new ArrayList<String>();

			nomsClasse.add(classe.getNom());

			if(erreur != null)
				erreurs.add(lieuClasse + " : " + erreur);

			for(Attribut attribut : classe.getEnsAttribut())
			{
				String lieu = lieuClasse + ", attribut " + Verification.afficher(attribut.getNomAttribut());

				erreur = Verification.verifierNomMembre(attribut.getNomAttribut(), "de l'attribut", nomsAttribut);
				nomsAttribut.add(attribut.getNomAttribut());

				if(erreur != null)
					erreurs.add(lieu + " : " + erreur);

				erreur = Verification.verifierType(attribut.getRetourAttribut(), true, "type de l'attribut");

				if(erreur != null)
					erreurs.add(lieu + " : " + erreur);
			}

			for(Methode methode : classe.getEnsMethode())
			{
				String       lieu          = lieuClasse + ", méthode " + Verification.afficher(methode.getNomString());
				List<String> nomsParametre = new ArrayList<String>();

				erreur = Verification.verifierNomMembre(methode.getNomString(), "de la méthode", null);

				if(erreur != null)
					erreurs.add(lieu + " : " + erreur);

				if(methode.getRetourMethode() != null)
				{
					erreur = Verification.verifierType(methode.getRetourMethode(), false, "type de retour");

					if(erreur != null)
						erreurs.add(lieu + " : " + erreur);
				}

				for(String parametre : methode.getParametreMethode())
				{
					int    separateur = parametre.indexOf(" : ");
					String nom        = (separateur == -1) ? parametre : parametre.substring(0, separateur);
					String type       = (separateur == -1) ? ""        : parametre.substring(separateur + 3);

					erreur = Verification.verifierNomMembre(nom, "du paramètre", nomsParametre);
					nomsParametre.add(nom);

					if(erreur == null)
						erreur = Verification.verifierType(type, true, "type du paramètre");

					if(erreur != null)
						erreurs.add(lieu + ", paramètre " + Verification.afficher(nom) + " : " + erreur);
				}
			}
		}

		for(Lien lien : diagramme.getEnsLiens())
		{
			String lieu = "Lien " + Verification.afficher(lien.source().getNom()) + " -> " + Verification.afficher(lien.cible().getNom());

			String erreur = Verification.verifierMultiplicite(Verification.texte(lien.multSource()), "de la source");

			if(erreur != null)
				erreurs.add(lieu + " : " + erreur);

			erreur = Verification.verifierMultiplicite(Verification.texte(lien.multCible()), "de la cible");

			if(erreur != null)
				erreurs.add(lieu + " : " + erreur);

			erreur = Verification.verifierRole(Verification.texte(lien.roleSource()), "de la source");

			if(erreur != null)
				erreurs.add(lieu + " : " + erreur);

			erreur = Verification.verifierRole(Verification.texte(lien.roleCible()), "de la cible");

			if(erreur != null)
				erreurs.add(lieu + " : " + erreur);

			erreur = Verification.verifierClasseAssociation(diagramme.getEnsLiens(), lien);

			if(erreur != null)
				erreurs.add(lieu + " : " + erreur);
		}

		return erreurs;
	}


	public static String verifierClasseAssociation(List<Lien> liens, Lien lien)
	{
		Classe classe = lien.classeAssociation();

		if(classe == null)
			return null;

		if(classe == lien.source() || classe == lien.cible())
			return "La classe-association ne peut pas être la source ou la cible du lien.";

		for(Lien autre : liens)
		{
			Classe voisine = null;

			if(autre.source() == classe)
				voisine = autre.cible();
			else if(autre.cible() == classe)
				voisine = autre.source();

			if(voisine == lien.source() || voisine == lien.cible())
				return "La classe \"" + classe.getNom() + "\" est déjà liée à \"" + voisine.getNom() + "\" : elle ne peut pas être la classe-association de ce lien.";
		}

		return null;
	}

	public static String verifierNouveauLien(List<Lien> liens, Classe source, Classe cible)
	{
		for(Lien lien : liens)
		{
			Classe classe = lien.classeAssociation();

			if(classe == null)
				continue;

			boolean sourceEstAssociation = classe == source && (cible  == lien.source() || cible  == lien.cible());
			boolean cibleEstAssociation  = classe == cible  && (source == lien.source() || source == lien.cible());

			if(sourceEstAssociation || cibleEstAssociation)
				return "La classe \"" + classe.getNom() + "\" est la classe-association du lien \"" + lien.source().getNom() + "\" -> \"" + lien.cible().getNom() + "\" : elle ne peut pas être liée à ses extrémités.";
		}

		return null;
	}

	public static String resumerErreurs(List<String> erreurs)
	{
		String resume = erreurs.size() + ((erreurs.size() > 1) ? " erreurs détectées :" : " erreur détectée :");

		for(int cpt = 0; cpt < erreurs.size() && cpt < 10; cpt++)
			resume += "\n- " + erreurs.get(cpt).replaceAll("\\p{Cntrl}", " ");

		if(erreurs.size() > 10)
			resume += "\n... et " + (erreurs.size() - 10) + " autre(s).";

		return resume;
	}

	private static String texte(String texte)
	{
		if(texte == null)
			return "";

		return texte;
	}

	private static String afficher(String texte)
	{
		String propre = texte.replaceAll("\\p{Cntrl}", " ");

		if(propre.trim().isEmpty())
			return "(vide)";

		if(propre.length() > 30)
			propre = propre.substring(0, 30) + "...";

		return "\"" + propre + "\"";
	}
}