
package vue;

import modele.Grille;
import modele.Vehicule;
import modele.Direction;
import modele.LecteurConfiguration;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Fenêtre principale du jeu Rush Hour.
 * Affiche la grille, les véhicules et permet leur déplacement.
 * Gère également le chronomètre, les coups et les boutons.
 *
 * @author Neville
 */
public class FenetreJeu extends Application {

    private String nomFichier;
    private Grille grilleModele;

    private TextField nbCoups;
    private TextField time;

    private int nombreCoups = 0;

    // Association entre chaque véhicule et son image
    private Map<Vehicule, ImageView> imagesVehicules =
            new IdentityHashMap<>();

    // Chronomètre
    private Thread threadChrono;
    private volatile boolean chronoActif = true;
    private volatile boolean chronoArrete = false;
    private volatile int secondesEcoulees = 0;

    // État de la partie
    private boolean partieGagnee = false;

    private static final int TAILLE_CASE = 60;

    private static final int GRILLE_X = 365;
    private static final int GRILLE_Y = 50;

    private static final int DECALAGE_X = 20;
    private static final int DECALAGE_Y = 70;

    /**
     * Constructeur utilisé pour choisir la configuration.
     *
     * @param nomFichier fichier de configuration
     */
    public FenetreJeu(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    /**
     * Constructeur par défaut.
     */
    public FenetreJeu() {
        this.nomFichier = "facile.txt";
    }

    @Override
    public void start(Stage primaryStage) {

        Pane root = new Pane();

        // Image de fond
        ImageView background =
                new ImageView(new Image("jaunenoir.gif"));

        background.setFitWidth(800);
        background.setFitHeight(600);

        // Grille
        ImageView grille =
                new ImageView(new Image("grille.gif"));

        grille.setFitWidth(400);
        grille.setFitHeight(500);

        grille.setLayoutX(GRILLE_X);
        grille.setLayoutY(GRILLE_Y);

        // Panneau d'informations
        VBox info = new VBox(45);

        info.setPrefHeight(500);
        info.setPrefWidth(300);
        info.setLayoutX(20);
        info.setLayoutY(50);
        info.setAlignment(Pos.CENTER);

        info.setStyle(
                "-fx-background-color: rgba(255,255,255,0.8);"
        );

        info.setPadding(new javafx.geometry.Insets(25));

        // Chronomètre
        time = new TextField("00:00");

        time.setPrefHeight(45);
        time.setAlignment(Pos.CENTER);
        time.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        time.setEditable(false);

        time.setStyle(
                "-fx-background-color: yellow;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-radius: 15;" +
                        "-fx-border-color: black;" +
                        "-fx-border-width: 2;"
        );

        // Nombre de coups
        nbCoups = new TextField("0");

        nbCoups.setPrefHeight(45);
        nbCoups.setAlignment(Pos.CENTER);
        nbCoups.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        nbCoups.setEditable(false);

        nbCoups.setStyle(
                "-fx-background-radius: 0;" +
                        "-fx-border-radius: 0;" +
                        "-fx-border-color: black;" +
                        "-fx-border-width: 3;"
        );

        Label sousText = new Label("Nombre de coups joué");

        sousText.setAlignment(Pos.CENTER);
        sousText.setMaxWidth(Double.MAX_VALUE);
        sousText.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
        );

        VBox groupeCoups = new VBox(5);

        groupeCoups.setAlignment(Pos.CENTER);
        groupeCoups.getChildren().addAll(nbCoups, sousText);

        // Bouton réinitialiser
        Button Reinitialiser = new Button("Réinitialiser");

        Reinitialiser.setPrefHeight(50);
        Reinitialiser.setAlignment(Pos.CENTER);
        Reinitialiser.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
        );

        Reinitialiser.setStyle(
                "-fx-background-radius: 15;" +
                        "-fx-border-radius: 15;" +
                        "-fx-border-color: black;" +
                        "-fx-border-width: 2;"
        );

        // Bouton retour au menu
        Button RetourAuMenu = new Button("Retour au menu");

