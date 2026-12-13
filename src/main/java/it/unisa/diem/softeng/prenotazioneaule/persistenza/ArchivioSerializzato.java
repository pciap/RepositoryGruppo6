package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.servizi.ArchivioPersistente;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * @brief Il file archivio.obj sul disco (FI4.1, FI4.2, NF10).
 * @author anton
 */
public class ArchivioSerializzato implements ArchivioPersistente {

    private final Path percorso;
    private final FormatoSerializzato formato;

    /**
     * @brief Crea un archivio persistente su file.
     * @param percorso percorso del file dell'archivio su disco
     * @param formato formato di serializzazione da utilizzare
     */
    public ArchivioSerializzato(Path percorso, FormatoSerializzato formato) {
        this.percorso = percorso;
        this.formato = formato;
    }

    /**
     * @brief Verifica se archivio.obj esiste su disco.
     * @return true se archivio.obj esiste, false altrimenti
     */
    @Override
    public boolean esiste() {
        return Files.exists(percorso);
    }

    /**
     * @brief Legge archivio.obj (FI4.2, NF11).
     * @return l'archivio deserializzato dal file
     * @throws IOException se il file manca o risulta illeggibile
     */
    @Override
    public Archivio carica() throws IOException {
        try (InputStream in = Files.newInputStream(percorso)) {
            return formato.leggi(in);
        }
    }

    /**
     * @brief Scrive su archivio.obj.tmp e poi lo sposta sopra archivio.obj (FI4.1, NF10).
     * @param archivio archivio da salvare su disco
     * @throws IOException in caso di errore di scrittura o spostamento atomico
     */
    @Override
    public void salva(Archivio archivio) throws IOException {
        Path tmp = percorso.resolveSibling(percorso.getFileName() + ".tmp");
        Path parent = percorso.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream out = Files.newOutputStream(tmp)) {
            formato.scrivi(archivio, out);
        }
        Files.move(tmp, percorso,
                StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}