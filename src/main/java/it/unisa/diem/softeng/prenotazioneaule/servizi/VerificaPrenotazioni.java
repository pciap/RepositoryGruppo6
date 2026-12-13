package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @brief Controlla che le prenotazioni non siano passate e non si sovrappongano
 * (UC13).
 */
public class VerificaPrenotazioni {

    private final Archivio archivio;
    private final Clock orologio;
    /**
     * @brief Crea il verificatore di prenotazioni con l'archivio e l'orologio indicati.
     * @param archivio l'archivio contenente le prenotazioni esistenti
     * @param orologio orologio usato per controllare che la fascia non sia già passata
     */
    public VerificaPrenotazioni(Archivio archivio, Clock orologio) {
        this.archivio = archivio;
        this.orologio = orologio;
    }

    /**
     * @brief Rifiuta una fascia il cui inizio è già passato (ED3.6).
     */
    public void verificaNonPassata(FasciaOraria fascia) throws OperazioneNonValidaException {
        LocalDateTime inizio = LocalDateTime.of(fascia.getData(), fascia.getInizio());
        if (inizio.isBefore(LocalDateTime.now(orologio))) {
            throw new OperazioneNonValidaException("La prenotazione del " + fascia + " inizia nel passato.");
        }

    }

    /**
     * @brief Rifiuta le candidate passate o in conflitto con l'archivio,
     * escluse quelle da ignorare; i conflitti arrivano tutti insieme in una
     * ConflittoException (FI3.6-FI3.9).
     */
    public void verifica(List<Prenotazione> candidate, Collection<Prenotazione> daIgnorare) throws OperazioneNonValidaException {
        for (Prenotazione c : candidate) {
            verificaNonPassata(c.getFascia());
        }
        List<Prenotazione> esistenti;
        esistenti = archivio.prenotazioniCon(p -> !daIgnorare.contains(p));
        List<Prenotazione> conflitti = new ArrayList<>();

        for (Prenotazione c : candidate) {

            for (Prenotazione e : esistenti) {

                if (c.confliggeCon(e) && !conflitti.contains(e)) {
                    conflitti.add(e);
                }
            }
        }

        for (int i = 0; i < candidate.size(); i++) {

            for (int j = i + 1; j < candidate.size(); j++) {

                if (candidate.get(i).confliggeCon(candidate.get(j))) {
                    conflitti.add(candidate.get(j));
                }
            }
        }

        if (!conflitti.isEmpty()) {
            throw new ConflittoException("Conflitti con le prenotazioni esistenti: " + conflitti.size(), conflitti);
        }
    }
}
