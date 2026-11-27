package fr.em.gsbrh.model;

import java.util.ArrayList;
import java.util.List;

public class FraisForfait {

    private String idFraisForfait;
    private String libelle;
    private double montant;
    private List<LigneFraisForfait> lignesFraisForfait = new ArrayList<>();

    public FraisForfait() {
    }

    public FraisForfait(String idFraisForfait, String libelle, double montant) {
        this.idFraisForfait = idFraisForfait;
        this.libelle = libelle;
        this.montant = montant;
    }

    public String getIdFraisForfait() {
        return idFraisForfait;
    }

    public void setIdFraisForfait(String idFraisForfait) {
        this.idFraisForfait = idFraisForfait;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public List<LigneFraisForfait> getLignesFraisForfait() {
        return lignesFraisForfait;
    }

    public void setLignesFraisForfait(List<LigneFraisForfait> lignesFraisForfait) {
        this.lignesFraisForfait = lignesFraisForfait;
    }

    @Override
    public String toString() {
        return "FraisForfait{" +
                "idFraisForfait='" + idFraisForfait + '\'' +
                ", libelle='" + libelle + '\'' +
                ", montant=" + montant +
                '}';
    }
}