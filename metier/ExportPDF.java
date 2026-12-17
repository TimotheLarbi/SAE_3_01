package metier;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.zip.DeflaterOutputStream;

public class ExportPDF
{
	private int                   largeur;
	private int                   hauteur;
	private int                   nbLignesEcrites;
	private double                largeurPage;
	private double                hauteurPage;
	private byte[]                ligne;
	private ByteArrayOutputStream tampon;
	private DeflaterOutputStream  compression;

	/**
	 * Prépare l'export d'une image en niveaux de gris que l'on donnera ensuite bande par bande
	 */
	public void debuter(int largeur, int hauteur, double largeurPage, double hauteurPage) throws IOException
	{
		if(largeur <= 0 || hauteur <= 0)
			throw new IOException("L'image à exporter est invalide");

		this.largeur         = largeur;
		this.hauteur         = hauteur;
		this.largeurPage     = largeurPage;
		this.hauteurPage     = hauteurPage;
		this.nbLignesEcrites = 0;
		this.ligne           = new byte[largeur];
		this.tampon          = new ByteArrayOutputStream();
		this.compression     = new DeflaterOutputStream(this.tampon);
	}


	/**
	 * Compresse une bande de lignes de l'image (un entier RVB par pixel), sans garder les pixels en mémoire
	 */
	public void ajouterBande(int[] pixels, int nbLignes) throws IOException
	{
		if(this.compression == null || nbLignes <= 0 || pixels.length != nbLignes * this.largeur || this.nbLignesEcrites + nbLignes > this.hauteur)
			throw new IOException("La bande de l'image à exporter est invalide");

		for(int cptLigne = 0; cptLigne < nbLignes; cptLigne++)
		{
			for(int cptColonne = 0; cptColonne < this.largeur; cptColonne++)
			{
				int rvb = pixels[cptLigne * this.largeur + cptColonne];

				this.ligne[cptColonne] = (byte) ((((rvb >> 16) & 255) * 30 + ((rvb >> 8) & 255) * 59 + (rvb & 255) * 11) / 100);
			}

			this.compression.write(this.ligne);
		}

		this.nbLignesEcrites += nbLignes;
	}


	/**
	 * Termine la compression puis écrit le fichier PDF d'une page qui contient l'image
	 */
	public void terminer(File fichier) throws IOException
	{
		if(this.compression == null || this.nbLignesEcrites != this.hauteur)
			throw new IOException("L'image à exporter est incomplète");

		this.compression.close();

		byte[] image   = this.tampon.toByteArray();
		String taille  = String.format(Locale.ROOT, "%.2f %.2f", this.largeurPage, this.hauteurPage);
		String dessin  = String.format(Locale.ROOT, "q %.2f 0 0 %.2f 0 0 cm /Im0 Do Q\n", this.largeurPage, this.hauteurPage);

		ByteArrayOutputStream pdf    = new ByteArrayOutputStream();
		int[]                 debuts = new int[6];

		this.ajouter(pdf, "%PDF-1.4\n");

		debuts[1] = pdf.size();
		this.ajouter(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

		debuts[2] = pdf.size();
		this.ajouter(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

		debuts[3] = pdf.size();
		this.ajouter(pdf, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + taille + "] "
		                + "/Resources << /XObject << /Im0 5 0 R >> >> /Contents 4 0 R >>\nendobj\n");

		debuts[4] = pdf.size();
		this.ajouter(pdf, "4 0 obj\n<< /Length " + dessin.length() + " >>\nstream\n" + dessin + "endstream\nendobj\n");

		debuts[5] = pdf.size();
		this.ajouter(pdf, "5 0 obj\n<< /Type /XObject /Subtype /Image /Width " + this.largeur + " /Height " + this.hauteur
		                + " /ColorSpace /DeviceGray /BitsPerComponent 8 /Filter /FlateDecode /Length " + image.length + " >>\nstream\n");
		pdf.writeBytes(image);
		this.ajouter(pdf, "\nendstream\nendobj\n");

		int debutTable = pdf.size();

		this.ajouter(pdf, "xref\n0 6\n0000000000 65535 f \n");

		for(int cpt = 1; cpt <= 5; cpt++)
			this.ajouter(pdf, String.format(Locale.ROOT, "%010d 00000 n \n", debuts[cpt]));

		this.ajouter(pdf, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + debutTable + "\n%%EOF\n");

		Files.write(fichier.toPath(), pdf.toByteArray());

		this.compression = null;
	}


	/**
	 * Ajoute une chaîne de caractères encodée au PDF.
	 */
	private void ajouter(ByteArrayOutputStream pdf, String texte)
	{
		pdf.writeBytes(texte.getBytes(StandardCharsets.ISO_8859_1));
	}
}