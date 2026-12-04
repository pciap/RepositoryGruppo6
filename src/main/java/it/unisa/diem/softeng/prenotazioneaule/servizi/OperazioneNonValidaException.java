package it.unisa.diem.softeng.prenotazioneaule.servizi;

/** @brief Operazione rifiutata perché viola una regola, es. codice già usato
 * (IU3.1). */
public class OperazioneNonValidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public OperazioneNonValidaException(String messaggio) {
        super(messaggio);
    }
}