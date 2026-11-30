
package it.unisa.diem.softeng.prenotazioneaule.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 *
 * @author paolo
 * @brief Punto di avvio dell'App
 */
public class App extends Application {
    
    public static void main(String[] args){
    
        launch(args);
    
    }
    
    @Override
    public void start(Stage finestra) throws Exception{
        
        FXMLLoader loader =new FXMLLoader(getClass().getResource("FinestraPrincipale.fxml"));
        Parent root = loader.load();
        finestra.setScene(new Scene(root, 1000, 700));
        finestra.setTitle("App Prenotazioni Aule");
        finestra.show();
    
    
    }   
}
