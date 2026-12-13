package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.util.regex.Pattern;

/**
 *
 * @author paolo
 */
final class Controlli {

    static final String DOMINIO_EMAIL = "@unisa.it";

    private Controlli() {

    }

    /**
     * @brief controlla che un campo sia sempre inserito
     *
     */
    static String richiediTesto(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {

            throw new IllegalArgumentException("Il campo " + campo + " è obbligatorio");

        }
        return valore.trim();
    }

    /**
     * @brief Controlla che un nome o un cognome contenga solo lettere, anche accentate,
     * con spazi, apostrofi o trattini tra una parte e l'altra (ED2.1).
     * @param valore il testo da controllare
     * @param campo il nome del campo, per il messaggio d'errore
     * @return il testo senza spazi iniziali e finali
     * @throws IllegalArgumentException se è vuoto o contiene numeri o simboli
     */
    static String richiediNome(String valore, String campo) {
        String nome = richiediTesto(valore, campo);
        if (!nome.matches("\\p{L}+([ '’-]\\p{L}+)*")) {
            throw new IllegalArgumentException("Il campo " + campo
                    + " può contenere solo lettere, spazi, apostrofi e trattini");
        }
        return nome;
    }

    /**
     * @brief controlla che il valore del campo sia sempre positivo
     */

    static int richiediPositivo(int valore, String campo) {

        if (valore <= 0) {
            throw new IllegalArgumentException("Il campo " + campo + " deve contenere un numero POSITIVO.");
        }
        return valore;
    }

    /**
     * @brief controlla che il valore sia un'e-mail istituzionale @unisa.it
     * @param valore l'e-mail da controllare
     * @return l'e-mail ripulita e in minuscolo
     * @throws IllegalArgumentException se è vuota o non è un indirizzo @unisa.it
     */
    static String richiediEmailUnisa(String valore) {
        String email = richiediTesto(valore, "e-mail").toLowerCase();
        // almeno un carattere senza spazi né @, poi esattamente @unisa.it alla fine
        if (!email.matches("[^\\s@]+" + Pattern.quote(DOMINIO_EMAIL))) {
            throw new IllegalArgumentException(
                    "L'e-mail deve essere un indirizzo " + DOMINIO_EMAIL);
        }
        return email;
    }
    public static <T> T richiediPresente(T valore, String campo) {
        if (valore == null) {
            throw new IllegalArgumentException("Il campo " + campo + " è obbligatorio");
        }
        return valore;
    }
}
