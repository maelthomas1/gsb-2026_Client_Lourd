package fr.em.gsbrh.model;

import java.time.LocalDate;

public class LigneFraisHorsForfait {

    private int idLigneFHF;
    private String libelle;
    private LocalDate dateFrais;
    private double montant;
    private FicheFrais ficheFrais;

    public LigneFraisHorsForfait() {
    }

    public LigneFraisHorsForfait(int idLigneFHF, String libelle, LocalDate dateFrais, double montant) {
        this.idLigneFHF = idLigneFHF;
        this.libelle = libelle;
        this.dateFrais = dateFrais;
        this.montant = montant;
    }

    public LigneFraisHorsForfait(
            int idLigneFHF,
            String libelle,
            LocalDate dateFrais,
            double montant,
            FicheFrais ficheFrais
    ) {
        this.idLigneFHF = idLigneFHF;
        this.libelle = libelle;
        this.dateFrais = dateFrais;
        this.montant = montant;
        this.ficheFrais = ficheFrais;
    }

    public int getIdLigneFHF() {
        return idLigneFHF;
    }

    public void setIdLigneFHF(int idLigneFHF) {
        this.idLigneFHF = idLigneFHF;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public LocalDate getDateFrais() {
        return dateFrais;
    }

    public void setDateFrais(LocalDate dateFrais) {
        this.dateFrais = dateFrais;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public FicheFrais getFicheFrais() {
        return ficheFrais;
    }

    public void setFicheFrais(FicheFrais ficheFrais) {
        this.ficheFrais = ficheFrais;
    }

    @Override
    public String toString() {
        return "LigneFraisHorsForfait{" +
                "idLigneFHF=" + idLigneFHF +
                ", libelle='" + libelle + '\'' +
                ", dateFrais=" + dateFrais +
                ", montant=" + montant +
                '}';
    }
}