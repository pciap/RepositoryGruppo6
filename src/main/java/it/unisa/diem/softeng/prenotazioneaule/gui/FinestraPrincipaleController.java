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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.WindowEvent;

/**
 * FXML Controller class
 *
 * @author paolo
 */
public class FinestraPrincipaleController implements Initializable {
    
    @FXML private BorderPane radice;
    @FXML private Label ultimoSalvataggio;
    
    private final GestoreArchivio gestoreArchivio;
    private final GestoreAule gestoreAule;
    private final GestoreDocenti gestoreDocenti;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final RicercaDisponibilita ricerca;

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
    
    @FXML private void tornaAlMenu(){
    
        mostraMenu();
    }
    
    @FXML
    private void salva() {
    String ora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    ultimoSalvataggio.setText("Salvato alle " + ora);
    }
    
    
    public void mostraMenu() {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Menu.fxml"));
        Parent menu = loader.load();
        radice.setCenter(menu);
    } catch (IOException e) {
        throw new IllegalStateException("Impossibile caricare Menu.fxml", e);
        }
    }
    
    /** @brief Mette una vista al centro della finestra, sotto la barra superiore. */
public void mostra(Parent vista) {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Avvia il salvataggio automatico periodico dell'archivio. */
public void avviaSalvataggioAutomatico() {
    throw new UnsupportedOperationException("Da implementare");
}

/** @brief Alla chiusura chiede se salvare; con Annulla la finestra resta aperta (evento.consume()). */
public void confermaChiusura(WindowEvent evento) {
    throw new UnsupportedOperationException("Da implementare");
}
}
