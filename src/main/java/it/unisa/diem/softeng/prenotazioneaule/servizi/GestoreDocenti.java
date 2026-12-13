package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @brief Gestisce i docenti dell'archivio: inserimento, modifica, cancellazione,
 *        elenco e ricerca (FI2.1-FI2.5, ED2.2).
 *
 * I controlli sul singolo docente li fa già il costruttore di Docente. Qui si
 * controlla solo quello che richiede di guardare tutto l'archivio, cioè che
 * l'e-mail non sia già usata da un altro docente.
 *
 * @author anton
 */
public class GestoreDocenti {

    private final Archivio archivio;

    /**
     * @brief Crea il gestore sull'archivio dato.
     * @param archivio l'archivio condiviso con gli altri servizi
     */
    public GestoreDocenti(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Inserisce un nuovo docente (FI2.1).
     * @param email e-mail istituzionale \@unisa.it
     * @param nome nome del docente, non vuoto
     * @param cognome cognome del docente, non vuoto
     * @return il docente appena inserito
     * @throws OperazioneNonValidaException se un dato non è valido o se l'e-mail
     *         è già di un altro docente (ED2.2); in tal caso l'archivio non cambia
     */
    public Docente inserisci(String email, String nome, String cognome)
            throws OperazioneNonValidaException {
        Docente docente;
        try {
            docente = new Docente(email, nome, cognome);
        } catch (IllegalArgumentException e) {
            throw new OperazioneNonValidaException(e.getMessage());
        }
        // si cerca l'e-mail già ripulita dal costruttore, così MARIO@ e mario@ sono la stessa
        if (archivio.trovaDocente(docente.getEmail()).isPresent()) {
            throw new OperazioneNonValidaException(
                    "L'e-mail " + docente.getEmail() + " è già usata da un altro docente");
        }
        archivio.aggiungiDocente(docente);
        return docente;
    }

    /**
     * @brief Modifica i dati di un docente, e-mail compresa (FI2.2).
     *
     * Prima si controlla tutto e solo dopo si cambia qualcosa: se un controllo
     * fallisce, il docente resta com'era.
     * @param docente il docente da modificare
     * @param email la nuova e-mail \@unisa.it
     * @param nome il nuovo nome, non vuoto
     * @param cognome il nuovo cognome, non vuoto
     * @throws OperazioneNonValidaException se un dato non è valido o se l'e-mail
     *         appartiene a un altro docente
     */
    public void modifica(Docente docente, String email, String nome, String cognome)
            throws OperazioneNonValidaException {
        Docente prova;
        try {
            prova = new Docente(email, nome, cognome); // serve solo a controllare i dati
        } catch (IllegalArgumentException e) {
            throw new OperazioneNonValidaException(e.getMessage());
        }
        Optional<Docente> stessaEmail = archivio.trovaDocente(prova.getEmail());
        if (stessaEmail.isPresent() && stessaEmail.get() != docente) {
            throw new OperazioneNonValidaException(
                    "L'e-mail " + prova.getEmail() + " è già usata da un altro docente");
        }
        docente.setEmail(email);
        docente.setNome(nome);
        docente.setCognome(cognome);
        archivio.segnaModificato();
    }

    /**
     * @brief Conta le prenotazioni di un docente, per la conferma prima di cancellarlo (IU3.2).
     * @param docente il docente
     * @return quante prenotazioni ha
     */
    public int contaPrenotazioni(Docente docente) {
        return archivio.prenotazioniCon(p -> p.getDocente() == docente).size();
    }

    /**
     * @brief Cancella un docente e, insieme, tutte le sue prenotazioni (FI2.3).
     * @param docente il docente da cancellare
     */
    public void cancella(Docente docente) {
        archivio.rimuoviDocente(docente);
    }

    /**
     * @brief Restituisce i docenti ordinati per cognome e, a parità, per nome (FI2.4).
     * @return una lista nuova: modificarla non tocca l'archivio
     */
    public List<Docente> elenco() {
        List<Docente> elenco = new ArrayList<>(archivio.getDocenti());
        elenco.sort(Docente.ORDINE_ALFABETICO);
        return elenco;
    }

    /**
     * @brief Cerca i docenti per una parte del cognome o dell'e-mail (FI2.5).
     * @param testo il testo da cercare, senza badare alle maiuscole;
     *        se è null o vuoto si ottengono tutti i docenti
     * @return i docenti trovati, ordinati per cognome e nome
     */
    public List<Docente> cerca(String testo) {
        String t = testo == null ? "" : testo.trim().toLowerCase();
        return archivio.getDocenti().stream()
                .filter(d -> d.getCognome().toLowerCase().contains(t)
                          || d.getEmail().toLowerCase().contains(t))
                .sorted(Docente.ORDINE_ALFABETICO)
                .collect(Collectors.toList());
    }
}