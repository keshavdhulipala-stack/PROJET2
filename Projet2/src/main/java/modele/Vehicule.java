package modele;

/**
 * @author Neville
 */

/**
 * Représente un véhicule dans le jeu Rush Hour.
 */
public class Vehicule {

    private String couleur;
    private int longueur;
    private int colonne;
    private int ligne;
    private Direction direction;

    /**
     * Constructeur d'un véhicule.
     *
     * @param couleur couleur du véhicule
     * @param longueur longueur du véhicule (2 ou 3)
     * @param colonne colonne de départ
     * @param ligne ligne de départ
     * @param direction orientation du véhicule
     */
    public Vehicule(String couleur, int longueur, int colonne,
                    int ligne, Direction direction) {
        this.couleur = couleur;
        this.longueur = longueur;
        this.colonne = colonne;
        this.ligne = ligne;
        this.direction = direction;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public int getLongueur() {
        return longueur;
    }

    public void setLongueur(int longueur) {
        this.longueur = longueur;
    }

    public int getColonne() {
        return colonne;
    }

    public void setColonne(int colonne) {
        this.colonne = colonne;
    }

    public int getLigne() {
        return ligne;
    }

    public void setLigne(int ligne) {
        this.ligne = ligne;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}