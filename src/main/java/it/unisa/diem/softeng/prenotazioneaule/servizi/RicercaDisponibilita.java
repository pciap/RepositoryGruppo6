package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** @brief Ricerche in sola lettura: occupazione settimanale e aule libere
 * (FI3.1, FI3.2, FI3.11). */
public class RicercaDisponibilita {

    private final Archivio archivio;

    public RicercaDisponibilita(Archivio archivio) {
        this.archivio = archivio;
    }

    /** @brief Le prenotazioni dell'aula da quel lunedì al venerdì (FI3.11). */
    public List<Prenotazione> prenotazioniAula(Aula aula, LocalDate lunedi) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Le prenotazioni del docente da quel lunedì al venerdì (FI3.11). */
    public List<Prenotazione> prenotazioniDocente(Docente docente, LocalDate lunedi) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Per ogni fascia, le aule del filtro libere in tutte le
     * settimane fino a dataFine;
     * dataFine null = solo quella data (FI3.1, FI3.2). */
    public Map<FasciaOraria, List<Aula>> auleLibere(List<FasciaOraria> fasce,
            LocalDate dataFine, FiltroAule filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }
}