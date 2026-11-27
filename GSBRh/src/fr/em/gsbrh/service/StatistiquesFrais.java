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

public class StatistiquesFrais {

    private FicheFraisDao ficheFraisDao;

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

    // Calcule le total des frais forfaitisés d'un utilisateur pour un mois donné
    private double calculerTotalForfaitMois(Utilisateur u, int mois) {
        double total = 0.0;
        for (FicheFrais f : u.getFichesFrais()) {
            // Filtre uniquement les fiches correspondant au mois demandé
            if (f.getMois() == mois) {
                for (LigneFraisForfait ligne : f.getLignesFraisForfait()) {
                    // Récupère le prix unitaire du forfait si présent, sinon 0.0
                    double prixUnitaire = ligne.getFraisForfait() != null
                            ? ligne.getFraisForfait().getMontant()
                            : 0.0;
                    total += ligne.getQuantite() * prixUnitaire;
                }
            }
        }
        return total;
    }

    // Calcule le total des frais hors forfait d'un utilisateur pour un mois donné
    private double calculerTotalHorsForfaitMois(Utilisateur u, int mois) {
        double total = 0.0;
        for (FicheFrais f : u.getFichesFrais()) {
            if (f.getMois() == mois) {
                for (LigneFraisHorsForfait ligne : f.getLignesFraisHorsForfait()) {
                    total += ligne.getMontant();
                }
            }
        }
        return total;
    }

    // Compte le nombre de lignes hors forfait par visiteur sur une région et un mois donnés
    public Map<Utilisateur, Integer> nbFichesHorsForfaitParVisiteur(String region, int mois) {
        Map<Utilisateur, Integer> resultat = new HashMap<>();
        List<Utilisateur> utilisateurs = utilisateurDao.selectParRegion(region);
        chargerFichesVisiteurs(utilisateurs);

        for (Utilisateur u : utilisateurs) {
            int count = 0;
            for (FicheFrais f : u.getFichesFrais()) {
                if (f.getMois() == mois) {
                    count += f.getLignesFraisHorsForfait().size();
                }
            }
            resultat.put(u, count);
        }
        return resultat;
    }

    // Calcule le montant total hors forfait par visiteur sur une région et un mois donnés
    public Map<Utilisateur, Double> montantTotalHorsForfaitParVisiteur(String region, int mois) {
        Map<Utilisateur, Double> resultat = new HashMap<>();
        List<Utilisateur> utilisateurs = utilisateurDao.selectParRegion(region);
        chargerFichesVisiteurs(utilisateurs);

        for (Utilisateur u : utilisateurs) {
            resultat.put(u, calculerTotalHorsForfaitMois(u, mois));
        }
        return resultat;
    }

    // Calcule le montant total forfaitisé par visiteur sur une région et un mois donnés
    public Map<Utilisateur, Double> montantTotalForfaitParVisiteur(String region, int mois) {
        Map<Utilisateur, Double> resultat = new HashMap<>();
        List<Utilisateur> utilisateurs = utilisateurDao.selectParRegion(region);
        chargerFichesVisiteurs(utilisateurs);

        for (Utilisateur u : utilisateurs) {
            resultat.put(u, calculerTotalForfaitMois(u, mois));
        }
        return resultat;
    }

    // Calcule la moyenne des frais forfaitisés par visiteur pour chaque région sur un mois donné
    public Map<String, Double> moyenneForfaitParRegion(int mois) {
        Map<String, Double> resultat = new HashMap<>();
        List<Utilisateur> tous = utilisateurDao.selectTous();
        chargerFichesVisiteurs(tous);

        // Cumule les montants et le nombre de visiteurs par région
        Map<String, Double> sommeParRegion = new HashMap<>();
        Map<String, Integer> nbVisiteursParRegion = new HashMap<>();

        for (Utilisateur u : tous) {
            String region = u.getRegion() != null ? u.getRegion() : "Non renseignée";
            double totalVisiteur = calculerTotalForfaitMois(u, mois);
            sommeParRegion.merge(region, totalVisiteur, Double::sum);
            nbVisiteursParRegion.merge(region, 1, Integer::sum);
        }

        // Calcule la moyenne par région
        for (String region : sommeParRegion.keySet()) {
            int nb = nbVisiteursParRegion.getOrDefault(region, 1);
            resultat.put(region, sommeParRegion.get(region) / nb);
        }
        return resultat;
    }

    // Calcule la moyenne des frais hors forfait par visiteur pour chaque région sur un mois donné
    public Map<String, Double> moyenneHorsForfaitParRegion(int mois) {
        Map<String, Double> resultat = new HashMap<>();
        List<Utilisateur> tous = utilisateurDao.selectTous();
        chargerFichesVisiteurs(tous);

        // Cumule les montants et le nombre de visiteurs par région
        Map<String, Double> sommeParRegion = new HashMap<>();
        Map<String, Integer> nbVisiteursParRegion = new HashMap<>();

        for (Utilisateur u : tous) {
            String region = u.getRegion() != null ? u.getRegion() : "Non renseignée";
            double totalVisiteur = calculerTotalHorsForfaitMois(u, mois);
            sommeParRegion.merge(region, totalVisiteur, Double::sum);
            nbVisiteursParRegion.merge(region, 1, Integer::sum);
        }

        // Calcule la moyenne par région
        for (String region : sommeParRegion.keySet()) {
            int nb = nbVisiteursParRegion.getOrDefault(region, 1);
            resultat.put(region, sommeParRegion.get(region) / nb);
        }
        return resultat;
    }
}