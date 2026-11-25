
package modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Représente la grille de jeu Rush Hour.
 * Cette classe gère les véhicules, leurs positions,
 * les déplacements et les collisions.
 *
 * @author Neville
 */
public class Grille {

    // Dimensions de la grille
    private static final int NB_LIGNES = 6;
    private static final int NB_COLONNES = 6;

    // Liste des véhicules présents sur la grille
    private ArrayList<Vehicule> vehicules;

    // Positions initiales des véhicules pour la réinitialisation
    private Map<Vehicule, PositionInitiale> positionsInitiales;

    /**
     * Constructeur de la grille.
     */
    public Grille() {
        vehicules = new ArrayList<>();
        positionsInitiales = new IdentityHashMap<>();
    }

    /**
     * Ajoute un véhicule à la grille.
     *
     * @param vehicule véhicule à ajouter
     * @throws IllegalArgumentException si le véhicule est invalide
     */
    public void ajouterVehicule(Vehicule vehicule) {

        if (vehicule == null) {
            throw new IllegalArgumentException("Véhicule invalide.");
        }

        if (vehicules.contains(vehicule)) {
            throw new IllegalArgumentException(
                    "Ce véhicule existe déjà.");
        }

        if (vehicule.getLongueur() != 2
                && vehicule.getLongueur() != 3) {
            throw new IllegalArgumentException(
                    "La longueur doit être 2 ou 3.");
        }

        if (vehicule.getDirection() == null) {
            throw new IllegalArgumentException(
                    "Direction invalide.");
        }

        if (!estPositionValide(vehicule,
                vehicule.getLigne(),
                vehicule.getColonne())) {
            throw new IllegalArgumentException(
                    "Le véhicule dépasse la grille.");
        }

        if (collisionAvecAutreVehicule(
                vehicule,
                vehicule.getLigne(),
                vehicule.getColonne())) {
            throw new IllegalArgumentException(
                    "Cette position est déjà occupée.");
        }

        vehicules.add(vehicule);

        positionsInitiales.put(
                vehicule,
                new PositionInitiale(
                        vehicule.getLigne(),
                        vehicule.getColonne()
                )
        );
    }

    /**
     * Retourne la liste des véhicules.
     *
     * @return liste non modifiable des véhicules
     */
    public ArrayList<Vehicule> getVehicules() {
        return new ArrayList<>(vehicules);
    }

    /**
     * Retourne le nombre de véhicules.
     *
     * @return nombre de véhicules
     */
    public int getNombreVehicules() {
        return vehicules.size();
    }

    /**
     * Vérifie si une case est à l'intérieur de la grille.
     *
     * @param ligne numéro de ligne
     * @param colonne numéro de colonne
     * @return true si la case est dans la grille
     */
    public boolean estDansGrille(int ligne, int colonne) {

        return ligne >= 0
                && ligne < NB_LIGNES
                && colonne >= 0
                && colonne < NB_COLONNES;
    }

