/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

/**
 *
 * @author paolo
 
* @brief Schermata Gestisci aule: elenco, ricerca, nuova, modifica, cancella (UC1-UC4). */
public class AuleController implements Aggiornabile {

    private final GestoreAule gestoreAule;
    private final FinestraPrincipaleController finestra;
    private final ObservableList<Aula> aule = FXCollections.observableArrayList();

    public AuleController(GestoreAule gestoreAule, FinestraPrincipaleController finestra) {
        this.gestoreAule = gestoreAule;
        this.finestra = finestra;
    }

    /** @brief Ricarica l'elenco delle aule, ordinato per codice (FI1.4). */
    @Override
    public void aggiorna() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Applica i criteri di ricerca inseriti (FI1.5). */
    @FXML
    private void cerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo per una nuova aula (UC1). */
    @FXML
    private void nuova() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo con i dati dell'aula selezionata (UC2). */
    @FXML
    private void modifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Chiede conferma con il numero di prenotazioni e cancella l'aula (UC3, IU3.2). */
    @FXML
    private void cancella() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre l'occupazione settimanale dell'aula selezionata (FI1.6). */
    @FXML
    private void apriOccupazione() {
        throw new UnsupportedOperationException("Da implementare");
    }
}