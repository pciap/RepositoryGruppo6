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

    /**
     * @brief true se l'aula soddisfa tutti i criteri non vuoti.
     * @param aula l'aula da verificare
     * @return true se l'aula rispetta tutti i criteri impostati, false altrimenti
     */
    public boolean accetta(Aula aula) {
        if (testo != null && !testo.trim().isEmpty()) {
            String t = testo.trim().toLowerCase();
            if (!aula.getNome().toLowerCase().contains(t)
                    && !aula.getCodice().toLowerCase().contains(t)) {
                return false;
            }
        }
        if (edificio != null && !edificio.trim().isEmpty()
                && !aula.getEdificio().equalsIgnoreCase(edificio.trim())) {
            return false;
        }
        if (piano != null && aula.getPiano() != piano) {
            return false;
        }
        return aula.getCapienza() >= capienzaMinima;
    }
}
