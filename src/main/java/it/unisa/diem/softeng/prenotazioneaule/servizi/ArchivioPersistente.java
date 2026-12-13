package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import java.io.IOException;

/** @brief Fonte su cui si può anche salvare: il file dell'archivio (FI4.1, FI4.2). */
public interface ArchivioPersistente extends FonteArchivio {

    /** @brief true se il file dell'archivio esiste già (NF11). */
    boolean esiste();

    /** @brief Scrive l'archivio sul file senza mai lasciarlo a metà (NF10). */
    void salva(Archivio archivio) throws IOException;
}
