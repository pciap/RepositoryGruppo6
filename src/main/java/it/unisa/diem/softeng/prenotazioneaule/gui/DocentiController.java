/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

/**
 *
 * @author paolo
 * @brief Schermata Gestisci docenti: elenco, ricerca, nuovo, modifica, cancella (UC5-UC8). */
public class DocentiController implements Aggiornabile {

    private final GestoreDocenti gestoreDocenti;
    private final FinestraPrincipaleController finestra;
    private final ObservableList<Docente> docenti = FXCollections.observableArrayList();

    public DocentiController(GestoreDocenti gestoreDocenti, FinestraPrincipaleController finestra) {
        this.gestoreDocenti = gestoreDocenti;
        this.finestra = finestra;
    }

    /** @brief Ricarica l'elenco dei docenti, per cognome e nome (FI2.4). */
    @Override
    public void aggiorna() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Cerca per cognome o e-mail (FI2.5). */
    @FXML
    private void cerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo per un nuovo docente (UC5). */
    @FXML
    private void nuovo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo con i dati del docente selezionato (UC6). */
    @FXML
    private void modifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Chiede conferma con il numero di prenotazioni e cancella il docente (UC7, IU3.2). */
    @FXML
    private void cancella() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre l'occupazione settimanale del docente selezionato (IU1.3). */
    @FXML
    private void apriOccupazione() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
