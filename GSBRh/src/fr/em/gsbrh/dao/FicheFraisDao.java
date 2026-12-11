package fr.em.gsbrh.dao;

import fr.em.gsbrh.model.EtatFrais;
import fr.em.gsbrh.model.FicheFrais;
import fr.em.gsbrh.model.FraisForfait;
import fr.em.gsbrh.model.LigneFraisForfait;
import fr.em.gsbrh.model.Utilisateur;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO gérant les opérations SQL sur la table fichefrais
public class FicheFraisDao implements DAO<FicheFrais, Long> {

    // Connexion JDBC utilisée pour exécuter les requêtes SQL
    private Connection con;

    // Constructeur par défaut : récupère automatiquement la connexion JDBC
    public FicheFraisDao() {
        this.con = Database.getInstance();
    }

    // Constructeur avec connexion injectée : utile pour les tests ou partager la même connexion
    public FicheFraisDao(Connection con) {
        this.con = con;
    }

    // Recherche une fiche de frais par son identifiant
    @Override
    public FicheFrais selectParId(Long idFiche) {
        String sql = """
                SELECT f.idFiche, f.annee, f.mois, f.nbJustificatifs, f.montantValide, f.dateModif,
                       f.idVisiteur, e.idEtat, e.libelle AS etatLibelle
                FROM fichefrais f
                LEFT JOIN etatfrais e ON f.idEtat = e.idEtat
                WHERE f.idFiche = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idFiche);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    FicheFrais fiche = mapFicheFrais(rs, null);
                    fiche.setLignesFraisForfait(selectLignesForfaitParFiche(fiche.getIdFiche()));
                    return fiche;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sélection de la fiche de frais " + idFiche, e);
        }
        return null;
    }

    // Récupère toutes les fiches de frais triées de la plus récente à la plus ancienne
    @Override
    public List<FicheFrais> selectTous() {
        List<FicheFrais> fiches = new ArrayList<>();
        String sql = """
                SELECT f.idFiche, f.annee, f.mois, f.nbJustificatifs, f.montantValide, f.dateModif,
                       f.idVisiteur, e.idEtat, e.libelle AS etatLibelle
                FROM fichefrais f
                LEFT JOIN etatfrais e ON f.idEtat = e.idEtat
                ORDER BY f.annee DESC, f.mois DESC
                """;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                FicheFrais fiche = mapFicheFrais(rs, null);
                fiche.setLignesFraisForfait(selectLignesForfaitParFiche(fiche.getIdFiche()));
                fiches.add(fiche);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération de toutes les fiches de frais", e);
        }
        return fiches;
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
                // Convertit chaque ligne en FicheFrais et charge ses lignes de frais forfait
                while (rs.next()) {
                    FicheFrais fiche = mapFicheFrais(rs, utilisateurExistant);
                    fiche.setLignesFraisForfait(selectLignesForfaitParFiche(fiche.getIdFiche()));
                    fiches.add(fiche);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des fiches de frais de " + idUtilisateur, e);
        }
        return fiches;
    }

    // Charge les lignes de frais forfait d'une fiche avec leur tarif (FraisForfait)
    private List<LigneFraisForfait> selectLignesForfaitParFiche(long idFiche) {
        List<LigneFraisForfait> lignes = new ArrayList<>();
        String sql = """
                SELECT l.quantite, ff.idFraisForfait, ff.libelle, ff.montant
                FROM lignefraisforfait l
                INNER JOIN fraisforfait ff ON l.idFraisForfait = ff.idFraisForfait
                WHERE l.idFiche = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idFiche);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Construit le type de forfait et son montant unitaire
                    FraisForfait ff = new FraisForfait(
                            rs.getString("idFraisForfait"),
                            rs.getString("libelle"),
                            rs.getDouble("montant")
                    );
                    // Associe la quantité et le forfait à la ligne
                    LigneFraisForfait ligne = new LigneFraisForfait(rs.getInt("quantite"));
                    ligne.setFraisForfait(ff);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des lignes forfait de la fiche " + idFiche, e);
        }
        return lignes;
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
    @Override
    public boolean insert(FicheFrais fiche) {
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
    @Override
    public boolean update(FicheFrais fiche) {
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
    @Override
    public boolean delete(Long idFiche) {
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