package it.unisa.diem.softeng.prenotazioneaule.servizi;

/** @brief Conflitto con prenotazioni esistenti (IU3.1). */
public class ConflittoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ConflittoException(String messaggio) {
        super(messaggio);
    }
}