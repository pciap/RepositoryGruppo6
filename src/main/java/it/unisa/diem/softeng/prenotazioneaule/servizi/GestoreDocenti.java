package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import java.util.List;

/**
 * @brief Regole e operazioni sui docenti (FI2.1-FI2.5, ED2.2).
 */
public class GestoreDocenti {

    private final Archivio archivio;

    public GestoreDocenti(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Inserisce un nuovo docente; rifiuta un'e-mail già usata (FI2.1,
     * ED2.2).
     */
    public Docente inserisci(String email, String nome, String cognome)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica tutti i dati di un docente, e-mail compresa (FI2.2).
     */
    public void modifica(Docente docente, String email, String nome, String cognome)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Numero di prenotazioni del docente, per la conferma di
     * cancellazione (IU3.2).
     */
    public int contaPrenotazioni(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella il docente e tutte le sue prenotazioni (FI2.3).
     */
    public void cancella(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Tutti i docenti, per cognome e poi per nome (FI2.4).
     */
    public List<Docente> elenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief I docenti il cui cognome o e-mail contiene il testo (FI2.5).
     */
    public List<Docente> cerca(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
