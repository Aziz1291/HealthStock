package healthstock;

import healthstock.model.StockItem;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class FichiersService {

    private static final String RAPPORT_FILE = "rapport.txt";

    /**
     * Exporte la liste complete du stock dans un fichier texte (rapport.txt).
     * Entree : Liste de StockItem contenant le produit, la quantite et la
     * destination.
     * Sortie : Le chemin absolu du fichier genere.
     * Travail : Ecrit une ligne par produit au format txt
     * (Produit;Quantite;Destination).
     */
    public static String exportRapport(ArrayList<StockItem> stocks) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RAPPORT_FILE, false))) {
            writer.println("Produit;Quantite;Destination");
            for (StockItem item : stocks) {
                String dest;
                if (item.getNomEtablissement() != null) {
                    dest = item.getNomEtablissement();
                } else {
                    dest = "Stock Central";
                }
                writer.println(item.getProduit() + ";" + item.getQuantite() + ";" + dest);
            }
        }
        return new File(RAPPORT_FILE).getAbsolutePath();
    }

    /**
     * Importe un fichier de livraison txt choisi par l'utilisateur.
     * Entree : Un fichier texte au format (NomProduit;Quantite) par ligne.
     * Sortie : Une liste de paires [nom_produit, quantite] sous forme de String[].
     * Travail : Lit le fichier ligne par ligne, ignore les lignes vides et les
     * en-tetes,
     * et valide que la quantite est bien un nombre entier.
     */
    public static ArrayList<String[]> importLivraison(File file) throws IOException {
        ArrayList<String[]> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(";", 2);
                if (parts.length == 2 && !parts[0].equalsIgnoreCase("produit")) {
                    try {
                        Integer.parseInt(parts[1].trim());
                        result.add(new String[] { parts[0].trim(), parts[1].trim() });
                    } catch (NumberFormatException e) {
                        // Ligne ignoree : la quantite n'est pas un nombre valide.
                    }
                }
            }
        }
        return result;
    }
}
