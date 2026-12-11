package fr.em.gsbrh;

import fr.em.gsbrh.service.GestionVisiteurs;
import fr.em.gsbrh.service.StatistiquesFrais;

public class Main {

    public static void main(String[] args) {
        GestionVisiteurs gestionVisiteurs = new GestionVisiteurs();
        StatistiquesFrais statistiquesFrais = new StatistiquesFrais();

        System.out.println("Application GSBRh initialisée.");
        System.out.println("Nombre de visiteurs (Occitanie) : " + gestionVisiteurs.consulterParRegion("Occitanie").size());
        System.out.println("Moyenne forfait par région (mois 5) : " + statistiquesFrais.moyenneForfaitParRegion(2026, 5));
    }
}