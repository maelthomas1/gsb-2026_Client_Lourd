package fr.em.gsbrh.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FicheFrais {

    private long idFiche;
    private int annee;
    private int mois;
    private int nbJustificatifs;
    private double montantValide;
    private LocalDate dateModif;

    private Utilisateur utilisateur;
    private EtatFrais etatFrais;
    private List<LigneFraisForfait> lignesFraisForfait = new ArrayList<>();
    private List<LigneFraisHorsForfait> lignesFraisHorsForfait = new ArrayList<>();

    public FicheFrais() {
    }

    public FicheFrais(
            long idFiche,
            int annee,
            int mois,
            int nbJustificatifs,
            double montantValide,
            LocalDate dateModif
    ) {
        this.idFiche = idFiche;
        this.annee = annee;
        this.mois = mois;
        this.nbJustificatifs = nbJustificatifs;
        this.montantValide = montantValide;
        this.dateModif = dateModif;
    }

    public long getIdFiche() {
        return idFiche;
    }

    public void setIdFiche(long idFiche) {
        this.idFiche = idFiche;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public int getMois() {
        return mois;
    }

    public void setMois(int mois) {
        this.mois = mois;
    }

    public int getNbJustificatifs() {
        return nbJustificatifs;
    }

    public void setNbJustificatifs(int nbJustificatifs) {
        this.nbJustificatifs = nbJustificatifs;
    }

    public double getMontantValide() {
        return montantValide;
    }

    public void setMontantValide(double montantValide) {
        this.montantValide = montantValide;
    }

    public LocalDate getDateModif() {
        return dateModif;
    }

    public void setDateModif(LocalDate dateModif) {
        this.dateModif = dateModif;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public EtatFrais getEtatFrais() {
        return etatFrais;
    }

    public void setEtatFrais(EtatFrais etatFrais) {
        this.etatFrais = etatFrais;
    }

    public List<LigneFraisForfait> getLignesFraisForfait() {
        return lignesFraisForfait;
    }

    public void setLignesFraisForfait(List<LigneFraisForfait> lignesFraisForfait) {
        this.lignesFraisForfait = lignesFraisForfait;
    }

    public List<LigneFraisHorsForfait> getLignesFraisHorsForfait() {
        return lignesFraisHorsForfait;
    }

    public void setLignesFraisHorsForfait(List<LigneFraisHorsForfait> lignesFraisHorsForfait) {
        this.lignesFraisHorsForfait = lignesFraisHorsForfait;
    }

    @Override
    public String toString() {
        return "FicheFrais{" +
                "idFiche=" + idFiche +
                ", annee=" + annee +
                ", mois=" + mois +
                ", nbJustificatifs=" + nbJustificatifs +
                ", montantValide=" + montantValide +
                ", dateModif=" + dateModif +
                '}';
    }
}