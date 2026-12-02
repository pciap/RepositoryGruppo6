package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;

/** @brief Criteri di ricerca delle aule, combinabili (FI1.5, FI3.2). */
public class FiltroAule {

    /** @brief Filtro vuoto: accetta tutte le aule. */
    public static final FiltroAule NESSUNO = new FiltroAule(null, null, null, 0);

    private final String testo;
    private final String edificio;
    private final Integer piano;
    private final int capienzaMinima;

    public FiltroAule(String testo, String edificio, Integer piano, int capienzaMinima) {
        this.testo = testo;
        this.edificio = edificio;
        this.piano = piano;
        this.capienzaMinima = capienzaMinima;
    }

    /** @brief true se l'aula soddisfa tutti i criteri non vuoti. */
    public boolean accetta(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }
}