package metier;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.zip.DeflaterOutputStream;

/**
* Ecrit un fichier PDF d'une seule page contenant une image.
* Le PDF est construit à la main, sans bibliothèque externe.
* L'image est reçue sous forme d'octets : rouge, vert, bleu de chaque pixel
*/

public class ExportPDF
{
	public void ecrire(File fichier, int largeur, int hauteur, byte[] rgb, double largeurPage, double hauteurPage) throws IOException
	{
		if(largeur <= 0 || hauteur <= 0 || rgb.length != 3 * largeur * hauteur)
			throw new IOException("L'image à exporter est invalide");

		byte[] image   = this.compresser(rgb);
		String taille  = String.format(Locale.ROOT, "%.2f %.2f", largeurPage, hauteurPage);
		String dessin  = String.format(Locale.ROOT, "q %.2f 0 0 %.2f 0 0 cm /Im0 Do Q\n", largeurPage, hauteurPage);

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
		this.ajouter(pdf, "5 0 obj\n<< /Type /XObject /Subtype /Image /Width " + largeur + " /Height " + hauteur
		                + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /FlateDecode /Length " + image.length + " >>\nstream\n");
		pdf.writeBytes(image);
		this.ajouter(pdf, "\nendstream\nendobj\n");

		int debutTable = pdf.size();

		this.ajouter(pdf, "xref\n0 6\n0000000000 65535 f \n");

		for(int cpt = 1; cpt <= 5; cpt++)
			this.ajouter(pdf, String.format(Locale.ROOT, "%010d 00000 n \n", debuts[cpt]));

		this.ajouter(pdf, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + debutTable + "\n%%EOF\n");

		Files.write(fichier.toPath(), pdf.toByteArray());
	}

	private byte[] compresser(byte[] rgb) throws IOException
	{
		ByteArrayOutputStream tampon = new ByteArrayOutputStream();

		try(DeflaterOutputStream flux = new DeflaterOutputStream(tampon))
		{
			flux.write(rgb);
		}

		return tampon.toByteArray();
	}

	private void ajouter(ByteArrayOutputStream pdf, String texte)
	{
		pdf.writeBytes(texte.getBytes(StandardCharsets.ISO_8859_1));
	}
}