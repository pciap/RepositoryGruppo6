package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.SerieRicorrente;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @brief Inserisce, modifica e cancella prenotazioni: tutte o nessuna
 * (FI3.4-FI3.15, FI3.19).
 */
public class GestorePrenotazioni {

    private final Archivio archivio;
    private final VerificaPrenotazioni verifica;

    /**
     * @brief Crea il gestore delle prenotazioni.
     * @param archivio l'archivio su cui operare
     * @param verifica il verificatore di orari e conflitti
     */
    public GestorePrenotazioni(Archivio archivio, VerificaPrenotazioni verifica) {
        this.archivio = archivio;
        this.verifica = verifica;
    }

    /**
     * @brief Inserisce prenotazioni singole, una per fascia scelta (FI3.4).
     * @param candidate le prenotazioni da inserire
     * @throws OperazioneNonValidaException se una fascia è passata o in conflitto
     */
    public void inserisci(List<Prenotazione> candidate)
            throws OperazioneNonValidaException {
        verifica.verifica(candidate, Collections.<Prenotazione>emptyList());
        archivio.aggiungiPrenotazioni(candidate);
    }

    /**
     * @brief Crea un'unica serie con le occorrenze settimanali di ogni prima
     * prenotazione fino a dataFine e le inserisce tutte o nessuna
     * (FI3.5, FI3.8, FI3.19).
     * @param prime le prenotazioni della prima settimana
     * @param dataFine la data di termine della serie (compresa)
     * @return tutte le occorrenze inserite, in ordine cronologico
     * @throws OperazioneNonValidaException se dataFine non è valida o se anche
     * una sola occorrenza è passata o in conflitto
     */
    public List<Prenotazione> inserisciRicorrente(List<Prenotazione> prime,
            LocalDate dataFine)
            throws OperazioneNonValidaException {
        LocalDate primaData = prime.stream()
                .map(p -> p.getFascia().getData())
                .min(Comparator.naturalOrder()).get();
        SerieRicorrente serie;
        try {
            serie = new SerieRicorrente(primaData, dataFine);
        } catch (IllegalArgumentException e) {
            throw new OperazioneNonValidaException(e.getMessage());
        }
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (Prenotazione prima : prime) {
            for (LocalDate data : serie.dateSettimanali(prima.getFascia().getData())) {
                FasciaOraria fascia = prima.getFascia().conData(data);
                occorrenze.add(new Prenotazione(prima.getAula(), prima.getDocente(),
                        prima.getTipo(), prima.getDenominazione(), fascia, serie));
            }
        }
        verifica.verifica(occorrenze, Collections.<Prenotazione>emptyList());
        archivio.aggiungiPrenotazioni(occorrenze);
        occorrenze.sort(Prenotazione.ORDINE_CRONOLOGICO);
        return occorrenze;
    }

    /**
     * @brief Sostituisce i dati di p con quelli di nuova, se la nuova fascia
     * è libera (FI3.10).
     * @param p la prenotazione futura da modificare
     * @param nuova la prenotazione con i nuovi dati
     * @throws OperazioneNonValidaException se p è già passata o se nuova non è
     * valida o entra in conflitto
     */
    public void modifica(Prenotazione p, Prenotazione nuova)
            throws OperazioneNonValidaException {
        verifica.verificaNonPassata(p.getFascia());
        verifica.verifica(Collections.singletonList(nuova), Collections.singletonList(p));
        p.modifica(nuova.getAula(), nuova.getDocente(), nuova.getTipo(),
                nuova.getDenominazione(), nuova.getFascia());
        archivio.segnaModificato();
    }

    /**
     * @brief Applica la modifica solo alle occorrenze scelte di una serie
     * (FI3.15).
     * @param occorrenze le occorrenze selezionate da modificare
     * @param modello i nuovi dati da applicare (mantenendo la data di ciascuna
     * occorrenza)
     * @throws OperazioneNonValidaException se anche una sola modifica non è
     * valida o entra in conflitto
     */
    public void modificaOccorrenze(List<Prenotazione> occorrenze,
            Prenotazione modello)
            throws OperazioneNonValidaException {
        List<Prenotazione> nuove = new ArrayList<>();
        for (Prenotazione occ : occorrenze) {
            FasciaOraria fascia = modello.getFascia().conData(occ.getFascia().getData());
            nuove.add(new Prenotazione(modello.getAula(), modello.getDocente(),
                    modello.getTipo(), modello.getDenominazione(), fascia, occ.getSerie()));
        }
        verifica.verifica(nuove, occorrenze);
        for (int i = 0; i < occorrenze.size(); i++) {
            Prenotazione n = nuove.get(i);
            occorrenze.get(i).modifica(n.getAula(), n.getDocente(), n.getTipo(),
                    n.getDenominazione(), n.getFascia());
        }
        archivio.segnaModificato();
    }

    /**
     * @brief Cancella una singola prenotazione (FI3.12).
     * @param p la prenotazione da cancellare
     */
    public void cancella(Prenotazione p) {
        archivio.rimuoviPrenotazioni(Collections.singletonList(p));
    }

    /**
     * @brief Le occorrenze della serie a partire dalla data indicata (FI3.13).
     * @param serie la serie ricorrente
     * @param da la data iniziale (compresa)
     * @return le occorrenze della serie dalla data indicata in poi, in ordine
     * cronologico
     */
    public List<Prenotazione> occorrenzeDa(SerieRicorrente serie,
            LocalDate da) {
        List<Prenotazione> occorrenze = archivio.prenotazioniCon(p -> p.getSerie() == serie
                && !p.getFascia().getData().isBefore(da));
        occorrenze.sort(Prenotazione.ORDINE_CRONOLOGICO);
        return occorrenze;
    }

    /**
     * @brief Cancella le occorrenze della serie a partire dalla data indicata
     * (FI3.13).
     * @param serie la serie ricorrente
     * @param da la data iniziale da cui cancellare (compresa)
     */
    public void cancellaOccorrenzeDa(SerieRicorrente serie, LocalDate da) {
        archivio.rimuoviPrenotazioni(occorrenzeDa(serie, da));
    }
}