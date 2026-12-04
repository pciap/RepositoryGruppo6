package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** @brief Scrive e legge l'archivio con la serializzazione Java (NF7, NF11). */
public class FormatoSerializzato {

    /** @brief Scrive l'intero archivio sullo stream con ObjectOutputStream. */
    public void scrivi(Archivio archivio, OutputStream out) throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Rilegge l'archivio; un file illeggibile diventa IOException (NF11). */
    public Archivio leggi(InputStream in) throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
