package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.servizi.FonteArchivio;
import java.io.IOException;
import java.io.InputStream;

/**
 * @brief Archivio iniziale con aule e docenti, letto dalle risorse del progetto (ED1.5, ED2.4, NF11).
 * @author anton
 */
public class ArchivioIniziale implements FonteArchivio {

    private final String risorsa;
    private final FormatoSerializzato formato;

    /**
     * @brief Crea una fonte dati che carica l'archivio predefinito dalle risorse interne.
     * @param risorsa percorso della risorsa nel classpath (ad esempio "/archivio-iniziale.obj")
     * @param formato formato di serializzazione usato per leggere i byte dell'archivio
     */
    public ArchivioIniziale(String risorsa, FormatoSerializzato formato) {
        this.risorsa = risorsa;
        this.formato = formato;
    }

    /**
     * @brief Legge archivio-iniziale.obj da src/main/resources.
     * @return l'archivio iniziale deserializzato con le aule e i docenti del dipartimento
     * @throws IOException se il file non viene trovato nelle risorse oppure risulta corrotto
     */
    @Override
    public Archivio carica() throws IOException {
        try (InputStream in = ArchivioIniziale.class.getResourceAsStream(risorsa)) {
            if (in == null) {
                throw new IOException("Archivio iniziale non trovato: " + risorsa);
            }
            return formato.leggi(in);
        }
    }
}