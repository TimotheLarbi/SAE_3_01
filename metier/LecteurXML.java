package SAE_3_01.metier;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.input.sax.XMLReaders;

public class LecteurXML
{
    public Diagramme lire(File fichier) throws JDOMException, IOException
    {
        SAXBuilder constructeur = new SAXBuilder(XMLReaders.DTDVALIDATING);
        Document   document     = constructeur.build(fichier);
        Element    racine       = document.getRootElement();

        Diagramme diagramme = new Diagramme(racine.getAttributeValue("nom"));

        for (Element elementClasse : racine.getChildren("classe"))
        {
            Class classe = lireClasse(elementClasse);

            if (!diagramme.ajouterClasse(classe))
            {
                throw new JDOMException("Classe en double : " + classe.getNom());
            }
        }

        for (Element elementLien : racine.getChildren("lien"))
        {
            Lien lien = lireLien(elementLien, diagramme);

            if (!diagramme.ajouterLien(lien))
            {
                throw new JDOMException("Lien en double : " + lien.source().getNom() + " -> " + lien.cible().getNom());
            }
        }

        return diagramme;
    }

    private Class lireClasse(Element element) throws JDOMException
    {
        Class classe = new Class(element.getAttributeValue("id"),
                                 element.getAttributeValue("nom"),
                                 element.getAttributeValue("stereotype"),
                                 Boolean.parseBoolean(element.getAttributeValue("abstraite")),
                                 lireEntier(element, "x"),
                                 lireEntier(element, "y"),
                                 Boolean.parseBoolean(element.getAttributeValue("afficherAttributs")),
                                 Boolean.parseBoolean(element.getAttributeValue("afficherMethodes")));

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
        return new Attribut(element.getAttributeValue("visibilite"),
                            element.getAttributeValue("type"),
                            element.getAttributeValue("nom"),
                            Boolean.parseBoolean(element.getAttributeValue("statique")),
                            Boolean.parseBoolean(element.getAttributeValue("affiche")),
                            Boolean.parseBoolean(element.getAttributeValue("final")));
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

        return new Methode(element.getAttributeValue("visibilite"),
                           element.getAttributeValue("nom"),
                           parametres,
                           element.getAttributeValue("typeRetour"),
                           parametres.length,
                           Boolean.parseBoolean(element.getAttributeValue("affiche")));
    }

    private Lien lireLien(Element element, Diagramme diagramme)
    {
        EnumTypeLien type = EnumTypeLien.valueOf(element.getAttributeValue("type").toUpperCase());
        EnumSens     sens = EnumSens    .valueOf(element.getAttributeValue("sens").toUpperCase());

        String idAssociation = element.getAttributeValue("classeAssociation");
        Class  association   = null;

        if (idAssociation != null)
        {
            association = diagramme.getClasseParId(idAssociation);
        }

        return new Lien(type,
                        diagramme.getClasseParId(element.getAttributeValue("source")),
                        diagramme.getClasseParId(element.getAttributeValue("cible")),
                        sens,
                        element.getAttributeValue("multSource"),
                        element.getAttributeValue("multCible"),
                        element.getAttributeValue("roleSource"),
                        element.getAttributeValue("roleCible"),
                        association);
    }

    private int lireEntier(Element element, String nomAttribut) throws JDOMException
    {
        String valeur = element.getAttributeValue(nomAttribut);

        try
        {
            return Integer.parseInt(valeur.trim());
        }
        catch (NumberFormatException e)
        {
            throw new JDOMException("Classe " + element.getAttributeValue("nom") + " : " + nomAttribut + " doit etre un entier (valeur lue : " + valeur + ")");
        }
    }
}