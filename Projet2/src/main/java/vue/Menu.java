
package vue;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Fenêtre du menu principal de Rush Hour.
 * Permet au joueur de choisir une difficulté.
 *
 * @author Neville
 */
public class Menu extends Application {

    @Override
    public void start(Stage primaryStage) {

        VBox root = new VBox(40);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: darkblue;");

        ImageView logo = new ImageView(new Image("logo.gif"));

        HBox options = new HBox(40);
        options.setAlignment(Pos.CENTER);

        // Niveau difficile
        VBox diff = new VBox(4);
        diff.setAlignment(Pos.CENTER);

        ImageView difficile = new ImageView(
                new Image("mini_diff.png")
        );

        Label hard = new Label("Difficile");
        hard.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        hard.setTextFill(Color.WHITE);

        diff.getChildren().addAll(difficile, hard);

        // Niveau facile
        VBox fac = new VBox(4);
        fac.setAlignment(Pos.CENTER);

        ImageView facile = new ImageView(
                new Image("mini_facile.png")
        );

        Label easy = new Label("Facile");
        easy.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        easy.setTextFill(Color.WHITE);

        fac.getChildren().addAll(facile, easy);

        // Niveau moyen
        VBox moy = new VBox(4);
        moy.setAlignment(Pos.CENTER);

        ImageView moyen = new ImageView(
                new Image("mini_moyen.png")
        );

        Label medium = new Label("Moyen");
        medium.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        medium.setTextFill(Color.WHITE);

        moy.getChildren().addAll(moyen, medium);

        // Rendre les niveaux cliquables
        fac.setOnMouseClicked(e ->
                ouvrirJeu(primaryStage, "facile.txt")
        );

        moy.setOnMouseClicked(e ->
                ouvrirJeu(primaryStage, "moyen.txt")
        );

        diff.setOnMouseClicked(e ->
                ouvrirJeu(primaryStage, "difficile.txt")
        );

        // Curseur de souris
        fac.setStyle("-fx-cursor: hand;");
        moy.setStyle("-fx-cursor: hand;");
        diff.setStyle("-fx-cursor: hand;");

        options.getChildren().addAll(fac, moy, diff);

        root.getChildren().addAll(logo, options);

        Scene scene = new Scene(root, 600, 400);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Rush Hour par Un Ancien");
        primaryStage.show();
    }

    /**
     * Ouvre la fenêtre du jeu avec la configuration choisie.
     *
     * @param menu fenêtre du menu
     * @param fichier nom du fichier de configuration
     */
    private void ouvrirJeu(Stage menu, String fichier) {

        try {

            FenetreJeu fenetre = new FenetreJeu(fichier);
            fenetre.start(menu);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
