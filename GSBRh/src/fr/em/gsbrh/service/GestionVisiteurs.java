package fr.em.gsbrh.service;

import fr.em.gsbrh.dao.FicheFraisDao;
import fr.em.gsbrh.dao.RoleDao;
import fr.em.gsbrh.dao.UtilisateurDao;
import fr.em.gsbrh.model.Role;
import fr.em.gsbrh.model.Utilisateur;
import fr.em.gsbrh.utils.RegionUtils;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

// Classe métier gérant les opérations RH et les règles liées aux visiteurs
public class GestionVisiteurs {

    // DAO utilisé pour lire et modifier les utilisateurs en base
    private UtilisateurDao utilisateurDao;

    // DAO utilisé pour vérifier l'état des fiches de frais d'un visiteur
    private FicheFraisDao ficheFraisDao;

    // Constructeur par défaut : crée les DAO en utilisant la même connexion à la base
    public GestionVisiteurs() {
        this.utilisateurDao = new UtilisateurDao();
        this.ficheFraisDao = new FicheFraisDao();
    }

    // Constructeur avec injection des DAO (pratique pour les tests ou partager des instances)
    public GestionVisiteurs(UtilisateurDao utilisateurDao, FicheFraisDao ficheFraisDao) {
        this.utilisateurDao = utilisateurDao;
        this.ficheFraisDao = ficheFraisDao;
    }

    // Authentifie un utilisateur via son login et son mot de passe, ou renvoie null si invalide
    public Utilisateur seConnecter(String login, String mdp) {
        if (login == null || mdp == null) {
            return null;
        }
        return utilisateurDao.selectTous().stream()
                .filter(u -> login.equals(u.getLogin()) && mdp.equals(u.getMdp()))
                .findFirst()
                .orElse(null);
    }

    // Récupère la liste des utilisateurs d'une région donnée
    public List<Utilisateur> consulterParRegion(String region) {
        return utilisateurDao.selectParRegion(region);
    }

    // Recherche un utilisateur par nom et prénom
    public Utilisateur consulterParNomPrenom(String nom, String prenom) {
        if (nom == null || prenom == null) {
            return null;
        }
        return utilisateurDao.selectTous().stream()
                .filter(u -> nom.equalsIgnoreCase(u.getNom()) && prenom.equalsIgnoreCase(u.getPrenom()))
                .findFirst()
                .orElse(null);
    }

    // Récupère un utilisateur à partir de son identifiant
    public Utilisateur consulterParId(String idUtilisateur) {
        return utilisateurDao.selectParId(idUtilisateur);
    }

    // Génère un identifiant selon la nomenclature prévue (à adapter à la règle de ton sujet, ex. a12)
    public String genererIdUtilisateur() {
        // Récupère les identifiants existants pour trouver le prochain numéro disponible
        int maxNum = 0;
        for (Utilisateur u : utilisateurDao.selectTous()) {
            String id = u.getIdUtilisateur();
            if (id != null && id.length() > 1) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore les identifiants qui ne suivent pas le format lettre + nombre
                }
            }
        }
        return "a" + (maxNum + 1);
    }

    // Prépare les champs manquants (id, login, mot de passe, mail, région) puis insère le visiteur
    public boolean enregistrerVisiteur(Utilisateur visiteur) {
        if (visiteur == null) {
            return false;
        }
    // Attribue le rôle visiteur par défaut si aucun rôle n'est renseigné
        if (visiteur.getRole() == null) {
            Role roleParDefaut = new RoleDao().selectParId("VIS");
            if (roleParDefaut != null) {
                visiteur.setRole(roleParDefaut);
            }
        }
        // Génère un identifiant selon la règle métier si aucun id n'est renseigné
        if (visiteur.getIdUtilisateur() == null || visiteur.getIdUtilisateur().isBlank()) {
            visiteur.setIdUtilisateur(genererIdUtilisateur());
        }
        // Génère automatiquement login, mot de passe et mail s'ils ne sont pas renseignés
        if (visiteur.getLogin() == null || visiteur.getLogin().isBlank()) {
            visiteur.setLogin(genererLogin(visiteur.getNom(), visiteur.getPrenom()));
        }
        if (visiteur.getMdp() == null || visiteur.getMdp().isBlank()) {
            visiteur.setMdp(genererMotDePasse());
        }
        if (visiteur.getMail() == null || visiteur.getMail().isBlank()) {
            visiteur.setMail(genererMail(visiteur.getNom(), visiteur.getPrenom()));
        }
        // Assigne automatiquement la région à partir des 2 premiers chiffres du code postal si absente
        if ((visiteur.getRegion() == null || visiteur.getRegion().isBlank()) && visiteur.getCp() != null) {
            String regionCalculee = RegionUtils.determinerRegionDepuisCp(visiteur.getCp());
            if (regionCalculee != null) {
                visiteur.setRegion(regionCalculee);
            }
        }
        return utilisateurDao.insert(visiteur);
    }

    // Met à jour les informations d'un visiteur existant et recalcule la région si nécessaire
    public boolean modifierCoordonnees(Utilisateur visiteur) {
        if (visiteur == null || visiteur.getIdUtilisateur() == null) {
            return false;
        }
        // Met à jour automatiquement la région selon le code postal si elle n'est pas forcée
        if ((visiteur.getRegion() == null || visiteur.getRegion().isBlank()) && visiteur.getCp() != null) {
            String regionCalculee = RegionUtils.determinerRegionDepuisCp(visiteur.getCp());
            if (regionCalculee != null) {
                visiteur.setRegion(regionCalculee);
            }
        }
        return utilisateurDao.update(visiteur);
    }

    // Modifie uniquement la région d'un utilisateur puis sauvegarde en base
    public boolean changerRegion(String idUtilisateur, String region) {
        Utilisateur u = utilisateurDao.selectParId(idUtilisateur);
        if (u == null) {
            return false;
        }
        u.setRegion(region);
        return utilisateurDao.update(u);
    }

    // Supprime un visiteur uniquement s'il n'a aucune fiche de frais non remboursée
    public boolean supprimerVisiteur(String idUtilisateur) {
        if (ficheFraisDao.visiteurFichesNonRemboursees(idUtilisateur)) {
            return false;
        }
        return utilisateurDao.delete(idUtilisateur);
    }

    // Génère un login au format "initialePrénom + nom" en minuscules sans accents
    public String genererLogin(String nom, String prenom) {
        String p = nettoyerChaine(prenom);
        String n = nettoyerChaine(nom);
        String initiale = p.isEmpty() ? "" : p.substring(0, 1);
        return (initiale + n).toLowerCase(Locale.ROOT);
    }

    // Génère un mot de passe aléatoire de 12 caractères alphanumériques
    public String genererMotDePasse() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    // Génère une adresse e-mail professionnelle au format "prenom.nom@gsb.fr"
    public String genererMail(String nom, String prenom) {
        String p = nettoyerChaine(prenom).toLowerCase(Locale.ROOT);
        String n = nettoyerChaine(nom).toLowerCase(Locale.ROOT);
        return p + "." + n + "@gsb.fr";
    }

    // Supprime les accents et caractères spéciaux pour fiabiliser login et e-mail
    private String nettoyerChaine(String valeur) {
        if (valeur == null) {
            return "";
        }
        // Décompose les caractères accentués puis retire les signes diacritiques (\p{M})
        String normalise = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD);
        return normalise.replaceAll("\\p{M}", "").replaceAll("[^a-zA-Z0-9]", "");
    }
}