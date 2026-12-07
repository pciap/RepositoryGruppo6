/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

/**
 * FXML Controller class
 *
 * @author paolo
 */
public class MenuController implements Initializable {

    private final FinestraPrincipaleController finestra;

    public MenuController(FinestraPrincipaleController finestra) {
        this.finestra = finestra;
    }

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

@FXML
private void apriOccupazione(){

    System.out.println("Occupazione");
}

@FXML
private void apriNuovaPrenotazione(){

    System.out.println("Nuova Prenotazione");
}

@FXML
private void apriAule(){

    System.out.println("Aule");
}

@FXML
private void apriDocenti(){

    System.out.println("Docenti");

}
    
}
