package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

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
/** @brief Tutte le prenotazioni, lista non modificabile. */
public List<Prenotazione> getPrenotazioni() {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Le prenotazioni che soddisfano la condizione. */
public List<Prenotazione> prenotazioniCon(Predicate<Prenotazione> condizione) {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Aggiunge tutte le prenotazioni date e segna l'archivio come modificato. */
public void aggiungiPrenotazioni(Collection<Prenotazione> nuove) {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Rimuove tutte le prenotazioni date e segna l'archivio come modificato. */
public void rimuoviPrenotazioni(Collection<Prenotazione> vecchie) {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Rimuove l'aula e, prima, tutte le sue prenotazioni (FI1.3). */
public void rimuoviAula(Aula aula) {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Rimuove il docente e, prima, tutte le sue prenotazioni (FI2.3). */
public void rimuoviDocente(Docente docente) {
    throw new UnsupportedOperationException("Da implementare");
}
}
