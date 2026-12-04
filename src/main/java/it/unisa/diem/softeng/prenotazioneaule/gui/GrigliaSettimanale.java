/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.function.BiConsumer;
import javafx.scene.layout.GridPane;

/**
 *
 * @author paolo
 * @brief Griglia lunedì-venerdì × fasce 8:30-18:30, usata da Occupazione
 *         e da Nuova prenotazione (IU2.3, IU2.4).
 */
public class GrigliaSettimanale extends GridPane {
    
     private LocalDate lunedi;

    /** @brief Crea la griglia vuota; la settimana si sceglie con mostraSettimana. */
    public GrigliaSettimanale() {
    }

    /** @brief Il lunedì della settimana mostrata. */
    public LocalDate getLunedi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Porta la griglia sulla settimana che contiene il giorno dato (IU2.4). */
    public void mostraSettimana(LocalDate giorno) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Pulsante «: settimana precedente (IU2.4). */
    public void settimanaPrecedente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Pulsante »: settimana successiva (IU2.4). */
    public void settimanaSuccessiva() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Svuota tutte le caselle. */
    public void svuota() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Scrive il testo nella casella del giorno e dell'ora; occupata = colorata (IU2.3). */
    public void scriviCasella(LocalDate giorno, LocalTime inizio, String testo, boolean occupata) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Azione da eseguire quando l'operatore clicca una casella (giorno, ora di inizio). */
    public void setOnCasellaCliccata(BiConsumer<LocalDate, LocalTime> azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Azione da eseguire quando cambia la settimana mostrata. */
    public void setOnSettimanaCambiata(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }
    
}
