package fr.em.gsbrh.service;

import fr.em.gsbrh.dao.FicheFraisDao;
import fr.em.gsbrh.dao.UtilisateurDao;
import fr.em.gsbrh.model.FicheFrais;
import fr.em.gsbrh.model.LigneFraisForfait;
import fr.em.gsbrh.model.LigneFraisHorsForfait;
import fr.em.gsbrh.model.Utilisateur;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Classe métier calculant les statistiques de frais par visiteur et par région
public class StatistiquesFrais {

    // DAO utilisé pour récupérer et rattacher les fiches de frais
    private FicheFraisDao ficheFraisDao;

    // DAO utilisé pour récupérer les utilisateurs et leurs régions
    private UtilisateurDao utilisateurDao;

    // Constructeur par défaut : crée les DAO en utilisant la même connexion à la base
    public StatistiquesFrais() {
        this.ficheFraisDao = new FicheFraisDao();
        this.utilisateurDao = new UtilisateurDao();
    }

    // Constructeur avec DAO injectés (pratique pour les tests ou partager des instances)
    public StatistiquesFrais(FicheFraisDao ficheFraisDao, UtilisateurDao utilisateurDao) {
        this.ficheFraisDao = ficheFraisDao;
        this.utilisateurDao = utilisateurDao;
    }

    // Charge les fiches de chaque utilisateur et les rattache à son objet en mémoire
    private void chargerFichesVisiteurs(List<Utilisateur> utilisateurs) {
        for (Utilisateur u : utilisateurs) {
            ficheFraisDao.selectParVisiteur(u);
        }
    }

    // Vérifie si une fiche correspond bien à l'année et au mois ciblés
    private boolean correspondPeriode(FicheFrais f, int annee, int mois) {
        return f.getAnnee() == annee && f.getMois() == mois;
    }

    // Calcule le total des frais forfaitisés d'un utilisateur pour une année et un mois donnés
    private double calculerTotalForfaitPeriode(Utilisateur u, int annee, int mois) {
        double total = 0.0;
        for (FicheFrais f : u.getFichesFrais()) {
            // Filtre strictement sur l'année et le mois pour éviter de mélanger deux années
            if (correspondPeriode(f, annee, mois)) {
                for (LigneFraisForfait ligne : f.getLignesFraisForfait()) {
                    double prixUnitaire = ligne.getFraisForfait() != null
                            ? ligne.getFraisForfait().getMontant()
                            : 0.0;
                    total += ligne.getQuantite() * prixUnitaire;
                }
            }
        }
        return total;
    }

    // Calcule le total des frais hors forfait d'un utilisateur pour une année et un mois donnés
    private double calculerTotalHorsForfaitPeriode(Utilisateur u, int annee, int mois) {
        double total = 0.0;
        for (FicheFrais f : u.getFichesFrais()) {
            // Filtre strictement sur l'année et le mois pour éviter de mélanger deux années
            if (correspondPeriode(f, annee, mois)) {
                for (LigneFraisHorsForfait ligne : f.getLignesFraisHorsForfait()) {
                    total += ligne.getMontant();
                }
            }
        }
        return total;
    }

    // Compte le nombre de lignes hors forfait par visiteur sur une région, une année et un mois donnés
    public Map<Utilisateur, Integer> nbFichesHorsForfaitParVisiteur(String region, int annee, int mois) {
        Map<Utilisateur, Integer> resultat = new HashMap<>();
        List<Utilisateur> utilisateurs = utilisateurDao.selectParRegion(region);
        chargerFichesVisiteurs(utilisateurs);

        for (Utilisateur u : utilisateurs) {
            int count = 0;
            for (FicheFrais f : u.getFichesFrais()) {
                if (correspondPeriode(f, annee, mois)) {
                    count += f.getLignesFraisHorsForfait().size();
                }
            }
            resultat.put(u, count);
        }
        return resultat;
    }

    // Calcule le montant total hors forfait par visiteur sur une région, une année et un mois donnés
    public Map<Utilisateur, Double> montantTotalHorsForfaitParVisiteur(String region, int annee, int mois) {
        Map<Utilisateur, Double> resultat = new HashMap<>();
        List<Utilisateur> utilisateurs = utilisateurDao.selectParRegion(region);
        chargerFichesVisiteurs(utilisateurs);

        for (Utilisateur u : utilisateurs) {
            resultat.put(u, calculerTotalHorsForfaitPeriode(u, annee, mois));
        }
        return resultat;
    }

    // Calcule le montant total forfaitisé par visiteur sur une région, une année et un mois donnés
    public Map<Utilisateur, Double> montantTotalForfaitParVisiteur(String region, int annee, int mois) {
        Map<Utilisateur, Double> resultat = new HashMap<>();
        List<Utilisateur> utilisateurs = utilisateurDao.selectParRegion(region);
        chargerFichesVisiteurs(utilisateurs);

        for (Utilisateur u : utilisateurs) {
            resultat.put(u, calculerTotalForfaitPeriode(u, annee, mois));
        }
        return resultat;
    }

    // Calcule la moyenne des frais forfaitisés par visiteur pour chaque région sur une période donnée
    public Map<String, Double> moyenneForfaitParRegion(int annee, int mois) {
        Map<String, Double> resultat = new HashMap<>();
        List<Utilisateur> tous = utilisateurDao.selectTous();
        chargerFichesVisiteurs(tous);

        Map<String, Double> sommeParRegion = new HashMap<>();
        Map<String, Integer> nbVisiteursParRegion = new HashMap<>();

        for (Utilisateur u : tous) {
            String region = u.getRegion() != null ? u.getRegion() : "Non renseignée";
            double totalVisiteur = calculerTotalForfaitPeriode(u, annee, mois);
            sommeParRegion.merge(region, totalVisiteur, Double::sum);
            nbVisiteursParRegion.merge(region, 1, Integer::sum);
        }

        for (String region : sommeParRegion.keySet()) {
            int nb = nbVisiteursParRegion.getOrDefault(region, 1);
            resultat.put(region, sommeParRegion.get(region) / nb);
        }
        return resultat;
    }

    // Calcule la moyenne des frais hors forfait par visiteur pour chaque région sur une période donnée
    public Map<String, Double> moyenneHorsForfaitParRegion(int annee, int mois) {
        Map<String, Double> resultat = new HashMap<>();
        List<Utilisateur> tous = utilisateurDao.selectTous();
        chargerFichesVisiteurs(tous);

        Map<String, Double> sommeParRegion = new HashMap<>();
        Map<String, Integer> nbVisiteursParRegion = new HashMap<>();

        for (Utilisateur u : tous) {
            String region = u.getRegion() != null ? u.getRegion() : "Non renseignée";
            double totalVisiteur = calculerTotalHorsForfaitPeriode(u, annee, mois);
            sommeParRegion.merge(region, totalVisiteur, Double::sum);
            nbVisiteursParRegion.merge(region, 1, Integer::sum);
        }

        for (String region : sommeParRegion.keySet()) {
            int nb = nbVisiteursParRegion.getOrDefault(region, 1);
            resultat.put(region, sommeParRegion.get(region) / nb);
        }
        return resultat;
    }
}