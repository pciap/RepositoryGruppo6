package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.io.Serializable;
import java.util.Comparator;

/**
 * @brief Occupazione di un'aula da parte di un docente per un'attività
 *        in una fascia oraria (ED3.1).
 *
 * Una prenotazione può appartenere a una serie ricorrente (ED3.2): in quel
 * caso è una sua occorrenza. Aula, docente, tipo, denominazione e fascia si
 * possono modificare; la serie no.
 */
public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    /** @brief Ordine per data e, a parità di data, per ora di inizio (FI3.11). */
    public static final Comparator<Prenotazione> ORDINE_CRONOLOGICO =
            Comparator.comparing((Prenotazione p) -> p.getFascia().getData())
                      .thenComparing(p -> p.getFascia().getInizio());

    private Aula aula;
    private Docente docente;
    private TipoAttivita tipo;
    private String denominazione;
    private FasciaOraria fascia;
    private final SerieRicorrente serie;

    /**
     * @brief Crea una prenotazione (ED3.1, ED3.2).
     * @param aula          aula prenotata
     * @param docente       docente responsabile
     * @param tipo          tipo di attività
     * @param denominazione nome del corso o titolo dell'attività
     * @param fascia        data, ora di inizio e ora di fine
     * @param serie         serie a cui appartiene, oppure null se è singola
     * @throws IllegalArgumentException se manca un campo obbligatorio
     *         o la denominazione è vuota
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                        FasciaOraria fascia, SerieRicorrente serie) {
        this.aula = Controlli.richiediPresente(aula, "aula");
        this.docente = Controlli.richiediPresente(docente, "docente");
        this.tipo = Controlli.richiediPresente(tipo, "tipo di attività");
        this.denominazione = Controlli.richiediTesto(denominazione, "denominazione");
        this.fascia = Controlli.richiediPresente(fascia, "fascia oraria");
        this.serie = serie;
    }

    /** @brief Aula prenotata. */
    public Aula getAula() {
        return aula;
    }

    /** @brief Docente responsabile. */
    public Docente getDocente() {
        return docente;
    }

    /** @brief Tipo di attività. */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /** @brief Nome del corso o titolo dell'attività. */
    public String getDenominazione() {
        return denominazione;
    }

    /** @brief Data, ora di inizio e ora di fine. */
    public FasciaOraria getFascia() {
        return fascia;
    }

    /** @brief Serie a cui appartiene, oppure null se è singola. */
    public SerieRicorrente getSerie() {
        return serie;
    }

    /** @brief true se la prenotazione è un'occorrenza di una serie ricorrente. */
    public boolean isRicorrente() {
        return serie != null;
    }

    /**
     * @brief Dice se questa prenotazione e l'altra non possono coesistere (FI3.6, FI3.7).
     * @param altra prenotazione da confrontare
     * @return true se le fasce si sovrappongono e l'aula o il docente coincidono;
     *         false se altra è questa stessa prenotazione
     */
    public boolean confliggeCon(Prenotazione altra) {
        if (altra == this) {
            return false;
        }
        boolean stessaAula = aula == altra.aula;
        boolean stessoDocente = docente == altra.docente;
        return fascia.siSovrapponeA(altra.fascia) && (stessaAula || stessoDocente);
    }

    /**
     * @brief Cambia i dati della prenotazione; la serie non cambia (FI3.10).
     *
     * Controlla tutti i valori prima di assegnarli: se uno non è valido
     * la prenotazione resta com'era.
     * @throws IllegalArgumentException se un dato manca o la denominazione è vuota
     */
    public void modifica(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                         FasciaOraria fascia) {
        Aula nuovaAula = Controlli.richiediPresente(aula, "aula");
        Docente nuovoDocente = Controlli.richiediPresente(docente, "docente");
        TipoAttivita nuovoTipo = Controlli.richiediPresente(tipo, "tipo di attività");
        String nuovaDenominazione = Controlli.richiediTesto(denominazione, "denominazione");
        FasciaOraria nuovaFascia = Controlli.richiediPresente(fascia, "fascia oraria");

        this.aula = nuovaAula;
        this.docente = nuovoDocente;
        this.tipo = nuovoTipo;
        this.denominazione = nuovaDenominazione;
        this.fascia = nuovaFascia;
    }

    /** @brief Esempio: "07/12/2026 09:30-11:30 | P3 | Rossi Mario | Analisi I". */
    @Override
    public String toString() {
        return fascia + " | " + aula.getCodice() + " | " + docente.getNomeCompleto()
                + " | " + denominazione;
    }
}