/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 *
 * @author paolo
 * @brief Crea src/main/resources/archivio-iniziale.obj, l'archivio del primo avvio (NF11).
 */
public class GeneraArchivioIniziale {

    public static void main(String[] args) throws IOException {
        Archivio archivio = new Archivio();     // vuoto
        Path destinazione = Paths.get("src/main/resources/archivio-iniziale.obj");
        try (OutputStream out = Files.newOutputStream(destinazione)) {
            new FormatoSerializzato().scrivi(archivio, out);
        }
        System.out.println("Scritto " + destinazione.toAbsolutePath());
    }
}