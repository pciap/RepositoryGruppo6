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
    /**
     * @brief Crea il controller del menu principale.
     * @param finestra controller della finestra principale per aprire le schermate
     */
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
    private void apriOccupazione() {

        finestra.apri("Occupazione.fxml");
    }

    @FXML
    private void apriNuovaPrenotazione() {

        finestra.apri("NuovaPrenotazione.fxml");
    }

    @FXML
    private void apriAule() {

        finestra.apri("Aule.fxml");
    }

    @FXML
    private void apriDocenti() {

        finestra.apri("Docenti.fxml");

    }

}
