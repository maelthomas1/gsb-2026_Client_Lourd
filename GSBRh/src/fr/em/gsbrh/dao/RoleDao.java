package fr.em.gsbrh.dao;

import fr.em.gsbrh.model.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoleDao {

    private Connection con;

    public RoleDao() {
        this.con = Database.getInstance();
    }

    public RoleDao(Connection con) {
        this.con = con;
    }

    public Role selectParId(String idRole) {
        String sql = "SELECT idRole, libelle FROM role WHERE idRole = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idRole);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRole(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sélection du rôle " + idRole, e);
        }
        return null;
    }

    public List<Role> selectTous() {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT idRole, libelle FROM role ORDER BY libelle";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(mapRole(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des rôles", e);
        }
        return roles;
    }

    private Role mapRole(ResultSet rs) throws SQLException {
        return new Role(
                rs.getString("idRole"),
                rs.getString("libelle")
        );
    }
}