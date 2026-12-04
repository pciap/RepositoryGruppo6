package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import java.io.IOException;

/** @brief Da dove si carica un archivio: il file salvato o l'archivio iniziale. */
public interface FonteArchivio {

    /** @brief Legge e restituisce l'archivio. */
    Archivio carica() throws IOException;
}
