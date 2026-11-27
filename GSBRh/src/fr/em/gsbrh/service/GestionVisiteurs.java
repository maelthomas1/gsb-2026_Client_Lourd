package fr.em.gsbrh.service;

import fr.em.gsbrh.dao.FicheFraisDao;
import fr.em.gsbrh.dao.UtilisateurDao;
import fr.em.gsbrh.model.Utilisateur;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class GestionVisiteurs {

    private UtilisateurDao utilisateurDao;
    private FicheFraisDao ficheFraisDao;

    public GestionVisiteurs() {
        this.utilisateurDao = new UtilisateurDao();
        this.ficheFraisDao = new FicheFraisDao();
    }

    public GestionVisiteurs(UtilisateurDao utilisateurDao, FicheFraisDao ficheFraisDao) {
        this.utilisateurDao = utilisateurDao;
        this.ficheFraisDao = ficheFraisDao;
    }

    public Utilisateur seConnecter(String login, String mdp) {
        if (login == null || mdp == null) {
            return null;
        }
        return utilisateurDao.selectTous().stream()
                .filter(u -> login.equals(u.getLogin()) && mdp.equals(u.getMdp()))
                .findFirst()
                .orElse(null);
    }

    public List<Utilisateur> consulterParRegion(String region) {
        return utilisateurDao.selectParRegion(region);
    }

    public Utilisateur consulterParNomPrenom(String nom, String prenom) {
        if (nom == null || prenom == null) {
            return null;
        }
        return utilisateurDao.selectTous().stream()
                .filter(u -> nom.equalsIgnoreCase(u.getNom()) && prenom.equalsIgnoreCase(u.getPrenom()))
                .findFirst()
                .orElse(null);
    }

    public Utilisateur consulterParId(String idUtilisateur) {
        return utilisateurDao.selectParId(idUtilisateur);
    }

    public boolean enregistrerVisiteur(Utilisateur visiteur) {
        if (visiteur == null) {
            return false;
        }
        if (visiteur.getIdUtilisateur() == null || visiteur.getIdUtilisateur().isBlank()) {
            visiteur.setIdUtilisateur(UUID.randomUUID().toString().substring(0, 8));
        }
        if (visiteur.getLogin() == null || visiteur.getLogin().isBlank()) {
            visiteur.setLogin(genererLogin(visiteur.getNom(), visiteur.getPrenom()));
        }
        if (visiteur.getMdp() == null || visiteur.getMdp().isBlank()) {
            visiteur.setMdp(genererMotDePasse());
        }
        if (visiteur.getMail() == null || visiteur.getMail().isBlank()) {
            visiteur.setMail(genererMail(visiteur.getNom(), visiteur.getPrenom()));
        }
        return utilisateurDao.insertUtilisateur(visiteur);
    }

    public boolean modifierCoordonnees(Utilisateur visiteur) {
        if (visiteur == null || visiteur.getIdUtilisateur() == null) {
            return false;
        }
        return utilisateurDao.updateUtilisateur(visiteur);
    }

    public boolean changerRegion(String idUtilisateur, String region) {
        Utilisateur u = utilisateurDao.selectParId(idUtilisateur);
        if (u == null) {
            return false;
        }
        u.setRegion(region);
        return utilisateurDao.updateUtilisateur(u);
    }

    public boolean supprimerVisiteur(String idUtilisateur) {
        if (ficheFraisDao.aFichesNonRemboursees(idUtilisateur)) {
            return false;
        }
        return utilisateurDao.deleteUtilisateur(idUtilisateur);
    }

    public String genererLogin(String nom, String prenom) {
        String p = nettoyerChaine(prenom);
        String n = nettoyerChaine(nom);
        String initiale = p.isEmpty() ? "" : p.substring(0, 1);
        return (initiale + n).toLowerCase(Locale.ROOT);
    }

    public String genererMotDePasse() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    public String genererMail(String nom, String prenom) {
        String p = nettoyerChaine(prenom).toLowerCase(Locale.ROOT);
        String n = nettoyerChaine(nom).toLowerCase(Locale.ROOT);
        return p + "." + n + "@gsb.fr";
    }

    private String nettoyerChaine(String valeur) {
        if (valeur == null) {
            return "";
        }
        String normalise = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD);
        return normalise.replaceAll("\\p{M}", "").replaceAll("[^a-zA-Z0-9]", "");
    }
}