/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import javafx.fxml.FXML;

/**
 *
 * @author paolo
 * @brief Modulo di inserimento e modifica di un docente (UC5, UC6). */
public class ModuloDocenteController {

    private final GestoreDocenti gestoreDocenti;
    private Docente docente;   // null = nuovo docente

    public ModuloDocenteController(GestoreDocenti gestoreDocenti) {
        this.gestoreDocenti = gestoreDocenti;
    }

    /** @brief Riempie il modulo con i dati del docente da modificare. */
    public void precompila(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Inserisce o modifica il docente; se una regola è violata mostra l'errore (IU3.1). */
    @FXML
    private void conferma() {
        throw new UnsupportedOperationException("Da implementare");
    }
}

