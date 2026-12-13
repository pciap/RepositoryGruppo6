package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import java.util.List;
import java.util.Collections;

/** @brief Prenotazione rifiutata perché si sovrappone ad altre (FI3.6-FI3.9). */
public class ConflittoException extends OperazioneNonValidaException {

    private static final long serialVersionUID = 1L;
    private final List<Prenotazione> conflitti;
    /**
     * @brief Crea l'eccezione con il messaggio di errore e l'elenco delle prenotazioni in conflitto.
     * @param messaggio descrizione del conflitto
     * @param conflitti elenco delle prenotazioni in conflitto
     */
    public ConflittoException(String messaggio, List<Prenotazione> conflitti) {
        super(messaggio);
        this.conflitti = conflitti;
    }

    /**
     * @brief Le prenotazioni in conflitto, da mostrare all'operatore (FI3.9).
     * @return La lista non modificabile delle prenotazioni in conflitto.
     */
    public List<Prenotazione> getConflitti() {
        return Collections.unmodifiableList(conflitti);
    }
}