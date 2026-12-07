package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 * @brief Scrive e legge l'archivio con la serializzazione Java (NF7, NF11).
 * @author anton
 */
public class FormatoSerializzato {

    /**
     * @brief Scrive l'intero archivio sullo stream con ObjectOutputStream.
     * @pre out è aperto in scrittura
     * @param[in] archivio archivio da serializzare
     * @param[in] out stream su cui scrivere i byte
     * @throws IOException in caso di errore di scrittura
     */
    public void scrivi(Archivio archivio, OutputStream out) throws IOException {
        ObjectOutputStream oos = new ObjectOutputStream(out);
        oos.writeObject(archivio);
        oos.flush();
    }

    /**
     * @brief Rilegge l'archivio; un file illeggibile diventa IOException (NF11).
     * @pre in è aperto in lettura
     * @param[in] in stream da cui leggere i byte
     * @return l'archivio deserializzato
     * @throws IOException se lo stream è corrotto o non contiene un Archivio
     */
    public Archivio leggi(InputStream in) throws IOException {
        ObjectInputStream ois = new ObjectInputStream(in);
        try {
            return (Archivio) ois.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Il file dell'archivio non è leggibile", e);
        }
    }
}