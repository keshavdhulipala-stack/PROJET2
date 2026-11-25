
package modele;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Permet de lire les fichiers de configuration
 * et de créer les véhicules dans une grille.
 *
 * @author Neville
 */
public class LecteurConfiguration {

    /**
     * Charge une configuration à partir d'un fichier texte.
     *
     * @param nomFichier nom du fichier à lire
     * @return grille contenant les véhicules
     * @throws IOException si le fichier ne peut pas être lu
     */
    public static Grille charger(String nomFichier)
            throws IOException {

        Grille grille = new Grille();

        Path dossier = Path.of(
                System.getProperty("user.dir"),
                "resources"
        );

        Path chemin = dossier.resolve(nomFichier);

        // Vérifier aussi le nom sans extension
        if (!Files.exists(chemin)
                && nomFichier.endsWith(".txt")) {

            chemin = dossier.resolve(
                    nomFichier.substring(
                            0, nomFichier.length() - 4
                    )
            );
        }

        if (!Files.exists(chemin)) {
            throw new IOException(
                    "Fichier introuvable : "
                            + chemin.toAbsolutePath()
            );
        }

        try (BufferedReader lecteur =
                     Files.newBufferedReader(chemin)) {

            String ligne;
            int numeroLigne = 0;

            while ((ligne = lecteur.readLine()) != null) {

                numeroLigne++;

                if (ligne.trim().isEmpty()) {
                    continue;
                }

                try {

                    String[] informations = ligne.split(",");

                    if (informations.length != 5) {
                        throw new IllegalArgumentException(
                                "La ligne doit contenir 5 informations."
                        );
                    }

                    String couleur = informations[0].trim();

                    int longueur = Integer.parseInt(
                            informations[1].trim()
                    );

                    int colonne = Integer.parseInt(
                            informations[2].trim()
                    );

                    int ligneVehicule = Integer.parseInt(
                            informations[3].trim()
                    );

                    String directionTexte =
                            informations[4].trim();

                    Direction direction;

                    if (directionTexte.equalsIgnoreCase("H")) {
                        direction = Direction.HORIZONTALE;

                    } else if (directionTexte.equalsIgnoreCase("V")) {
                        direction = Direction.VERTICALE;

                    } else {
                        throw new IllegalArgumentException(
                                "Direction invalide."
                        );
                    }

                    Vehicule vehicule = new Vehicule(
                            couleur,
                            longueur,
                            colonne,
                            ligneVehicule,
                            direction
                    );

                    grille.ajouterVehicule(vehicule);

                } catch (IllegalArgumentException e) {

                    throw new IllegalArgumentException(
                            "Erreur à la ligne " + numeroLigne
                                    + " : " + e.getMessage(),
                            e
                    );
                }
            }
        }

        return grille;
    }
}

