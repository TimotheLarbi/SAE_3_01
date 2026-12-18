package metier;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jdom2.DocType;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.input.sax.XMLReaders;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

public class LecteurXML
{
	private static final String PORTEE_CLASSE   = "classe";
	private static final String PORTEE_INSTANCE = "instance";

	private static final String PROP_ABSTRAITE  = "abstract";
	private static final String PROP_GELE       = "gele";
	private static final String PROP_FEUILLE    = "feuille";

	public LecteurXML() {}
	/*--------------------------------------------------------------------------*
	 * ---------------------------------Lecture---------------------------------*
	 *--------------------------------------------------------------------------*/
	public Diagramme lire(File fichier) throws JDOMException, IOException
	{
		SAXBuilder constructeur = new SAXBuilder(XMLReaders.DTDVALIDATING);
		Document   document     = constructeur.build(fichier);
		Element    racine       = document.getRootElement();

		Diagramme diagramme = new Diagramme(racine.getAttributeValue("nom"));

		for (Element elementClasse : racine.getChildren("classe"))
		{
			Classe classe = lireClasse(elementClasse);

			if (!diagramme.ajouterClasse(classe))
			{
				throw new JDOMException("Classe en double : " + classe.getNom());
			}

			if (elementClasse.getAttribute("x") == null || elementClasse.getAttribute("y") == null)
				diagramme.marquerAPlacer(classe);
		}

		for (Element elementLien : racine.getChildren("lien"))
		{
			Lien lien = lireLien(elementLien, diagramme);

			if (!diagramme.ajouterLien(lien))
			{
				throw new JDOMException("Lien en double : " + lien.source().getNom() + " -> " + lien.cible().getNom());
			}
		}

		List<String> erreurs = Verification.verifierDiagramme(diagramme);

		if (!erreurs.isEmpty())
		{
			throw new JDOMException(Verification.resumerErreurs(erreurs));
		}

		return diagramme;
	}

	private Classe lireClasse(Element element) throws JDOMException
	{
		Classe classe = new Classe(
			element.getAttributeValue("id"),
			element.getAttributeValue("nom"),
			element.getAttributeValue("stereotype"),
			lirePropriete(element),
			lireEntier(element, "x"),
			lireEntier(element, "y"),
			Boolean.parseBoolean(element.getAttributeValue("afficherAttributs")),
			Boolean.parseBoolean(element.getAttributeValue("afficherMethodes"))
		);

		for (Element elementAttribut : element.getChildren("attribut"))
		{
			classe.ajouterAttribut(lireAttribut(elementAttribut));
		}

		for (Element elementMethode : element.getChildren("methode"))
		{
			classe.ajouterMethode(lireMethode(elementMethode));
		}

		return classe;
	}

	private Attribut lireAttribut(Element element)
	{
		return new Attribut(
			element.getAttributeValue("visibilite"),
			element.getAttributeValue("type"),
			element.getAttributeValue("nom"),
			estStatique(element),
			Boolean.parseBoolean(element.getAttributeValue("affiche")),
			aPropriete(element, PROP_GELE)
		);
	}

	private Methode lireMethode(Element element)
	{
		List<Element> elementsParametre = element.getChildren("parametre");
		String[]      parametres        = new String[elementsParametre.size()];

		for (int i = 0; i < parametres.length; i++)
		{
			Element parametre = elementsParametre.get(i);

			parametres[i] = parametre.getAttributeValue("nom") + " : " + parametre.getAttributeValue("type");
		}

		Methode methode = new Methode(
			element.getAttributeValue("visibilite"),
			element.getAttributeValue("nom"),
			parametres,
			element.getAttributeValue("typeRetour"),
			parametres.length,
			Boolean.parseBoolean(element.getAttributeValue("affiche")),
			estStatique(element),
			aPropriete(element, PROP_ABSTRAITE)
		);

		methode.setEstGele   (aPropriete(element, PROP_GELE));
		methode.setEstFeuille(aPropriete(element, PROP_FEUILLE));

		return methode;
	}

