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

    public StatistiquesFrais() {
        this.ficheFraisDao = new FicheFraisDao();
        this.utilisateurDao = new UtilisateurDao();
    }

    public StatistiquesFrais(FicheFraisDao ficheFraisDao, UtilisateurDao utilisateurDao) {
        this.ficheFraisDao = ficheFraisDao;
        this.utilisateurDao = utilisateurDao;
    }

    public Map<Utilisateur, Integer> nbFichesHorsForfaitParVisiteur(String region, int mois) {
        Map<Utilisateur, Integer> resultat = new HashMap<>();
        for (Utilisateur u : utilisateurDao.selectParRegion(region)) {
            int count = 0;
            for (FicheFrais f : ficheFraisDao.selectParVisiteur(u.getIdUtilisateur())) {
                if (f.getMois() == mois) {
                    count += f.getLignesFraisHorsForfait().size();
                }
            }
            resultat.put(u, count);
        }
        return resultat;
    }

    public Map<Utilisateur, Double> montantTotalHorsForfaitParVisiteur(String region, int mois) {
        Map<Utilisateur, Double> resultat = new HashMap<>();
        for (Utilisateur u : utilisateurDao.selectParRegion(region)) {
            double total = 0.0;
            for (FicheFrais f : ficheFraisDao.selectParVisiteur(u.getIdUtilisateur())) {
                if (f.getMois() == mois) {
                    for (LigneFraisHorsForfait ligne : f.getLignesFraisHorsForfait()) {
                        total += ligne.getMontant();
                    }
                }
            }
            resultat.put(u, total);
        }
        return resultat;
    }

    public Map<Utilisateur, Double> montantTotalForfaitParVisiteur(String region, int mois) {
        Map<Utilisateur, Double> resultat = new HashMap<>();
        for (Utilisateur u : utilisateurDao.selectParRegion(region)) {
            double total = 0.0;
            for (FicheFrais f : ficheFraisDao.selectParVisiteur(u.getIdUtilisateur())) {
                if (f.getMois() == mois) {
                    for (LigneFraisForfait ligne : f.getLignesFraisForfait()) {
                        double prixUnitaire = ligne.getFraisForfait() != null
                                ? ligne.getFraisForfait().getMontant()
                                : 0.0;
                        total += ligne.getQuantite() * prixUnitaire;
                    }
                }
            }
            resultat.put(u, total);
        }
        return resultat;
    }

    public Map<String, Double> moyenneForfaitParRegion(int mois) {
        Map<String, Double> resultat = new HashMap<>();
        List<Utilisateur> tous = utilisateurDao.selectTous();
        Map<String, Double> sommeParRegion = new HashMap<>();
        Map<String, Integer> nbVisiteursParRegion = new HashMap<>();

        for (Utilisateur u : tous) {
            String region = u.getRegion() != null ? u.getRegion() : "Non renseignée";
            double totalVisiteur = 0.0;
            for (FicheFrais f : ficheFraisDao.selectParVisiteur(u.getIdUtilisateur())) {
                if (f.getMois() == mois) {
                    for (LigneFraisForfait ligne : f.getLignesFraisForfait()) {
                        double prixUnitaire = ligne.getFraisForfait() != null
                                ? ligne.getFraisForfait().getMontant()
                                : 0.0;
                        totalVisiteur += ligne.getQuantite() * prixUnitaire;
                    }
                }
            }
            sommeParRegion.merge(region, totalVisiteur, Double::sum);
            nbVisiteursParRegion.merge(region, 1, Integer::sum);
        }

        for (String region : sommeParRegion.keySet()) {
            int nb = nbVisiteursParRegion.getOrDefault(region, 1);
            resultat.put(region, sommeParRegion.get(region) / nb);
        }
        return resultat;
    }

    public Map<String, Double> moyenneHorsForfaitParRegion(int mois) {
        Map<String, Double> resultat = new HashMap<>();
        List<Utilisateur> tous = utilisateurDao.selectTous();
        Map<String, Double> sommeParRegion = new HashMap<>();
        Map<String, Integer> nbVisiteursParRegion = new HashMap<>();

        for (Utilisateur u : tous) {
            String region = u.getRegion() != null ? u.getRegion() : "Non renseignée";
            double totalVisiteur = 0.0;
            for (FicheFrais f : ficheFraisDao.selectParVisiteur(u.getIdUtilisateur())) {
                if (f.getMois() == mois) {
                    for (LigneFraisHorsForfait ligne : f.getLignesFraisHorsForfait()) {
                        totalVisiteur += ligne.getMontant();
                    }
                }
            }
            sommeParRegion.merge(region, totalVisiteur, Double::sum);
            nbVisiteursParRegion.merge(region, 1, Integer::sum);
        }

        for (String region : sommeParRegion.keySet()) {
            int nb = nbVisiteursParRegion.getOrDefault(region, 1);
            resultat.put(region, sommeParRegion.get(region) / nb);
        }
        return resultat;
    }

    public boolean exporterRecapPdf(String idUtilisateur, int mois) {
        Utilisateur u = utilisateurDao.selectParId(idUtilisateur);
        if (u == null) {
            return false;
        }
        List<FicheFrais> fiches = ficheFraisDao.selectParVisiteur(idUtilisateur).stream()
                .filter(f -> f.getMois() == mois)
                .toList();
        return !fiches.isEmpty();
    }
}