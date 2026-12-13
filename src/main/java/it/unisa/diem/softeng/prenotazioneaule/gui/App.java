package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.persistenza.ArchivioIniziale;
import it.unisa.diem.softeng.prenotazioneaule.persistenza.ArchivioSerializzato;
import it.unisa.diem.softeng.prenotazioneaule.persistenza.FormatoSerializzato;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreArchivio;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import it.unisa.diem.softeng.prenotazioneaule.servizi.RicercaDisponibilita;
import it.unisa.diem.softeng.prenotazioneaule.servizi.VerificaPrenotazioni;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 *
 * @author paolo
 * @brief Punto di avvio dell'App
 */
public class App extends Application {
    /**
     * @brief Avvia l'applicazione JavaFX.
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {

        launch(args);

    }

    /**
     * @brief Applica il foglio di stile dell'applicazione alla scena data.
     * @param scena la scena su cui caricare stile.css
     */
    public static void applicaStile(Scene scena) {
        URL css = App.class.getResource("stile.css");
        if (css != null) {
            scena.getStylesheets().add(css.toExternalForm());
        }
    }
    /**
     * @brief Carica l'archivio e inizializza la finestra principale dell'applicazione.
     * @param finestra la finestra principale fornita da JavaFX
     */
    @Override
    public void start(Stage finestra) throws Exception {
        // 1. persistenza e caricamento (FI4.2)
        FormatoSerializzato formato = new FormatoSerializzato();
        Path percorso = Paths.get(System.getProperty("user.home"), "PrenotazioneAule", "archivio.obj");
        GestoreArchivio gestoreArchivio = new GestoreArchivio(
                new ArchivioSerializzato(percorso, formato),
                new ArchivioIniziale("/archivio-iniziale.obj", formato),
                Clock.systemDefaultZone());
        Archivio archivio;
        try {
            archivio = gestoreArchivio.carica();
        } catch (IOException e) {
            Dialoghi.errore("Il file dell'archivio non si può leggere: " + e.getMessage());
            Platform.exit();                                    // flusso 2b di UC16: non si tocca il file
            return;
        }

        // 2. servizi, tutti sullo stesso archivio
        Clock orologio = Clock.systemDefaultZone();
        GestoreAule gestoreAule = new GestoreAule(archivio);
        GestoreDocenti gestoreDocenti = new GestoreDocenti(archivio);
        GestorePrenotazioni gestorePrenotazioni
                = new GestorePrenotazioni(archivio, new VerificaPrenotazioni(archivio, orologio));
        RicercaDisponibilita ricerca = new RicercaDisponibilita(archivio);

        // 3. finestra principale
        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinestraPrincipale.fxml"));
        loader.setControllerFactory(tipo -> new FinestraPrincipaleController(
                gestoreArchivio, gestoreAule, gestoreDocenti, gestorePrenotazioni, ricerca));
        Parent radice = loader.load();
        FinestraPrincipaleController controller = loader.getController();
        Scene scena = new Scene(radice, 1000, 700);
        applicaStile(scena);
        finestra.setScene(scena);
        finestra.setTitle("SpazioDIEM");
        try (InputStream icona = App.class.getResourceAsStream("logo_unisa.png")) {
            if (icona != null) {
                finestra.getIcons().add(new Image(icona));
            }
        }
        finestra.setOnCloseRequest(controller::confermaChiusura);   // FI4.3
        finestra.show();
        controller.avviaSalvataggioAutomatico();                     // FI4.4
        if (gestoreArchivio.isPartitoDaIniziale()) {
            Dialoghi.info("Archivio non trovato: si parte da un archivio vuoto.Inserisci aule e docenti dal menu.");
        }
    }
}