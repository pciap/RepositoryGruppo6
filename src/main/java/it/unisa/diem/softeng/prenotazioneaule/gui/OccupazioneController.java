/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import it.unisa.diem.softeng.prenotazioneaule.servizi.RicercaDisponibilita;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author paolo
* @brief Schermata Visualizza occupazione: settimana di un'aula o di un docente (UC18). */
public class OccupazioneController implements Aggiornabile {

    private final RicercaDisponibilita ricerca;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final GestoreDocenti gestoreDocenti;
    private final GestoreAule gestoreAule;
    private final FinestraPrincipaleController finestra;
    private final GrigliaSettimanale griglia = new GrigliaSettimanale();

    public OccupazioneController(RicercaDisponibilita ricerca, GestorePrenotazioni gestorePrenotazioni,
            GestoreDocenti gestoreDocenti, GestoreAule gestoreAule, FinestraPrincipaleController finestra) {
        this.ricerca = ricerca;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreDocenti = gestoreDocenti;
        this.gestoreAule = gestoreAule;
        this.finestra = finestra;
    }

    /** @brief Mostra l'occupazione settimanale di un'aula (FI1.6, FI3.11). */
    public void mostraAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Mostra l'occupazione settimanale di un docente (IU1.3, FI3.11). */
    public void mostraDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Ricarica le prenotazioni della settimana mostrata. */
    @Override
    public void aggiorna() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Casella libera: nuova prenotazione; casella occupata: Modifica o Cancella (FI3.17, FI3.18). */
    private void casellaCliccata(LocalDate giorno, LocalTime inizio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
