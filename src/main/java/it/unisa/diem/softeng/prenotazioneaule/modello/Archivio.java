package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
/**
 * @brief Contiene in memoria aule, docenti e prenotazioni del dipartimento.
 */
public class Archivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Aula> aule = new ArrayList<>();
    private final List<Docente> docenti = new ArrayList<>();
    private final List<Prenotazione> prenotazioni = new ArrayList<>();

    private transient boolean modificato = false;
    /**
     * @brief Restituisce l'elenco delle aule presenti in archivio.
     * @return la raccolta delle aule
     */
    public List<Aula> getAule() {
        return Collections.unmodifiableList(aule);
    }
    /**
     * @brief Restituisce l'elenco dei docenti presenti in archivio.
     * @return la raccolta dei docenti
     */
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(docenti);
    }
    /**
     * @brief Cerca l'aula con il codice dato.
     * @param codice il codice dell'aula
     * @return l'aula trovata, oppure Optional.empty() se non c'è
     */
    public Optional<Aula> trovaAula(String codice) {
        return aule.stream()
                .filter(aula -> aula.getCodice().equals(codice))
                .findFirst();
    }
    /**
     * @brief Cerca il docente con l'e-mail istituzionale data.
     * @param email l'e-mail del docente
     * @return il docente trovato, oppure Optional.empty() se non c'è
     */
    public Optional<Docente> trovaDocente(String email) {
        return docenti.stream()
                .filter(docente -> docente.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
    /**
     * @brief Aggiunge un'aula all'archivio e lo segna come modificato.
     * @param aula l'aula da aggiungere
     */
    public void aggiungiAula(Aula aula) {
        aule.add(aula);
        segnaModificato();
    }
    /**
     * @brief Aggiunge un docente all'archivio e lo segna come modificato.
     * @param docente il docente da aggiungere
     */
    public void aggiungiDocente(Docente docente) {
        docenti.add(docente);
        segnaModificato();
    }
    /**
     * @brief Indica se l'archivio ha modifiche non ancora salvate.
     * @return true se ci sono modifiche non salvate, false altrimenti
     */
    public boolean isModificato() {
        return modificato;
    }
    /**
     * @brief Segna l'archivio come salvato.
     */
    public void segnaSalvato() {
        modificato = false;
    }
    /**
     * @brief Segna l'archivio come modificato.
     */
    public void segnaModificato() {
        modificato = true;
    }
    /**
     * @brief Tutte le prenotazioni, lista non modificabile.
     * @return La lista non modificabile delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        return Collections.unmodifiableList(prenotazioni);
    }

    /**
     * @brief Le prenotazioni che soddisfano la condizione.
     * @param condizione La condizione da verificare.
     * @return Una nuova lista delle prenotazioni selezionate.
     */
    public List<Prenotazione> prenotazioniCon(Predicate<Prenotazione> condizione) {
        return prenotazioni.stream()
                .filter(condizione)
                .collect(Collectors.toList());
    }

    /**
     * @brief Aggiunge tutte le prenotazioni date e segna l'archivio come modificato.
     * @param nuove Le prenotazioni da aggiungere.
     */
    public void aggiungiPrenotazioni(Collection<Prenotazione> nuove) {
        prenotazioni.addAll(nuove);
        segnaModificato();
    }

    /**
     * @brief Rimuove tutte le prenotazioni date e segna l'archivio come modificato.
     * @param vecchie Le prenotazioni da rimuovere.
     */
    public void rimuoviPrenotazioni(Collection<Prenotazione> vecchie) {
        prenotazioni.removeAll(vecchie);
        segnaModificato();
    }

    /**
     * @brief Rimuove l'aula e, prima, tutte le sue prenotazioni (FI1.3).
     * @param aula L'aula da rimuovere.
     */
    public void rimuoviAula(Aula aula) {
        prenotazioni.removeIf(p -> p.getAula() == aula);
        aule.remove(aula);
        segnaModificato();
    }

    /**
     * @brief Rimuove il docente e, prima, tutte le sue prenotazioni (FI2.3).
     * @param docente Il docente da rimuovere.
     */
    public void rimuoviDocente(Docente docente) {
        prenotazioni.removeIf(p -> p.getDocente() == docente);
        docenti.remove(docente);
        segnaModificato();
    }
}
