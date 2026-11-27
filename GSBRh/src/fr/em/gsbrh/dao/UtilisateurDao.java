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

public class UtilisateurDao {

    private Connection con;

    public UtilisateurDao() {
        this.con = Database.getInstance();
    }

    public UtilisateurDao(Connection con) {
        this.con = con;
    }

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

    public boolean insertUtilisateur(Utilisateur u) {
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
            ps.setDate(9, u.getDateEmbauche() != null ? Date.valueOf(u.getDateEmbauche()) : null);
            ps.setString(10, u.getMail());
            ps.setString(11, u.getRegion());
            ps.setString(12, u.getNumTel());
            ps.setString(13, u.getNumFix());
            ps.setString(14, u.getRole() != null ? u.getRole().getIdRole() : null);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion de l'utilisateur", e);
        }
    }

    public boolean updateUtilisateur(Utilisateur u) {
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

    public boolean deleteUtilisateur(String idUtilisateur) {
        String sql = "DELETE FROM utilisateur WHERE idUtilisateur = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'utilisateur " + idUtilisateur, e);
        }
    }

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
        String idRole = rs.getString("idRole");
        if (idRole != null) {
            u.setRole(new Role(idRole, rs.getString("roleLibelle")));
        }
        return u;
    }
}