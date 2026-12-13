package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * @brief Regole e operazioni sulle aule (FI1.1-FI1.5, ED1.2).
 */
public class GestoreAule {

    private final Archivio archivio;
    /**
     * @brief Crea il gestore delle aule associato all'archivio dato.
     * @param archivio l'archivio su cui operare
     */
    public GestoreAule(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Inserisce una nuova aula; rifiuta un codice già usato (FI1.1,
     * ED1.2).
     * @param codice Codice dell'aula.
     * @param nome Nome dell'aula.
     * @param edificio Edificio dell'aula.
     * @param piano Piano dell'aula.
     * @param capienza Capienza dell'aula.
     * @return L'aula inserita.
     * @throws OperazioneNonValidaException Se il codice è già usato oppure i
     * dati non sono validi.
     */
    public Aula inserisci(String codice, String nome, String edificio, int piano, int capienza)
            throws OperazioneNonValidaException {
        if (archivio.trovaAula(codice).isPresent()) {
            throw new OperazioneNonValidaException(
                    "Il codice " + codice + " è già usato da un'altra aula");
        }

        Aula aula;
        try {
            aula = new Aula(codice, nome, edificio, piano, capienza);
        } catch (IllegalArgumentException e) {
            throw new OperazioneNonValidaException(e.getMessage());
        }

        archivio.aggiungiAula(aula);
        return aula;
    }

    /**
     * @brief Modifica tutti i dati di un'aula, codice compreso (FI1.2).
     * @param aula Aula da modificare.
     * @param codice Nuovo codice.
     * @param nome Nuovo nome.
     * @param edificio Nuovo edificio.
     * @param piano Nuovo piano.
     * @param capienza Nuova capienza.
     * @throws OperazioneNonValidaException Se i dati non sono validi oppure il
     * codice è già utilizzato da un'altra aula.
     */
    public void modifica(Aula aula, String codice, String nome, String edificio, int piano, int capienza)
            throws OperazioneNonValidaException {
        try {
            new Aula(codice, nome, edificio, piano, capienza);
        } catch (IllegalArgumentException e) {
            throw new OperazioneNonValidaException(e.getMessage());
        }

        Optional<Aula> stessoCodice = archivio.trovaAula(codice);

        if (stessoCodice.isPresent() && stessoCodice.get() != aula) {
            throw new OperazioneNonValidaException(
                    "Il codice " + codice + " è già usato da un'altra aula");
        }

        aula.setCodice(codice);
        aula.setNome(nome);
        aula.setEdificio(edificio);
        aula.setPiano(piano);
        aula.setCapienza(capienza);
        archivio.segnaModificato();
    }

    /**
     * @brief Numero di prenotazioni dell'aula, per la conferma di cancellazione
     * (IU3.2).
     * @param aula Aula da controllare.
     * @return Numero di prenotazioni dell'aula.
     */
    public int contaPrenotazioni(Aula aula) {
        return archivio.prenotazioniCon(p -> p.getAula() == aula).size();
    }

    /**
     * @brief Cancella l'aula e tutte le sue prenotazioni (FI1.3).
     * @param aula Aula da cancellare.
     */
    public void cancella(Aula aula) {
        archivio.rimuoviAula(aula);
    }

    /**
     * @brief Tutte le aule, ordinate per codice (FI1.4).
     * @return Elenco delle aule ordinate per codice.
     */
    public List<Aula> elenco() {
        List<Aula> elenco = new ArrayList<>(archivio.getAule());
        elenco.sort(Aula.ORDINE_PER_CODICE);
        return elenco;
    }

    /**
     * @brief Le aule che soddisfano il filtro (FI1.5).
     * @param filtro Filtro da applicare alle aule.
     * @return Elenco delle aule che soddisfano il filtro.
     */
    public List<Aula> cerca(FiltroAule filtro) {
        return archivio.getAule().stream()
                .filter(filtro::accetta)
                .sorted(Aula.ORDINE_PER_CODICE)
                .collect(Collectors.toList());

    }
}
