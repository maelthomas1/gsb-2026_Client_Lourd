package fr.em.gsbrh.dao;

import fr.em.gsbrh.model.EtatFrais;
import fr.em.gsbrh.model.FicheFrais;
import fr.em.gsbrh.model.Utilisateur;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FicheFraisDao {

    private Connection con;

    public FicheFraisDao() {
        this.con = Database.getInstance();
    }

    public FicheFraisDao(Connection con) {
        this.con = con;
    }

    public List<FicheFrais> selectParVisiteur(String idUtilisateur) {
        List<FicheFrais> fiches = new ArrayList<>();
        String sql = """
                SELECT f.idFiche, f.annee, f.mois, f.nbJustificatifs, f.montantValide, f.dateModif,
                       f.idVisiteur, e.idEtat, e.libelle AS etatLibelle
                FROM fichefrais f
                LEFT JOIN etatfrais e ON f.idEtat = e.idEtat
                WHERE f.idVisiteur = ?
                ORDER BY f.annee DESC, f.mois DESC
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    fiches.add(mapFicheFrais(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des fiches de frais de " + idUtilisateur, e);
        }
        return fiches;
    }

    public boolean aFichesNonRemboursees(String idUtilisateur) {
        String sql = """
                SELECT COUNT(*)
                FROM fichefrais
                WHERE idVisiteur = ?
                  AND idEtat <> 'RB'
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la vérification des fiches non remboursées", e);
        }
        return false;
    }

    public boolean insertFicheFrais(FicheFrais fiche) {
        String sql = """
                INSERT INTO fichefrais (
                    idVisiteur, annee, mois, nbJustificatifs, montantValide, dateModif, idEtat
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fiche.getUtilisateur() != null ? fiche.getUtilisateur().getIdUtilisateur() : null);
            ps.setInt(2, fiche.getAnnee());
            ps.setInt(3, fiche.getMois());
            ps.setInt(4, fiche.getNbJustificatifs());
            ps.setDouble(5, fiche.getMontantValide());
            ps.setDate(6, fiche.getDateModif() != null ? Date.valueOf(fiche.getDateModif()) : null);
            ps.setString(7, fiche.getEtatFrais() != null ? fiche.getEtatFrais().getIdEtat() : "CR");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion de la fiche de frais", e);
        }
    }

    public boolean updateFicheFrais(FicheFrais fiche) {
        String sql = """
                UPDATE fichefrais
                SET annee = ?, mois = ?, nbJustificatifs = ?, montantValide = ?, dateModif = ?, idEtat = ?
                WHERE idFiche = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, fiche.getAnnee());
            ps.setInt(2, fiche.getMois());
            ps.setInt(3, fiche.getNbJustificatifs());
            ps.setDouble(4, fiche.getMontantValide());
            ps.setDate(5, fiche.getDateModif() != null ? Date.valueOf(fiche.getDateModif()) : null);
            ps.setString(6, fiche.getEtatFrais() != null ? fiche.getEtatFrais().getIdEtat() : null);
            ps.setLong(7, fiche.getIdFiche());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour de la fiche " + fiche.getIdFiche(), e);
        }
    }

    public boolean deleteFicheFrais(long idFiche) {
        String sql = "DELETE FROM fichefrais WHERE idFiche = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idFiche);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la fiche " + idFiche, e);
        }
    }

    private FicheFrais mapFicheFrais(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("dateModif");
        FicheFrais fiche = new FicheFrais(
                rs.getLong("idFiche"),
                rs.getInt("annee"),
                rs.getInt("mois"),
                rs.getInt("nbJustificatifs"),
                rs.getDouble("montantValide"),
                sqlDate != null ? sqlDate.toLocalDate() : null
        );

        String idUser = rs.getString("idVisiteur");
        if (idUser != null) {
            Utilisateur u = new Utilisateur();
            u.setIdUtilisateur(idUser);
            fiche.setUtilisateur(u);
        }

        String idEtat = rs.getString("idEtat");
        if (idEtat != null) {
            fiche.setEtatFrais(new EtatFrais(idEtat, rs.getString("etatLibelle")));
        }

        return fiche;
    }
}