	private Lien lireLien(Element element, Diagramme diagramme) throws JDOMException
	{
		EnumTypeLien type = EnumTypeLien.valueOf(element.getAttributeValue("type").toUpperCase());
		EnumSens     sens = EnumSens    .valueOf(element.getAttributeValue("sens").toUpperCase());

		String idAssociation = element.getAttributeValue("classeAssociation");

		Classe association   = null;

		if (idAssociation != null)
		{
			association = diagramme.getClasseParId(idAssociation);

			if (association == null)
			{
				throw new JDOMException("Lien " + element.getAttributeValue("source") + " -> " + element.getAttributeValue("cible") + " : la classe-association \"" + idAssociation + "\" n'existe pas.");
			}
		}

		return new Lien(
			type,
			diagramme.getClasseParId(element.getAttributeValue("source")),
			diagramme.getClasseParId(element.getAttributeValue("cible")),
			sens,
			Verification.normaliserMultiplicite(element.getAttributeValue("multSource")),
			Verification.normaliserMultiplicite(element.getAttributeValue("multCible")),
			element.getAttributeValue("roleSource"),
			element.getAttributeValue("roleCible"),
			association
		);
	}

	private int lireEntier(Element element, String nomAttribut) throws JDOMException
	{
		String valeur = element.getAttributeValue(nomAttribut);

		if(valeur == null)
			return 0;

		try
		{
			return Integer.parseInt(valeur.trim());
		}
		catch (NumberFormatException e)
		{
			throw new JDOMException("Classe " + element.getAttributeValue("nom") + " : " + nomAttribut + " doit etre un entier (valeur lue : " + valeur + ")");
		}
	}

	private boolean estStatique(Element element)
	{
		return PORTEE_CLASSE.equals(element.getAttributeValue("portee"));
	}

	private boolean aPropriete(Element element, String propriete)
	{
		String valeur = element.getAttributeValue("proprietes");

		if (valeur == null)
			return false;

		for (String p : valeur.trim().split("[,\\s]+"))
		{
			if (p.equalsIgnoreCase(propriete))
				return true;
		}

		return false;
	}

	private String lirePropriete(Element element)
	{
		List<String> proprietes = new ArrayList<String>();

		if (aPropriete(element, PROP_ABSTRAITE)) proprietes.add(PROP_ABSTRAITE);
		if (aPropriete(element, PROP_GELE     )) proprietes.add(PROP_GELE);
		if (aPropriete(element, PROP_FEUILLE  )) proprietes.add(PROP_FEUILLE);

		if (proprietes.isEmpty())
			return null;

		return String.join(",", proprietes);
	}

