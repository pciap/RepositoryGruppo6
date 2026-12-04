package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.servizi.FonteArchivio;
import java.io.IOException;

/** @brief Archivio iniziale con aule e docenti, letto dalle risorse del progetto (ED1.5, ED2.4, NF11). */
public class ArchivioIniziale implements FonteArchivio {

    private final String risorsa;
    private final FormatoSerializzato formato;

    public ArchivioIniziale(String risorsa, FormatoSerializzato formato) {
        this.risorsa = risorsa;
        this.formato = formato;
    }

    /** @brief Legge archivio-iniziale.obj da src/main/resources. */
    @Override
    public Archivio carica() throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
