package tn.esprim.gestionfoyer.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Une annee universitaire va du 1er septembre au 31 aout de l'annee suivante.
 * Tous les services (reservation, chambres non reservees, schedulers) passent par cette classe
 * pour etre d'accord sur "l'annee universitaire en cours".
 */
public final class AnneeUniversitaireUtils {

    private AnneeUniversitaireUtils() {
    }

    /** Annee de debut de l'annee universitaire contenant la date donnee (ex : 10/12/2026 -> 2026). */
    public static int anneeDebut(LocalDate date) {
        return date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
    }

    /** 1er septembre de l'annee universitaire (borne incluse). */
    public static Date debut(LocalDate date) {
        return toDate(LocalDate.of(anneeDebut(date), 9, 1));
    }

    /** 1er septembre de l'annee universitaire suivante (borne exclue). */
    public static Date fin(LocalDate date) {
        return toDate(LocalDate.of(anneeDebut(date) + 1, 9, 1));
    }

    /** Libelle sans "/" pour rester utilisable dans une URL : 2026-2027. */
    public static String libelle(LocalDate date) {
        int debut = anneeDebut(date);
        return debut + "-" + (debut + 1);
    }

    public static LocalDate toLocalDate(Date date) {
        if (date instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
