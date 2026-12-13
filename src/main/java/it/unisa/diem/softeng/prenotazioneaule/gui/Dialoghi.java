/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import java.net.URL;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

/**
 *
 * @author paolo
 * @brief Finestre di messaggio standard usate da tutti i controller (IU3.1, IU3.2).
 */
public class Dialoghi {
    /**
     * @brief Pulsante per salvare le modifiche prima di chiudere l'applicazione.
     */
    public static final ButtonType SALVA = new ButtonType("Salva", ButtonBar.ButtonData.YES);
    /**
     * @brief Pulsante per chiudere l'applicazione senza salvare le modifiche.
     */
    public static final ButtonType NON_SALVARE = new ButtonType("Non salvare", ButtonBar.ButtonData.NO);

    private Dialoghi() {
    }

    static Alert stile(Alert alert) {
        alert.setTitle("SpazioDIEM");
        alert.setHeaderText(null);
        URL css = Dialoghi.class.getResource("stile.css");
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
        return alert;
    }

    /** @brief Mostra un errore con il campo e la regola violata (IU3.1). */
    public static void errore(String messaggio) {
        stile(new Alert(Alert.AlertType.ERROR, messaggio)).showAndWait();
    }

    /** @brief Mostra un messaggio informativo. */
    public static void info(String messaggio) {
        stile(new Alert(Alert.AlertType.INFORMATION, messaggio)).showAndWait();
    }

    /** @brief Chiede conferma prima di un'azione; true se l'operatore preme OK (IU3.2). */
    public static boolean conferma(String messaggio) {
        Optional<ButtonType> scelta = stile(new Alert(Alert.AlertType.CONFIRMATION, messaggio)).showAndWait();
        return scelta.isPresent() && scelta.get() == ButtonType.OK;
    }

    /** @brief Alla chiusura chiede se salvare: Salva, Non Salvare o Annulla (FI4.3). */
    public static Optional<ButtonType> chiediSalvataggio() {
        Alert alert = stile(new Alert(AlertType.CONFIRMATION,
                "Ci sono modifiche non salvate. Vuoi salvarle prima di uscire?",
                SALVA, NON_SALVARE, ButtonType.CANCEL));
        return alert.showAndWait();
    }

}