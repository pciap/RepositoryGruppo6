package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import java.util.List;

/**
 * @brief Regole e operazioni sulle aule (FI1.1-FI1.5, ED1.2).
 */
public class GestoreAule {

    private final Archivio archivio;

    public GestoreAule(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Inserisce una nuova aula; rifiuta un codice già usato (FI1.1,
     * ED1.2).
     */
    public Aula inserisci(String codice, String nome, String edificio, int piano, int capienza)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica tutti i dati di un'aula, codice compreso (FI1.2).
     */
    public void modifica(Aula aula, String codice, String nome, String edificio, int piano, int capienza)
            throws OperazioneNonValidaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Numero di prenotazioni dell'aula, per la conferma di cancellazione
     * (IU3.2).
     */
    public int contaPrenotazioni(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella l'aula e tutte le sue prenotazioni (FI1.3).
     */
    public void cancella(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Tutte le aule, ordinate per codice (FI1.4).
     */
    public List<Aula> elenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Le aule che soddisfano il filtro (FI1.5).
     */
    public List<Aula> cerca(FiltroAule filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
