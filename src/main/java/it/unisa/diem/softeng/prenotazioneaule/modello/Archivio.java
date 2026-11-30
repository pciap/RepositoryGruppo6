package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Archivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Aula> aule = new ArrayList<>();
    private final List<Docente> docenti = new ArrayList<>();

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

    private void segnaModificato() {
        modificato = true;
    }
}
