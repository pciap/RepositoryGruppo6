/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import java.time.LocalDate;
import java.util.Map;
import javafx.fxml.FXML;

/**
 *
 * @author paolo
 * @brief Modulo della prenotazione, in sovrimpressione: nuova o modifica (UC10, UC14, IU2.5). */
public class ModuloPrenotazioneController {

    private final GestorePrenotazioni gestorePrenotazioni;
    private final GestoreDocenti gestoreDocenti;
    private final GestoreAule gestoreAule;
    private Prenotazione daModificare;   // null = nuova prenotazione

    public ModuloPrenotazioneController(GestorePrenotazioni gestorePrenotazioni, GestoreDocenti gestoreDocenti,
            GestoreAule gestoreAule) {
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreDocenti = gestoreDocenti;
        this.gestoreAule = gestoreAule;
    }

    /** @brief Nuova prenotazione: un'aula per ogni fascia; dataFine null = singola (UC10). */
    public void precompila(Map<FasciaOraria, Aula> scelte, LocalDate dataFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Modifica: riempie il modulo con i dati della prenotazione (UC14). */
    public void precompila(Prenotazione p) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo docente per un docente non ancora in archivio (FI3.14). */
    @FXML
    private void nuovoDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Conferma; se rifiutata mostra la regola violata o le prenotazioni in conflitto (FI3.9). */
    @FXML
    private void conferma() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
