/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import java.util.Optional;
import javafx.scene.control.ButtonType;

/**
 *
 * @author paolo
 * @brief Finestre di messaggio standard usate da tutti i controller (IU3.1, IU3.2). 
 */
public class Dialoghi {
    
    private Dialoghi() {
    }

    /** @brief Mostra un errore con il campo e la regola violata (IU3.1). */
    public static void errore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Mostra un messaggio informativo. */
    public static void info(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Chiede conferma prima di un'azione; true se l'operatore preme OK (IU3.2). */
    public static boolean conferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Alla chiusura chiede se salvare: Sì, No o Annulla (FI4.3). */
    public static Optional<ButtonType> chiediSalvataggio() {
        throw new UnsupportedOperationException("Da implementare");
    }
    
}
