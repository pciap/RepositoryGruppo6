package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.SerieRicorrente;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @brief Ricerche in sola lettura: occupazione settimanale e aule libere
 * (FI3.1, FI3.2, FI3.11).
 */
public class RicercaDisponibilita {

    private final Archivio archivio;
    /**
     * @brief Crea il servizio di ricerca disponibilità e occupazione associato all'archivio dato.
     * @param archivio l'archivio su cui effettuare le ricerche
     */
    public RicercaDisponibilita(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Le prenotazioni dell'aula da quel lunedì al venerdì (FI3.11).
     */
    public List<Prenotazione> prenotazioniAula(Aula aula, LocalDate lunedi) {
        LocalDate venerdi = lunedi.plusDays(4);
        List<Prenotazione> risultato = archivio.prenotazioniCon(p -> p.getAula() == aula
                && !p.getFascia().getData().isBefore(lunedi)
                && !p.getFascia().getData().isAfter(venerdi));
        risultato.sort(Prenotazione.ORDINE_CRONOLOGICO);
        return risultato;
    }

    /**
     * @brief Le prenotazioni del docente da quel lunedì al venerdì (FI3.11).
     */
    public List<Prenotazione> prenotazioniDocente(Docente docente, LocalDate lunedi) {
        LocalDate venerdi = lunedi.plusDays(4);
        List<Prenotazione> risultato = archivio.prenotazioniCon(p -> p.getDocente() == docente
                && !p.getFascia().getData().isBefore(lunedi)
                && !p.getFascia().getData().isAfter(venerdi));
        risultato.sort(Prenotazione.ORDINE_CRONOLOGICO);
        return risultato;

    }

    /**
     * @brief Per ogni fascia, le aule del filtro libere in tutte le settimane
     * fino a dataFine; dataFine null = solo quella data (FI3.1, FI3.2).
     */
    public Map<FasciaOraria, List<Aula>> auleLibere(List<FasciaOraria> fasce,
            LocalDate dataFine, FiltroAule filtro) {
        Map<FasciaOraria, List<Aula>> risultato = new LinkedHashMap<>();
        for (FasciaOraria fascia : fasce) {

            List<LocalDate> date;
            if (dataFine == null) {
                date = Collections.singletonList(fascia.getData());
            } else {

                SerieRicorrente serie = new SerieRicorrente(fascia.getData(), dataFine);
                date = serie.dateSettimanali(fascia.getData());
            }
            Set<Aula> occupate = new HashSet<>();
            for (LocalDate data : date) {
                FasciaOraria f = fascia.conData(data);
                List<Prenotazione> sovrapposte
                        = archivio.prenotazioniCon(x -> x.getFascia().siSovrapponeA(f));
                for (Prenotazione q : sovrapposte) {
                    occupate.add(q.getAula());
                }
            }

            List<Aula> libere = new ArrayList<>();
            for (Aula a : archivio.getAule()) {
                if (!occupate.contains(a) && filtro.accetta(a)) {
                    libere.add(a);
                }
            }
            libere.sort(Aula.ORDINE_PER_CODICE);
            risultato.put(fascia, libere);
        }
        return risultato;
    }
}
