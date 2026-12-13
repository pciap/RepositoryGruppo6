package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/** @brief Decide quando caricare e salvare l'archivio (FI4.1-FI4.4, NF11). */
public class GestoreArchivio {

    /** @brief Intervallo del salvataggio automatico (FI4.4). */
    public static final Duration INTERVALLO_SALVATAGGIO = Duration.ofMinutes(10);

    private final ArchivioPersistente file;
    private final FonteArchivio iniziale;
    private final Clock orologio;
    private Archivio archivio;
    private LocalDateTime ultimoSalvataggio;
    private boolean partitoDaIniziale;
    /**
     * @brief Crea il gestore dell'archivio con i supporti di persistenza e l'orologio indicati.
     * @param file supporto di salvataggio e caricamento su file
     * @param iniziale sorgente dell'archivio iniziale usato al primo avvio
     * @param orologio orologio usato per registrare l'ora dell'ultimo salvataggio
     */
    public GestoreArchivio(ArchivioPersistente file, FonteArchivio iniziale, Clock orologio) {
        this.file = file;
        this.iniziale = iniziale;
        this.orologio = orologio;
    }

    /** @brief Carica dal file se esiste, altrimenti dall'archivio iniziale (FI4.2, NF11). */
    public Archivio carica() throws IOException {
        if(file.esiste()){

            archivio = file.carica();
            partitoDaIniziale = false;
        }else{
            archivio = iniziale.carica();
            partitoDaIniziale = true;
        }
        return archivio;
    }

    /** @brief true se all'avvio il file mancava ed è stato usato l'archivio iniziale. */
    public boolean isPartitoDaIniziale() {
        return partitoDaIniziale;
    }

    /** @brief Salva subito l'archivio sul file: pulsante Salva (FI4.1). */
    public void salva() throws IOException {

        file.salva(archivio);
        archivio.segnaSalvato();
        this.ultimoSalvataggio = LocalDateTime.now(orologio);
    }

    /** @brief Salva solo se ci sono modifiche; lo chiama il timer ogni 10 minuti (FI4.4). */
    public boolean salvaSeModificato() throws IOException {
        if(!archivio.isModificato()){
                return false;
        }
        salva();
        return true;
    }

    /** @brief true se ci sono modifiche non salvate, per l'avviso alla chiusura (FI4.3). */
    public boolean haModificheNonSalvate() {
        return archivio != null && archivio.isModificato();
    }

    /** @brief Ora dell'ultimo salvataggio, se c'è stato (IU3.4). */
    public Optional<LocalDateTime> getUltimoSalvataggio() {
        return Optional.ofNullable(ultimoSalvataggio);
    }
}
