/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

/**
 *
 * @author paolo
 * @brief Schermata che si ridisegna dopo una modifica dei dati.
 */
public interface Aggiornabile {
    
     /** @brief Rilegge i dati dai servizi e aggiorna la schermata. */
    void aggiorna();
    
}