    /**
     * Vérifie si une case est occupée par un véhicule.
     *
     * @param ligne ligne de la case
     * @param colonne colonne de la case
     * @return true si la case est occupée
     */
    public boolean estOccupee(int ligne, int colonne) {

        if (!estDansGrille(ligne, colonne)) {
            return false;
        }

        for (Vehicule v : vehicules) {

            for (int i = 0; i < v.getLongueur(); i++) {

                int l = v.getLigne();
                int c = v.getColonne();

                if (v.getDirection() == Direction.HORIZONTALE) {
                    c += i;
                } else {
                    l += i;
                }

                if (l == ligne && c == colonne) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Vérifie si toutes les cases occupées par un véhicule
     * restent à l'intérieur de la grille.
     *
     * @param vehicule véhicule à vérifier
     * @param ligne nouvelle ligne
     * @param colonne nouvelle colonne
     * @return true si la position est valide
     */
    private boolean estPositionValide(
            Vehicule vehicule, int ligne, int colonne) {

        if (vehicule.getDirection() == Direction.HORIZONTALE) {

            for (int i = 0; i < vehicule.getLongueur(); i++) {

                if (!estDansGrille(ligne, colonne + i)) {
                    return false;
                }
            }

        } else if (vehicule.getDirection() == Direction.VERTICALE) {

            for (int i = 0; i < vehicule.getLongueur(); i++) {

                if (!estDansGrille(ligne + i, colonne)) {
                    return false;
                }
            }

        } else {
            return false;
        }

        return true;
    }

    /**
     * Vérifie si la position proposée entre en collision
     * avec un autre véhicule.
     *
     * @param vehicule véhicule à déplacer
     * @param ligne nouvelle ligne
     * @param colonne nouvelle colonne
     * @return true si une collision est détectée
     */
    private boolean collisionAvecAutreVehicule(
            Vehicule vehicule, int ligne, int colonne) {

        for (int i = 0; i < vehicule.getLongueur(); i++) {

            int l = ligne;
            int c = colonne;

            if (vehicule.getDirection() == Direction.HORIZONTALE) {
                c += i;
            } else {
                l += i;
            }

            for (Vehicule autre : vehicules) {

                if (autre == vehicule) {
                    continue;
                }

                for (int j = 0; j < autre.getLongueur(); j++) {

                    int autreLigne = autre.getLigne();
                    int autreColonne = autre.getColonne();

                    if (autre.getDirection()
                            == Direction.HORIZONTALE) {
                        autreColonne += j;
                    } else {
                        autreLigne += j;
                    }

                    if (l == autreLigne && c == autreColonne) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Vérifie si un véhicule peut effectuer un déplacement.
     * Un déplacement positif va vers la droite ou vers le bas.
     * Un déplacement négatif va vers la gauche ou vers le haut.
     *
     * @param vehicule véhicule à déplacer
     * @param deplacement nombre de cases à parcourir
     * @return true si le déplacement est possible
     */
    public boolean peutDeplacer(
            Vehicule vehicule, int deplacement) {

        if (vehicule == null
                || !vehicules.contains(vehicule)
                || deplacement == 0) {
            return false;
        }

        if (Math.abs((long) deplacement) > 6) {
            return false;
        }

        int ligne = vehicule.getLigne();
        int colonne = vehicule.getColonne();

        int sens = Integer.signum(deplacement);

        for (int i = 0; i < Math.abs(deplacement); i++) {

            int nouvelleLigne = ligne;
            int nouvelleColonne = colonne;

            if (vehicule.getDirection()
                    == Direction.HORIZONTALE) {

                nouvelleColonne += sens;

            } else {

                nouvelleLigne += sens;
            }

            if (!estPositionValide(
                    vehicule, nouvelleLigne, nouvelleColonne)) {
                return false;
            }

            if (collisionAvecAutreVehicule(
                    vehicule, nouvelleLigne, nouvelleColonne)) {
                return false;
            }

            ligne = nouvelleLigne;
            colonne = nouvelleColonne;
        }

        return true;
    }

    /**
     * Effectue le déplacement d'un véhicule si celui-ci est possible.
     *
     * @param vehicule véhicule à déplacer
     * @param deplacement nombre de cases à parcourir
     * @return true si le véhicule a été déplacé
     */
    public boolean deplacerVehicule(
            Vehicule vehicule, int deplacement) {

        if (!peutDeplacer(vehicule, deplacement)) {
            return false;
        }

        if (vehicule.getDirection()
                == Direction.HORIZONTALE) {

            vehicule.setColonne(
                    vehicule.getColonne() + deplacement
            );

        } else {

            vehicule.setLigne(
                    vehicule.getLigne() + deplacement
            );
        }

        return true;
    }

    /**
     * Vérifie si la voiture rouge a atteint la sortie.
     *
     * @return true si la voiture rouge est à la sortie
     */
    public boolean estGagnee() {

        for (Vehicule v : vehicules) {

            if (v.getCouleur() != null
                    && v.getCouleur().equalsIgnoreCase("rouge")) {

                return v.getDirection()
                        == Direction.HORIZONTALE
                        && v.getColonne() + v.getLongueur()
                        == NB_COLONNES;
            }
        }

        return false;
    }

    /**
     * Réinitialise les positions de tous les véhicules.
     */
    public void reinitialiser() {

        for (Vehicule v : vehicules) {

            PositionInitiale position =
                    positionsInitiales.get(v);

            if (position != null) {

                v.setLigne(position.ligne);
                v.setColonne(position.colonne);
            }
        }
    }

    /**
     * Retire un véhicule de la grille.
     *
     * @param vehicule véhicule à retirer
     * @return true si le véhicule a été retiré
     */
    public boolean retirerVehicule(Vehicule vehicule) {

        if (vehicules.remove(vehicule)) {
            positionsInitiales.remove(vehicule);
            return true;
        }

        return false;
    }

    /**
     * Retourne le nombre de lignes.
     *
     * @return nombre de lignes
     */
    public int getNombreLignes() {
        return NB_LIGNES;
    }

    /**
     * Retourne le nombre de colonnes.
     *
     * @return nombre de colonnes
     */
    public int getNombreColonnes() {
        return NB_COLONNES;
    }

    /**
     * Classe interne qui conserve la position initiale
     * d'un véhicule.
     */
    private static class PositionInitiale {

        private int ligne;
        private int colonne;

        /**
         * Constructeur d'une position initiale.
         *
         * @param ligne ligne initiale
         * @param colonne colonne initiale
         */
        public PositionInitiale(int ligne, int colonne) {
            this.ligne = ligne;
            this.colonne = colonne;
        }
    }
}
