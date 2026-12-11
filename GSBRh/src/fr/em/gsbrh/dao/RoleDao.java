package fr.em.gsbrh.dao;

import fr.em.gsbrh.model.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO gérant la lecture des rôles en base de données (table role)
public class RoleDao implements DAO<Role, String> {

    // Connexion JDBC utilisée pour exécuter les requêtes SQL
    private Connection con;

    // Constructeur par défaut : récupère automatiquement la connexion à la base
    public RoleDao() {
        this.con = Database.getInstance();
    }

    // Constructeur avec connexion injectée : permet de passer une connexion déjà ouverte
    public RoleDao(Connection con) {
        this.con = con;
    }

    // Recherche et renvoie un rôle à partir de son identifiant, ou null s'il n'existe pas
    @Override
    public Role selectParId(String idRole) {
        String sql = "SELECT idRole, libelle FROM role WHERE idRole = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idRole);
            try (ResultSet rs = ps.executeQuery()) {
                // Un seul rôle attendu car idRole est la clé primaire
                if (rs.next()) {
                    return mapRole(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sélection du rôle " + idRole, e);
        }
        return null;
    }

    // Récupère la liste complète des rôles triée par libellé
    @Override
    public List<Role> selectTous() {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT idRole, libelle FROM role ORDER BY libelle";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Parcourt chaque ligne retournée et l'ajoute à la liste
            while (rs.next()) {
                roles.add(mapRole(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des rôles", e);
        }
        return roles;
    }

    // Table de référence : l'insertion n'est pas prévue via RoleDao
    @Override
    public boolean insert(Role obj) {
        throw new UnsupportedOperationException("L'insertion d'un rôle n'est pas supportée");
    }

    // Table de référence : la mise à jour n'est pas prévue via RoleDao
    @Override
    public boolean update(Role obj) {
        throw new UnsupportedOperationException("La mise à jour d'un rôle n'est pas supportée");
    }

    // Table de référence : la suppression n'est pas prévue via RoleDao
    @Override
    public boolean delete(String idRole) {
        throw new UnsupportedOperationException("La suppression d'un rôle n'est pas supportée");
    }

    // Transforme la ligne courante du ResultSet en un objet Role Java
    private Role mapRole(ResultSet rs) throws SQLException {
        return new Role(
                rs.getString("idRole"),
                rs.getString("libelle")
        );
    }
}