package fr.em.gsbrh.dao;

import fr.em.gsbrh.model.Role;
import fr.em.gsbrh.model.Utilisateur;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO gérant les requêtes SQL sur la table utilisateur et son rôle associé
public class UtilisateurDao implements DAO<Utilisateur, String> {

    // Connexion JDBC utilisée pour exécuter les requêtes SQL
    private Connection con;

    // Constructeur par défaut : récupère automatiquement la connexion à la base
    public UtilisateurDao() {
        this.con = Database.getInstance();
    }

    // Constructeur avec connexion injectée : permet de passer une connexion déjà ouverte
    public UtilisateurDao(Connection con) {
        this.con = con;
    }

    // Recherche un utilisateur par son identifiant avec son rôle (LEFT JOIN si aucun rôle n'est défini)
    @Override
    public Utilisateur selectParId(String idUtilisateur) {
        String sql = """
                SELECT u.idUtilisateur, u.nom, u.prenom, u.login, u.mdp, u.adresse,
                       u.cp, u.ville, u.dateEmbauche, u.mail, u.region, u.numTel, u.numFix,
                       r.idRole, r.libelle AS roleLibelle
                FROM utilisateur u
                LEFT JOIN role r ON u.idRole = r.idRole
                WHERE u.idUtilisateur = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUtilisateur(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sélection de l'utilisateur " + idUtilisateur, e);
        }
        return null;
    }

    // Récupère tous les utilisateurs d'une région donnée, triés par nom puis prénom
    public List<Utilisateur> selectParRegion(String region) {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = """
                SELECT u.idUtilisateur, u.nom, u.prenom, u.login, u.mdp, u.adresse,
                       u.cp, u.ville, u.dateEmbauche, u.mail, u.region, u.numTel, u.numFix,
                       r.idRole, r.libelle AS roleLibelle
                FROM utilisateur u
                LEFT JOIN role r ON u.idRole = r.idRole
                WHERE u.region = ?
                ORDER BY u.nom, u.prenom
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, region);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    utilisateurs.add(mapUtilisateur(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sélection des utilisateurs pour la région " + region, e);
        }
        return utilisateurs;
    }

    // Charge d'abord l'utilisateur puis rattache ses fiches de frais via ficheFraisDao
    public Utilisateur selectParIdAvecFiches(String idUtilisateur, FicheFraisDao ficheFraisDao) {
        Utilisateur u = selectParId(idUtilisateur);
        if (u != null && ficheFraisDao != null) {
            ficheFraisDao.selectParVisiteur(u);
        }
        return u;
    }

    // Récupère l'ensemble des utilisateurs triés par nom puis prénom
    @Override
    public List<Utilisateur> selectTous() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = """
                SELECT u.idUtilisateur, u.nom, u.prenom, u.login, u.mdp, u.adresse,
                       u.cp, u.ville, u.dateEmbauche, u.mail, u.region, u.numTel, u.numFix,
                       r.idRole, r.libelle AS roleLibelle
                FROM utilisateur u
                LEFT JOIN role r ON u.idRole = r.idRole
                ORDER BY u.nom, u.prenom
                """;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                utilisateurs.add(mapUtilisateur(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sélection de tous les utilisateurs", e);
        }
        return utilisateurs;
    }

    // Insère un nouvel utilisateur en base et renvoie vrai si au moins une ligne est ajoutée
    @Override
    public boolean insert(Utilisateur u) {
        String sql = """
                INSERT INTO utilisateur (
                    idUtilisateur, nom, prenom, login, mdp, adresse, cp, ville,
                    dateEmbauche, mail, region, numTel, numFix, idRole
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getIdUtilisateur());
            ps.setString(2, u.getNom());
            ps.setString(3, u.getPrenom());
            ps.setString(4, u.getLogin());
            ps.setString(5, u.getMdp());
            ps.setString(6, u.getAdresse());
            ps.setString(7, u.getCp());
            ps.setString(8, u.getVille());
            // Convertit LocalDate en java.sql.Date si présente
            ps.setDate(9, u.getDateEmbauche() != null ? Date.valueOf(u.getDateEmbauche()) : null);
            ps.setString(10, u.getMail());
            ps.setString(11, u.getRegion());
            ps.setString(12, u.getNumTel());
            ps.setString(13, u.getNumFix());
            // Récupère l'id du rôle uniquement si un rôle est associé
            ps.setString(14, u.getRole() != null ? u.getRole().getIdRole() : null);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion de l'utilisateur", e);
        }
    }

    // Met à jour les informations d'un utilisateur existant à partir de son idUtilisateur
    @Override
    public boolean update(Utilisateur u) {
        String sql = """
                UPDATE utilisateur
                SET nom = ?, prenom = ?, login = ?, mdp = ?, adresse = ?, cp = ?,
                    ville = ?, dateEmbauche = ?, mail = ?, region = ?,
                    numTel = ?, numFix = ?, idRole = ?
                WHERE idUtilisateur = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getLogin());
            ps.setString(4, u.getMdp());
            ps.setString(5, u.getAdresse());
            ps.setString(6, u.getCp());
            ps.setString(7, u.getVille());
            ps.setDate(8, u.getDateEmbauche() != null ? Date.valueOf(u.getDateEmbauche()) : null);
            ps.setString(9, u.getMail());
            ps.setString(10, u.getRegion());
            ps.setString(11, u.getNumTel());
            ps.setString(12, u.getNumFix());
            ps.setString(13, u.getRole() != null ? u.getRole().getIdRole() : null);
            ps.setString(14, u.getIdUtilisateur());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour de l'utilisateur " + u.getIdUtilisateur(), e);
        }
    }

    // Supprime un utilisateur en base à partir de son identifiant
    @Override
    public boolean delete(String idUtilisateur) {
        String sql = "DELETE FROM utilisateur WHERE idUtilisateur = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'utilisateur " + idUtilisateur, e);
        }
    }

    // Transforme la ligne courante du ResultSet en un objet Utilisateur complet avec son Role
    private Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("dateEmbauche");
        Utilisateur u = new Utilisateur(
                rs.getString("idUtilisateur"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("login"),
                rs.getString("mdp"),
                rs.getString("adresse"),
                rs.getString("cp"),
                rs.getString("ville"),
                sqlDate != null ? sqlDate.toLocalDate() : null,
                rs.getString("mail"),
                rs.getString("region"),
                rs.getString("numTel"),
                rs.getString("numFix")
        );
        // Associe l'objet Role si un identifiant de rôle est présent sur la ligne
        String idRole = rs.getString("idRole");
        if (idRole != null) {
            u.setRole(new Role(idRole, rs.getString("roleLibelle")));
        }
        return u;
    }
}