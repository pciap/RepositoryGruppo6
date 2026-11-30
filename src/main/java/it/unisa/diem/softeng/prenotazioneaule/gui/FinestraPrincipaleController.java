/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import javafx.scene.control.Label;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.BorderPane;

/**
 * FXML Controller class
 *
 * @author paolo
 */
public class FinestraPrincipaleController implements Initializable {
    
    @FXML private BorderPane radice;
    @FXML private Label ultimoSalvataggio;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }  
    
    @FXML private void tornaAlMenu(){
    
        System.out.println("Menu");
    }
    
    @FXML
    private void salva() {
    String ora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    ultimoSalvataggio.setText("Salvato alle " + ora);
    }
}
