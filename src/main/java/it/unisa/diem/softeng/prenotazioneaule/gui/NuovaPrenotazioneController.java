/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import it.unisa.diem.softeng.prenotazioneaule.servizi.RicercaDisponibilita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;

/**
 *
 * @author paolo
 * @brief Schermata Nuova prenotazione: fasce dalla griglia, aule libere, scelta dell'aula (UC9). */
public class NuovaPrenotazioneController {

    private final RicercaDisponibilita ricerca;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final GestoreDocenti gestoreDocenti;
    private final GestoreAule gestoreAule;
    private final GrigliaSettimanale griglia = new GrigliaSettimanale();
    private final List<FasciaOraria> fasceScelte = new ArrayList<>();
    private final Map<FasciaOraria, Aula> auleScelte = new HashMap<>();

    public NuovaPrenotazioneController(RicercaDisponibilita ricerca, GestorePrenotazioni gestorePrenotazioni,
            GestoreDocenti gestoreDocenti, GestoreAule gestoreAule) {
        this.ricerca = ricerca;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreDocenti = gestoreDocenti;
        this.gestoreAule = gestoreAule;
    }

    /** @brief Arrivando dall'occupazione di un docente: fascia già selezionata e docente già scelto (FI3.17). */
    public void preimposta(FasciaOraria fascia, Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Seleziona o deseleziona una casella; caselle consecutive formano una fascia (IU2.6). */
    private void casellaCliccata(LocalDate giorno, LocalTime inizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Cerca le aule libere per ogni fascia scelta, con data di termine e filtri (FI3.1, FI3.2). */
    @FXML
    private void cerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Sceglie l'aula per una fascia, anche diversa da quella delle altre (FI3.3, FI3.19). */
    private void scegliAula(FasciaOraria fascia, Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo della prenotazione con fasce, aule e data di termine (UC10). */
    @FXML
    private void prenota() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
