/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreArchivio;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import it.unisa.diem.softeng.prenotazioneaule.servizi.RicercaDisponibilita;
import java.io.IOException;
import javafx.scene.control.Label;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.stage.WindowEvent;

/**
 * FXML Controller class
 *
 * @author paolo
 */
public class FinestraPrincipaleController implements Initializable {

    @FXML
    private BorderPane radice;
    @FXML
    private Label ultimoSalvataggio;
    @FXML
    private Button pulsanteMenu;

    private static final DateTimeFormatter ORA = DateTimeFormatter.ofPattern("HH:mm");

    private final GestoreArchivio gestoreArchivio;
    private final GestoreAule gestoreAule;
    private final GestoreDocenti gestoreDocenti;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final RicercaDisponibilita ricerca;
    /**
     * @brief Crea il controller della finestra principale con i servizi dell'applicazione.
     * @param gestoreArchivio servizio per il salvataggio e il caricamento dell'archivio
     * @param gestoreAule servizio per la gestione delle aule
     * @param gestoreDocenti servizio per la gestione dei docenti
     * @param gestorePrenotazioni servizio per la gestione delle prenotazioni
     * @param ricerca servizio per la ricerca delle disponibilità e dell'occupazione
     */
    public FinestraPrincipaleController(GestoreArchivio gestoreArchivio, GestoreAule gestoreAule, GestoreDocenti gestoreDocenti, GestorePrenotazioni gestorePrenotazioni, RicercaDisponibilita ricerca) {
        this.gestoreArchivio = gestoreArchivio;
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.ricerca = ricerca;
    }

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        mostraMenu();
    }

    @FXML
    private void tornaAlMenu() {

        mostraMenu();
    }

    @FXML
    private void salva() {
        try {
            gestoreArchivio.salva();
            mostraOraSalvataggio();
        } catch (IOException e) {
            Dialoghi.errore("Salvataggio non riuscito: " + e.getMessage());
        }
    }

    /**
     * @brief Scrive nella barra l'ora dell'ultimo salvataggio (IU3.4).
     */
    private void mostraOraSalvataggio() {
        Optional<LocalDateTime> ora = gestoreArchivio.getUltimoSalvataggio();
        if (ora.isPresent()) {
            ultimoSalvataggio.setText("Salvato alle " + ora.get().format(ORA));
        }
    }
    /**
     * @brief Mostra la schermata del menu principale.
     */
    public void mostraMenu() {
        apri("Menu.fxml");
    }

    /**
     * @brief Mette una vista al centro della finestra, sotto la barra
     * superiore.
     */
    public void mostra(Parent vista) {

        radice.setCenter(vista);
    }

    /**
     * @brief Crea il controller di una schermata con i servizi che gli servono
     * (usato da FXMLLoader).
     */
    private Object creaController(Class<?> tipo) {
        if (tipo == MenuController.class) {
            return new MenuController(this);
        }
        if (tipo == AuleController.class) {
            return new AuleController(gestoreAule, this);
        }
        if (tipo == DocentiController.class) {
            return new DocentiController(gestoreDocenti, this);
        }
        if (tipo == OccupazioneController.class) {
            return new OccupazioneController(ricerca, gestorePrenotazioni, gestoreDocenti, gestoreAule, this);
        }
        if (tipo == NuovaPrenotazioneController.class) {
            return new NuovaPrenotazioneController(ricerca, gestorePrenotazioni, gestoreDocenti, gestoreAule);
        }
        throw new IllegalArgumentException("Controller sconosciuto: " + tipo.getName());
    }

    /**
     * @brief Carica una schermata FXML, la mette al centro e restituisce il suo
     * controller.
     */
    public <T> T apri(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            loader.setControllerFactory(this::creaController);
            mostra(loader.load());
            pulsanteMenu.setDisable("Menu.fxml".equals(fxml));   // nel menu "← Menu" non serve
            T controller = loader.getController();
            if (controller instanceof Aggiornabile) {
                ((Aggiornabile) controller).aggiorna();
            }
            return controller;
        } catch (IOException e) {
            throw new IllegalStateException("Schermata non trovata: " + fxml, e);
        }
    }

    /**
     * @brief Avvia il salvataggio automatico periodico dell'archivio.
     */
    public void avviaSalvataggioAutomatico() {
        Timeline timer = new Timeline(new KeyFrame(
                javafx.util.Duration.minutes(GestoreArchivio.INTERVALLO_SALVATAGGIO.toMinutes()),
                evento -> salvaAutomatico()));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
    }

    /**
     * @brief Salva solo se ci sono modifiche; un errore viene mostrato senza
     * fermare il timer.
     */
    private void salvaAutomatico() {
        try {
            if (gestoreArchivio.salvaSeModificato()) {
                mostraOraSalvataggio();
            }
        } catch (IOException e) {
            Platform.runLater(() -> Dialoghi.errore("Salvataggio automatico non riuscito: " + e.getMessage()));
        }
    }

    /**
     * @brief Alla chiusura chiede se salvare; con Annulla la finestra resta
     * aperta (evento.consume()).
     */
    public void confermaChiusura(WindowEvent evento) {
        if (!gestoreArchivio.haModificheNonSalvate()) {
            return;                                        // niente da salvare: si chiude
        }
        Optional<ButtonType> scelta = Dialoghi.chiediSalvataggio();
        if (scelta.isPresent() && scelta.get() == Dialoghi.SALVA) {
            try {
                gestoreArchivio.salva();
            } catch (IOException e) {
                Dialoghi.errore("Salvataggio non riuscito: " + e.getMessage());
                evento.consume();                          // non perdere le modifiche: resta aperta
            }
        } else if (!scelta.isPresent() || scelta.get() == ButtonType.CANCEL) {
            evento.consume();                              // Annulla o X del dialogo: resta aperta
        }
        // Non salvare: non si fa niente e la finestra si chiude
    }
}
