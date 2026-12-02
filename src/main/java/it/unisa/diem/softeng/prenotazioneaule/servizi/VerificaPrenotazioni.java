package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import java.time.Clock;
import java.util.Collection;
import java.util.List;

/** @brief Controlla che le prenotazioni non siano passate e non si
 * sovrappongano (UC13). */
public class VerificaPrenotazioni {

    private final Archivio archivio;
    private final Clock orologio;

    public VerificaPrenotazioni(Archivio archivio, Clock orologio) {
        this.archivio = archivio;
        this.orologio = orologio;
    }

    /** @brief Rifiuta una fascia il cui inizio è già passato (ED3.6). */
    public void verificaNonPassata(FasciaOraria fascia)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Rifiuta le candidate passate o in conflitto con l'archivio,
     * escluse quelle da ignorare;
     * i conflitti arrivano tutti insieme in una ConflittoException
     * (FI3.6-FI3.9). */
    public void verifica(List<Prenotazione> candidate,
            Collection<Prenotazione> daIgnorare)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}