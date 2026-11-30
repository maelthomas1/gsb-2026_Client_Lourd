package fr.em.gsbrh.utils;

// Utilitaire permettant de déterminer la région à partir du code postal
public class RegionUtils {

    // Déduit la région à partir des 2 premiers chiffres du code postal (ou null si inconnu/invalide)
    public static String determinerRegionDepuisCp(String cp) {
        if (cp == null) {
            return null;
        }
        String codeNettoye = cp.trim();
        if (codeNettoye.length() < 2) {
            return null;
        }

        // Cas particulier de la Corse (20Axx / 20Bxx ou 20xxx selon les jeux de données)
        if (codeNettoye.startsWith("20")) {
            return "CORSE";
        }

        String dept = codeNettoye.substring(0, 2);

        return switch (dept) {
            // Normandie
            case "14", "27", "50", "61", "76" -> "NORMANDIE";

            // Hauts-de-France
            case "02", "59", "60", "62", "80" -> "HAUTS-DE-FRANCE";

            // Île-de-France
            case "75", "77", "78", "91", "92", "93", "94", "95" -> "ÎLE-DE-FRANCE";

            // Bretagne
            case "22", "29", "35", "56" -> "BRETAGNE";

            // Pays de la Loire
            case "44", "49", "53", "72", "85" -> "PAYS DE LA LOIRE";

            // Centre-Val de Loire
            case "18", "28", "36", "37", "41", "45" -> "CENTRE-VAL DE LOIRE";

            // Grand Est
            case "08", "10", "51", "52", "54", "55", "57", "67", "68", "88" -> "GRAND EST";

            // Bourgogne-Franche-Comté
            case "21", "25", "39", "58", "70", "71", "89", "90" -> "BOURGOGNE-FRANCHE-COMTÉ";

            // Nouvelle-Aquitaine
            case "16", "17", "19", "23", "24", "33", "40", "47", "64", "79", "86", "87" -> "NOUVELLE-AQUITAINE";

            // Auvergne-Rhône-Alpes
            case "01", "03", "07", "15", "26", "38", "42", "43", "63", "69", "73", "74" -> "AUVERGNE-RHÔNE-ALPES";

            // PACA (Provence-Alpes-Côte d'Azur)
            case "04", "05", "06", "13", "83", "84" -> "PACA";

            // Occitanie
            case "09", "11", "12", "30", "31", "32", "34", "46", "48", "65", "66", "81", "82" -> "OCCITANIE";

            default -> null;
        };
    }
}