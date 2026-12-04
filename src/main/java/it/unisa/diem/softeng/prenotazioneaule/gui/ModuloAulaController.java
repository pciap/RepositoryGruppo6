/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import javafx.fxml.FXML;

/**
 *
 * @author paolo
 * @brief Modulo di inserimento e modifica di un'aula (UC1, UC2). */
public class ModuloAulaController {

    private final GestoreAule gestoreAule;
    private Aula aula;   // null = nuova aula

    public ModuloAulaController(GestoreAule gestoreAule) {
        this.gestoreAule = gestoreAule;
    }

    /** @brief Riempie il modulo con i dati dell'aula da modificare. */
    public void precompila(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Inserisce o modifica l'aula; se una regola è violata mostra l'errore (IU3.1). */
    @FXML
    private void conferma() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
