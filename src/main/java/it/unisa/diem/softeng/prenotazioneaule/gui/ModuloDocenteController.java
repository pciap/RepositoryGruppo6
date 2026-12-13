/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import it.unisa.diem.softeng.prenotazioneaule.servizi.OperazioneNonValidaException;
import javafx.stage.Stage;

/**
 *
 * @author paolo
 * @brief Modulo di inserimento e modifica di un docente (UC5, UC6).
 */
public class ModuloDocenteController {

    @FXML
    private TextField campoEmail, campoNome, campoCognome;

    @FXML
    private Label messaggio;

    private final GestoreDocenti gestoreDocenti;
    private Docente docente;   // null = nuovo docente
    /**
     * @brief Crea il controller del modulo di inserimento e modifica docente.
     * @param gestoreDocenti servizio per registrare o aggiornare il docente
     */
    public ModuloDocenteController(GestoreDocenti gestoreDocenti) {
        this.gestoreDocenti = gestoreDocenti;
    }

    /**
     * @brief Riempie il modulo con i dati del docente da modificare.
     */
    public void precompila(Docente docente) {
        this.docente = docente;
        campoEmail.setText(docente.getEmail());
        campoNome.setText(docente.getNome());
        campoCognome.setText(docente.getCognome());
    }

    /**
     * @brief Il docente inserito o modificato; null se si è annullato un
     * inserimento (FI3.14).
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Inserisce o modifica il docente; se una regola è violata mostra
     * l'errore (IU3.1).
     */
    @FXML
    private void conferma() {
        try {
            if (docente == null) {
                docente = gestoreDocenti.inserisci(campoEmail.getText(),
                        campoNome.getText(), campoCognome.getText());
            } else {
                gestoreDocenti.modifica(docente, campoEmail.getText(),
                        campoNome.getText(), campoCognome.getText());
            }
            ((Stage) messaggio.getScene().getWindow()).close();
        } catch (OperazioneNonValidaException e) {
            messaggio.setText(e.getMessage());
        }
    }

    @FXML
    private void annulla() {
        ((Stage) messaggio.getScene().getWindow()).close();
    }
}
