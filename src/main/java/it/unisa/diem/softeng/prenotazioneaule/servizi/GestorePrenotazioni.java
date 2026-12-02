package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.SerieRicorrente;
import java.time.LocalDate;
import java.util.List;

/** @brief Inserisce, modifica e cancella prenotazioni: tutte o nessuna
 * (FI3.4-FI3.15, FI3.19). */
public class GestorePrenotazioni {

    private final Archivio archivio;
    private final VerificaPrenotazioni verifica;

    public GestorePrenotazioni(Archivio archivio, VerificaPrenotazioni verifica) {
        this.archivio = archivio;
        this.verifica = verifica;
    }

    /** @brief Inserisce prenotazioni singole, una per fascia scelta (FI3.4). */
    public void inserisci(List<Prenotazione> candidate)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Crea un'unica serie con le occorrenze settimanali di ogni
     * prima prenotazione fino a dataFine e le inserisce tutte o nessuna
     * (FI3.5, FI3.8, FI3.19). */
    public List<Prenotazione> inserisciRicorrente(List<Prenotazione> prime,
            LocalDate dataFine)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Sostituisce i dati di p con quelli di nuova, se la nuova
     * fascia è libera (FI3.10). */
    public void modifica(Prenotazione p, Prenotazione nuova)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Applica la modifica solo alle occorrenze scelte di una serie
     * (FI3.15). */
    public void modificaOccorrenze(List<Prenotazione> occorrenze,
            Prenotazione modello)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Cancella una singola prenotazione (FI3.12). */
    public void cancella(Prenotazione p) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Le occorrenze della serie a partire dalla data indicata
     * (FI3.13). */
    public List<Prenotazione> occorrenzeDa(SerieRicorrente serie,
            LocalDate da) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Cancella le occorrenze della serie a partire dalla data
     * indicata (FI3.13). */
    public void cancellaOccorrenzeDa(SerieRicorrente serie, LocalDate da) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