        RetourAuMenu.setPrefHeight(50);
        RetourAuMenu.setAlignment(Pos.CENTER);
        RetourAuMenu.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
        );

        RetourAuMenu.setStyle(
                "-fx-background-radius: 15;" +
                        "-fx-border-radius: 15;" +
                        "-fx-border-color: black;" +
                        "-fx-border-width: 2;"
        );

        info.getChildren().addAll(
                time,
                groupeCoups,
                Reinitialiser,
                RetourAuMenu
        );

        root.getChildren().addAll(background, grille);

        // Charger la configuration
        try {

            grilleModele =
                    LecteurConfiguration.charger(nomFichier);

            afficherVehicules(root);

        } catch (IOException | IllegalArgumentException e) {

            System.out.println(
                    "Erreur de chargement : " + e.getMessage()
            );

            e.printStackTrace();
        }

        root.getChildren().add(info);

        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("RushHour!");

        Image icon = new Image(
                Path.of(
                        System.getProperty("user.dir"),
                        "resources",
                        "icone.png"
                ).toUri().toString()
        );

        primaryStage.getIcons().add(icon);

        primaryStage.setScene(scene);
        primaryStage.show();

        // Action du bouton réinitialiser
        Reinitialiser.setOnAction(event ->
                reinitialiserPartie()
        );

        // Action du bouton retour au menu
        RetourAuMenu.setOnAction(event -> {

            arreterChronometre();

            try {
                new Menu().start(primaryStage);
            } catch (Exception e) {
                System.out.println(
                        "Erreur lors du retour au menu : "
                                + e.getMessage()
                );
                e.printStackTrace();
            }
        });

        // Démarrer le chronomètre
        demarrerChronometre();

        // Arrêter le chronomètre si la fenêtre est fermée
        primaryStage.setOnCloseRequest(event ->
                arreterChronometre()
        );
    }

    /**
     * Crée l'image correspondant au véhicule.
     *
     * @param vehicule véhicule à afficher
     * @return image du véhicule
     */
    private ImageView creerImageVehicule(Vehicule vehicule) {

        String type = vehicule.getLongueur() == 2
                ? "auto" : "camion";

        String direction =
                vehicule.getDirection() == Direction.HORIZONTALE
                        ? "H" : "V";

        String couleur =
                vehicule.getCouleur().toLowerCase();

        String nomImage =
                type + "_" + direction + "_" + couleur + ".gif";

        Path chemin = Path.of(
                System.getProperty("user.dir"),
                "resources",
                nomImage
        );

        Image image =
                new Image(chemin.toUri().toString());

        ImageView imageView = new ImageView(image);

        if (vehicule.getDirection()
                == Direction.HORIZONTALE) {

            imageView.setFitWidth(
                    vehicule.getLongueur() * TAILLE_CASE
            );

            imageView.setFitHeight(TAILLE_CASE);

        } else {

            imageView.setFitWidth(TAILLE_CASE);

            imageView.setFitHeight(
                    vehicule.getLongueur() * TAILLE_CASE
            );
        }

        imageView.setPreserveRatio(false);

        return imageView;
    }

    /**
     * Affiche les véhicules sur la grille.
     *
     * @param root panneau principal
     */
    private void afficherVehicules(Pane root) {

        imagesVehicules.clear();

        for (Vehicule vehicule :
                grilleModele.getVehicules()) {

            ImageView image = creerImageVehicule(vehicule);

            mettreAJourPosition(image, vehicule);

            configurerDeplacement(image, vehicule);

            imagesVehicules.put(vehicule, image);

            root.getChildren().add(image);
        }
    }

    /**
     * Configure le glisser-déplacer d'un véhicule.
     *
     * @param image image du véhicule
     * @param vehicule véhicule associé
     */
    private void configurerDeplacement(
            ImageView image, Vehicule vehicule) {

        final double[] positionInitiale = new double[2];
        final double[] sourisInitiale = new double[2];

        image.setOnMousePressed(event -> {

            if (partieGagnee) {
                return;
            }

            positionInitiale[0] = image.getLayoutX();
            positionInitiale[1] = image.getLayoutY();

            sourisInitiale[0] = event.getSceneX();
            sourisInitiale[1] = event.getSceneY();

            image.toFront();
        });

        image.setOnMouseDragged(event -> {

            if (partieGagnee) {
                return;
            }

            double deplacementX =
                    event.getSceneX() - sourisInitiale[0];

            double deplacementY =
                    event.getSceneY() - sourisInitiale[1];

            if (vehicule.getDirection()
                    == Direction.HORIZONTALE) {

                image.setLayoutX(
                        positionInitiale[0] + deplacementX
                );

            } else {

                image.setLayoutY(
                        positionInitiale[1] + deplacementY
                );
            }
        });

        image.setOnMouseReleased(event -> {

            if (partieGagnee) {
                return;
            }

            double deplacementPixels;

            if (vehicule.getDirection()
                    == Direction.HORIZONTALE) {

                deplacementPixels =
                        image.getLayoutX() - positionInitiale[0];

            } else {

                deplacementPixels =
                        image.getLayoutY() - positionInitiale[1];
            }

            int deplacementCases = (int) Math.round(
                    deplacementPixels / TAILLE_CASE
            );

            if (deplacementCases == 0) {

                image.setLayoutX(positionInitiale[0]);
                image.setLayoutY(positionInitiale[1]);

                return;
            }

            if (grilleModele.peutDeplacer(
                    vehicule, deplacementCases)) {

                boolean reussi =
                        grilleModele.deplacerVehicule(
                                vehicule, deplacementCases
                        );

                if (reussi) {

                    nombreCoups++;

                    nbCoups.setText(
                            String.valueOf(nombreCoups)
                    );

                    mettreAJourPosition(image, vehicule);

                    verifierVictoire();
                    return;
                }
            }

            // Mouvement impossible
            image.setLayoutX(positionInitiale[0]);
            image.setLayoutY(positionInitiale[1]);
        });
    }

    /**
     * Met à jour la position graphique d'un véhicule.
     *
     * @param image image du véhicule
     * @param vehicule véhicule associé
     */
    private void mettreAJourPosition(
            ImageView image, Vehicule vehicule) {

        double x = GRILLE_X + DECALAGE_X
                + vehicule.getColonne() * TAILLE_CASE;

        double y = GRILLE_Y + DECALAGE_Y
                + vehicule.getLigne() * TAILLE_CASE;

        image.setLayoutX(x);
        image.setLayoutY(y);
    }

    /**
     * Réinitialise la partie et le chronomètre.
     */
    private void reinitialiserPartie() {

        if (grilleModele == null) {
            return;
        }

        // Restaurer les positions initiales
        grilleModele.reinitialiser();

        // Replacer toutes les images
        for (Map.Entry<Vehicule, ImageView> entree :
                imagesVehicules.entrySet()) {

            mettreAJourPosition(
                    entree.getValue(),
                    entree.getKey()
            );
        }

        // Remettre le compteur à zéro
        nombreCoups = 0;
        nbCoups.setText("0");

        // Réinitialiser la victoire
        partieGagnee = false;

        // Réinitialiser et redémarrer le chronomètre
        secondesEcoulees = 0;
        chronoActif = true;

        time.setText("00:00");
    }

    /**
     * Démarre un Thread qui actualise le chronomètre.
     */
    private void demarrerChronometre() {

        chronoArrete = false;
        chronoActif = true;

        threadChrono = new Thread(() -> {

            while (!chronoArrete) {

                try {
                    Thread.sleep(1000);

                } catch (InterruptedException e) {
                    if (chronoArrete) {
                        break;
                    }
                }

                if (chronoActif && !chronoArrete) {

                    secondesEcoulees++;

                    Platform.runLater(() -> {

                        if (time != null) {
                            actualiserAffichageTemps();
                        }
                    });
                }
            }
        });

        threadChrono.setDaemon(true);
        threadChrono.start();
    }

    /**
     * Actualise l'affichage du chronomètre.
     */
    private void actualiserAffichageTemps() {

        int minutes = secondesEcoulees / 60;
        int secondes = secondesEcoulees % 60;

        time.setText(
                String.format("%02d:%02d", minutes, secondes)
        );
    }

    /**
     * Arrête le Thread du chronomètre.
     */
    private void arreterChronometre() {

        chronoActif = false;
        chronoArrete = true;

        if (threadChrono != null) {
            threadChrono.interrupt();
        }
    }

    /**
     * Vérifie si la partie est gagnée.
     */
    private void verifierVictoire() {

        if (grilleModele.estGagnee() && !partieGagnee) {

            partieGagnee = true;

            // Arrêter le chronomètre
            chronoActif = false;

            Platform.runLater(() -> {

                Alert message = new Alert(
                        Alert.AlertType.INFORMATION
                );

                message.setTitle("Rush Hour");
                message.setHeaderText("Félicitations !");
                message.setContentText(
                        "Vous avez réussi à faire sortir "
                                + "la voiture rouge !\n\n"
                                + "Nombre de coups : " + nombreCoups
                                + "\nTemps : " + time.getText()
                );

                message.showAndWait();
            });
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
