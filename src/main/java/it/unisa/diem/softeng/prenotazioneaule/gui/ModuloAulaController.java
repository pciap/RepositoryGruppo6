/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.OperazioneNonValidaException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @author paolo
 * @brief Modulo di inserimento e modifica di un'aula (UC1, UC2).
 */
public class ModuloAulaController {

    @FXML private TextField campoCodice;
    @FXML private TextField campoNome;
    @FXML private TextField campoEdificio;
    @FXML private TextField campoPiano;
    @FXML private TextField campoCapienza;
    @FXML private Label messaggio;

    private final GestoreAule gestoreAule;
    private Aula aula;   // null = nuova aula

    /**
     * @brief Crea il controller del modulo aula.
     * @param gestoreAule servizio per la gestione delle aule
     */
    public ModuloAulaController(GestoreAule gestoreAule) {
        this.gestoreAule = gestoreAule;
    }

    /**
     * @brief Riempie il modulo con i dati dell'aula da modificare.
     * @param aula aula esistente da modificare
     */
    public void precompila(Aula aula) {
        this.aula = aula;
        campoCodice.setText(aula.getCodice());
        campoNome.setText(aula.getNome());
        campoEdificio.setText(aula.getEdificio());
        campoPiano.setText(String.valueOf(aula.getPiano()));
        campoCapienza.setText(String.valueOf(aula.getCapienza()));
    }

    /**
     * @brief Inserisce o modifica l'aula; se una regola è violata mostra l'errore (IU3.1).
     */
    @FXML
    private void conferma() {
        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(campoPiano.getText().trim());
            capienza = Integer.parseInt(campoCapienza.getText().trim());
        } catch (NumberFormatException e) {
            messaggio.setText("Piano e capienza devono essere numeri interi");
            return;
        }
        try {
            if (aula == null) {
                gestoreAule.inserisci(campoCodice.getText(), campoNome.getText(),
                        campoEdificio.getText(), piano, capienza);
            } else {
                gestoreAule.modifica(aula, campoCodice.getText(), campoNome.getText(),
                        campoEdificio.getText(), piano, capienza);
            }
            chiudi();
        } catch (OperazioneNonValidaException e) {
            messaggio.setText(e.getMessage());
        }
    }

    /**
     * @brief Chiude il modulo senza salvare modifiche.
     */
    @FXML
    private void annulla() {
        chiudi();
    }

    private void chiudi() {
        ((Stage) messaggio.getScene().getWindow()).close();
    }
}