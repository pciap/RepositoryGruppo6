package it.unisa.diem.softeng.prenotazioneaule.servizi;

/** @brief Operazione rifiutata perché viola una regola, es. codice già usato
 * (IU3.1). */
public class OperazioneNonValidaException extends Exception {

    private static final long serialVersionUID = 1L;
    /**
     * @brief Crea l'eccezione con il messaggio che descrive la regola violata.
     * @param messaggio descrizione dell'errore
     */
    public OperazioneNonValidaException(String messaggio) {
        super(messaggio);
    }
}