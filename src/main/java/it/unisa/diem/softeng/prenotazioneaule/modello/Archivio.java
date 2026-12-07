package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Archivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Aula> aule = new ArrayList<>();
    private final List<Docente> docenti = new ArrayList<>();
    private final List<Prenotazione> prenotazioni = new ArrayList<>();

    private transient boolean modificato = false;

    public List<Aula> getAule() {
        return Collections.unmodifiableList(aule);
    }

    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(docenti);
    }

    public Optional<Aula> trovaAula(String codice) {
        return aule.stream()
                .filter(aula -> aula.getCodice().equals(codice))
                .findFirst();
    }

    public Optional<Docente> trovaDocente(String email) {
        return docenti.stream()
                .filter(docente -> docente.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public void aggiungiAula(Aula aula) {
        aule.add(aula);
        segnaModificato();
    }

    public void aggiungiDocente(Docente docente) {
        docenti.add(docente);
        segnaModificato();
    }

    public boolean isModificato() {
        return modificato;
    }

    public void segnaSalvato() {
        modificato = false;
    }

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
