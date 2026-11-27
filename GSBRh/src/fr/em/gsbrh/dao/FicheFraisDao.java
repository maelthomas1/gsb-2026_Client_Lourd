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

    // Constructeur par défaut : récupère automatiquement la connexion JDBC
    public FicheFraisDao() {
        this.con = Database.getInstance();
    }

    // Constructeur avec connexion injectée : utile pour les tests ou partager la même connexion
    public FicheFraisDao(Connection con) {
        this.con = con;
    }

    // Récupère les fiches de frais d'un visiteur à partir de son identifiant
    public List<FicheFrais> selectParVisiteur(String idUtilisateur) {
        return chargerFichesParId(idUtilisateur, null);
    }

    // Récupère les fiches d'un utilisateur déjà chargé et les rattache à son objet en mémoire
    public List<FicheFrais> selectParVisiteur(Utilisateur utilisateur) {
        if (utilisateur == null || utilisateur.getIdUtilisateur() == null) {
            return new ArrayList<>();
        }
        List<FicheFrais> fiches = chargerFichesParId(utilisateur.getIdUtilisateur(), utilisateur);
        for (FicheFrais fiche : fiches) {
            fiche.setUtilisateur(utilisateur);
            if (!utilisateur.getFichesFrais().contains(fiche)) {
                utilisateur.getFichesFrais().add(fiche);
            }
        }
        return fiches;
    }

    // Exécute la requête SQL de sélection des fiches d'un visiteur triées de la plus récente à la plus ancienne
    private List<FicheFrais> chargerFichesParId(String idUtilisateur, Utilisateur utilisateurExistant) {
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
                // Convertit chaque ligne retournée en objet FicheFrais
                while (rs.next()) {
                    fiches.add(mapFicheFrais(rs, utilisateurExistant));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des fiches de frais de " + idUtilisateur, e);
        }
        return fiches;
    }

    // Vérifie si le visiteur possède au moins une fiche dont l'état est différent de 'RB' (Remboursée)
    public boolean visiteurFichesNonRemboursees(String idUtilisateur) {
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
                    // Vrai s'il existe au moins une fiche non remboursée
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la vérification des fiches non remboursées", e);
        }
        return false;
    }

    // Insère une nouvelle fiche de frais en base de données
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
            // Convertit LocalDate en java.sql.Date pour JDBC
            ps.setDate(6, fiche.getDateModif() != null ? Date.valueOf(fiche.getDateModif()) : null);
            // Attribue l'état 'CR' (Créée) par défaut si aucun état n'est précisé
            ps.setString(7, fiche.getEtatFrais() != null ? fiche.getEtatFrais().getIdEtat() : "CR");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion de la fiche de frais", e);
        }
    }

    // Met à jour une fiche de frais existante à partir de son idFiche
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

    // Supprime une fiche de frais en base à partir de son identifiant
    public boolean deleteFicheFrais(long idFiche) {
        String sql = "DELETE FROM fichefrais WHERE idFiche = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idFiche);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la fiche " + idFiche, e);
        }
    }

    // Transforme la ligne courante du ResultSet SQL en un objet FicheFrais Java
    private FicheFrais mapFicheFrais(ResultSet rs, Utilisateur utilisateurExistant) throws SQLException {
        // Convertit la date SQL en LocalDate si elle n'est pas nulle
        Date sqlDate = rs.getDate("dateModif");
        FicheFrais fiche = new FicheFrais(
                rs.getLong("idFiche"),
                rs.getInt("annee"),
                rs.getInt("mois"),
                rs.getInt("nbJustificatifs"),
                rs.getDouble("montantValide"),
                sqlDate != null ? sqlDate.toLocalDate() : null
        );

        // Associe l'utilisateur déjà chargé si disponible, sinon crée un objet minimal avec l'idVisiteur
        if (utilisateurExistant != null) {
            fiche.setUtilisateur(utilisateurExistant);
        } else {
            String idUser = rs.getString("idVisiteur");
            if (idUser != null) {
                Utilisateur u = new Utilisateur();
                u.setIdUtilisateur(idUser);
                fiche.setUtilisateur(u);
            }
        }

        // Associe l'état de la fiche si un identifiant d'état est présent
        String idEtat = rs.getString("idEtat");
        if (idEtat != null) {
            fiche.setEtatFrais(new EtatFrais(idEtat, rs.getString("etatLibelle")));
        }

        return fiche;
    }
}