	/* ------------------------------------------------------------------------- *
	 * ---------------------------------Ecriture-------------------------------- *
	 * ------------------------------------------------------------------------- */
	public void ecrire(Diagramme diagramme, File fichier) throws IOException
	{
		Document document = creerDocument(diagramme);
		XMLOutputter sortie = new XMLOutputter(Format.getPrettyFormat().setEncoding("UTF-8"));
		Path fichierTemporaire = Files.createTempFile(fichier.getAbsoluteFile().getParentFile().toPath(), ".diagramme-", ".xml");
		try
		{
			try (FileOutputStream flux = new FileOutputStream(fichierTemporaire.toFile()))
			{
				sortie.output(document, flux);
			}

			try
			{
				Files.move(fichierTemporaire, fichier.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			}
			catch (AtomicMoveNotSupportedException e)
			{
				Files.move(fichierTemporaire, fichier.toPath(), StandardCopyOption.REPLACE_EXISTING);
			}
		}
		finally
		{
			Files.deleteIfExists(fichierTemporaire);
		}
	}

	private Element ecrireClasse(Classe classe) throws IOException
	{
		Element element = new Element("classe")
			.setAttribute("id", classe.getId())
			.setAttribute("nom", classe.getNom())
			.setAttribute("x", Integer.toString(classe.getX()))
			.setAttribute("y", Integer.toString(classe.getY()))
			.setAttribute("afficherAttributs", Boolean.toString(classe.estAfficherAttributs()))
			.setAttribute("afficherMethodes", Boolean.toString(classe.estAfficherMethodes()));

		if (classe.getStereotype() != null)
			element.setAttribute("stereotype", classe.getStereotype());

		ecrireProprietes(element, classe.estAbstraite(), classe.estGelee(), classe.estFeuille());

		for (Attribut attribut : classe.getEnsAttribut())
			element.addContent(ecrireAttribut(attribut));

		for (Methode methode : classe.getEnsMethode())
			element.addContent(ecrireMethode(methode));

		return element;
	}

	private Element ecrireAttribut(Attribut attribut)
	{
		Element element = new Element("attribut")
			.setAttribute("nom", attribut.getNomAttribut())
			.setAttribute("type", attribut.getRetourAttribut())
			.setAttribute("portee", attribut.estStatique() ? PORTEE_CLASSE : PORTEE_INSTANCE)
			.setAttribute("affiche", Boolean.toString(attribut.estVisible()));

		if (attribut.getVisibiliteAttribut() != null)
			element.setAttribute("visibilite", attribut.getVisibiliteAttribut());

		ecrireProprietes(element, false, attribut.estFinale(), false);

		return element;
	}

	private Element ecrireMethode(Methode methode) throws IOException
	{
		Element element = new Element("methode")
			.setAttribute("nom", methode.getNomString())
			.setAttribute("portee", methode.getEstStatique() ? PORTEE_CLASSE : PORTEE_INSTANCE)
			.setAttribute("affiche", Boolean.toString(methode.estVisible()));

		if (methode.getVisibiliteMethode() != null)
			element.setAttribute("visibilite", methode.getVisibiliteMethode());
		if (methode.getRetourMethode() != null)
			element.setAttribute("typeRetour", methode.getRetourMethode());

		ecrireProprietes(element, methode.getEstAbstraite(), methode.getEstGele(), methode.getEstFeuille());

		ArrayList<String> parametres = methode.getParametreMethode();
		if (parametres == null)
			return element;

		for (String parametre : parametres)
		{
			if (parametre == null)
				throw new IOException("Paramètre invalide pour la méthode " + methode.getNomString());

			int separateur = parametre.indexOf(" : ");
			if (separateur < 0)
				throw new IOException("Format de paramètre invalide pour la méthode " + methode.getNomString() + " : " + parametre);

			element.addContent(new Element("parametre")
				.setAttribute("nom", parametre.substring(0, separateur).trim())
				.setAttribute("type", parametre.substring(separateur + 3).trim()));
		}

		return element;
	}

	private Element ecrireLien(Lien lien)
	{
		Element element = new Element("lien")
			.setAttribute("type", lien.type().name().toLowerCase(Locale.ROOT))
			.setAttribute("source", lien.source().getId())
			.setAttribute("cible", lien.cible().getId())
			.setAttribute("sens", lien.sens().name().toLowerCase(Locale.ROOT));

		if (lien.multSource() != null)
			element.setAttribute("multSource", lien.multSource());
		if (lien.multCible() != null)
			element.setAttribute("multCible", lien.multCible());
		if (lien.roleSource() != null)
			element.setAttribute("roleSource", lien.roleSource());
		if (lien.roleCible() != null)
			element.setAttribute("roleCible", lien.roleCible());
		if (lien.classeAssociation() != null)
			element.setAttribute("classeAssociation", lien.classeAssociation().getId());

		return element;
	}

	private void ecrireProprietes(Element element, boolean abstraite, boolean gele, boolean feuille)
	{
		List<String> proprietes = new ArrayList<String>();

		if (abstraite) proprietes.add(PROP_ABSTRAITE);
		if (gele     ) proprietes.add(PROP_GELE);
		if (feuille  ) proprietes.add(PROP_FEUILLE);

		if (!proprietes.isEmpty())
			element.setAttribute("proprietes", String.join(",", proprietes));
	}

	/**
	 * Vérifie si le diagramme est identique au fichier spécifié.
	 */

	public boolean estIdentique(File fichier, Diagramme diagramme) throws IOException
	{
		Diagramme diagrammeCharge;
		try
		{
			diagrammeCharge = this.lire(fichier);
		}
		catch (JDOMException e)
		{
			throw new IOException("Le fichier ne contient pas un diagramme UML valide : \n" + e.getMessage(), e);
		}

		XMLOutputter sortie = new XMLOutputter(Format.getPrettyFormat().setEncoding("UTF-8"));
		return sortie.outputString(creerDocument(diagrammeCharge)).equals(sortie.outputString(creerDocument(diagramme)));
	}

	/**
	 * Crée un document XML à partir d'un diagramme UML.
	 */
	private Document creerDocument(Diagramme diagramme) throws IOException
	{
		Element racine = new Element("diagramme");
		racine.setAttribute("nom", diagramme.getNom() == null ? "" : diagramme.getNom());

		for (Classe classe : diagramme.getEnsClasse())
		{
			racine.addContent(ecrireClasse(classe));
		}

		for (Lien lien : diagramme.getEnsLiens())
		{
			racine.addContent(ecrireLien(lien));
		}

		Document document = new Document(racine);
		document.setDocType(new DocType("diagramme", "diagramme.dtd"));
		return document;
	}
}