package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Definisce la griglia settimanale e oraria prenotabile (ED3.4, ED3.5).
 * @author anton
 */
public final class GrigliaOraria {
    /**
     * @brief Ora di apertura della griglia oraria (8:30).
     */
    public static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);
    /**
     * @brief Ora di chiusura della griglia oraria (18:30).
     */
    public static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 30);

    /**
     * @brief Passo tra due orari consecutivi della griglia (ED3.5).
     */
    public static final Duration PASSO = Duration.ofHours(1);

    private GrigliaOraria() {
    }

    /**
     * @brief Controlla se la data è un giorno lavorativo dal lunedì al venerdì (ED3.4).
     * @param data giorno da controllare
     * @return true se dal lunedì al venerdì, false nel weekend
     * @throws IllegalArgumentException se data è null
     */
    public static boolean isGiornoPrenotabile(LocalDate data) {
        Controlli.richiediPresente(data, "data");
        DayOfWeek giorno = data.getDayOfWeek();
        return giorno != DayOfWeek.SATURDAY && giorno != DayOfWeek.SUNDAY;
    }

    /**
     * @brief Controlla se l'orario cade sulla griglia 8:30, 9:30, ..., 18:30 (ED3.5).
     * @param ora orario da controllare
     * @return true se è tra apertura e chiusura a distanza multipla di PASSO
     * @throws IllegalArgumentException se ora è null
     */
    public static boolean isSullaGriglia(LocalTime ora) {
        Controlli.richiediPresente(ora, "ora");
        if (ora.isBefore(ORA_APERTURA) || ora.isAfter(ORA_CHIUSURA)) {
            return false;
        }
        long distanza = Duration.between(ORA_APERTURA, ora).toNanos();
        return distanza % PASSO.toNanos() == 0;
    }

    /**
     * @brief Restituisce gli 11 orari disponibili sulla griglia da 8:30 a 18:30 (ED3.5).
     * @return lista non modificabile degli orari
     */
    public static List<LocalTime> orari() {
        List<LocalTime> orari = new ArrayList<>();
        for (LocalTime ora = ORA_APERTURA; !ora.isAfter(ORA_CHIUSURA); ora = ora.plus(PASSO)) {
            orari.add(ora);
        }
        return Collections.unmodifiableList(orari);
    }

    /**
     * @brief Restituisce le 10 fasce da 1 ora di un giorno lavorativo (IU2.3).
     * @param data giorno lavorativo
     * @return lista non modificabile delle 10 fasce (8:30-9:30 ... 17:30-18:30)
     * @throws IllegalArgumentException se data è null o nel weekend
     */
    public static List<FasciaOraria> fasceDelGiorno(LocalDate data) {
        if (!isGiornoPrenotabile(data)) {
            throw new IllegalArgumentException("Le prenotazioni sono possibili solo dal lunedì al venerdì");
        }
        List<FasciaOraria> fasce = new ArrayList<>();
        for (LocalTime inizio = ORA_APERTURA; inizio.isBefore(ORA_CHIUSURA); inizio = inizio.plus(PASSO)) {
            fasce.add(new FasciaOraria(data, inizio, inizio.plus(PASSO)));
        }
        return Collections.unmodifiableList(fasce);
    }

    /**
     * @brief Restituisce i 5 giorni lavorativi (lunedì-venerdì) della settimana che contiene giorno (FI3.1).
     * @param giorno una data qualsiasi della settimana (anche sabato o domenica)
     * @return lista non modificabile dal lunedì al venerdì di quella settimana
     * @throws IllegalArgumentException se giorno è null
     */
    public static List<LocalDate> giorniDellaSettimana(LocalDate giorno) {
        Controlli.richiediPresente(giorno, "data");
        LocalDate lunedi = giorno.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<LocalDate> giorni = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            giorni.add(lunedi.plusDays(i));
        }
        return Collections.unmodifiableList(giorni);
    }
}