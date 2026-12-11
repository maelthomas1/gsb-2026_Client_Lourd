package fr.em.gsbrh;

import fr.em.gsbrh.model.Utilisateur;
import fr.em.gsbrh.service.GestionVisiteurs;
import fr.em.gsbrh.service.StatistiquesFrais;

import java.time.LocalDate;

// Classe principale de test et de lancement de l'application GSB RH
public class Main {

    public static void main(String[] args) {
        GestionVisiteurs gestionVisiteurs = new GestionVisiteurs();
        StatistiquesFrais statistiquesFrais = new StatistiquesFrais();

        System.out.println("Application GSBRh initialisée.");
        System.out.println("Nombre de visiteurs (Occitanie) : " + gestionVisiteurs.consulterParRegion("Occitanie").size());
        System.out.println("Moyenne forfait par région (mois 5) : " + statistiquesFrais.moyenneForfaitParRegion(2026, 5));

        // --- Test d'insertion d'un visiteur ---
        Utilisateur nouveauVisiteur = new Utilisateur();
        nouveauVisiteur.setNom("Dupont");
        nouveauVisiteur.setPrenom("Camille");
        nouveauVisiteur.setAdresse("12 rue des Lilas");
        nouveauVisiteur.setCp("29200");
        nouveauVisiteur.setVille("Brest");
        nouveauVisiteur.setDateEmbauche(LocalDate.now());
        nouveauVisiteur.setNumTel("0601020304");
        nouveauVisiteur.setNumFix("0298000000");
        // Laisse idUtilisateur, login, mdp, mail et region vides pour tester leur génération automatique

        boolean insere = gestionVisiteurs.enregistrerVisiteur(nouveauVisiteur);
        System.out.println("Insertion réussie : " + insere);

        // Relit l'utilisateur en base pour contrôler les valeurs enregistrées
        Utilisateur enBase = gestionVisiteurs.consulterParId(nouveauVisiteur.getIdUtilisateur());
        if (enBase != null) {
            System.out.println("ID généré : " + enBase.getIdUtilisateur());
            System.out.println("Login généré : " + enBase.getLogin());
            System.out.println("Mail généré : " + enBase.getMail());
            System.out.println("Région auto : " + enBase.getRegion());
            
            // Nettoyage du visiteur de test après vérification
            boolean supprime = gestionVisiteurs.supprimerVisiteur(enBase.getIdUtilisateur());
            System.out.println("Suppression du visiteur de test : " + supprime);
        }
    }
}