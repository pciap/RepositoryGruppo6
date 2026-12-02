package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.servizi.ArchivioPersistente;
import java.io.IOException;
import java.nio.file.Path;

/** @brief Il file archivio.obj sul disco (FI4.1, FI4.2, NF10). */
public class ArchivioSerializzato implements ArchivioPersistente {

    private final Path percorso;
    private final FormatoSerializzato formato;

    public ArchivioSerializzato(Path percorso, FormatoSerializzato formato) {
        this.percorso = percorso;
        this.formato = formato;
    }

    /** @brief true se archivio.obj esiste. */
    @Override
    public boolean esiste() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Legge archivio.obj. */
    @Override
    public Archivio carica() throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Scrive su archivio.obj.tmp e poi lo sposta sopra archivio.obj (NF10). */
    @Override
    public void salva(Archivio archivio) throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
