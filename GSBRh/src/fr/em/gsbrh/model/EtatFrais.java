package fr.em.gsbrh.model;

import java.util.ArrayList;
import java.util.List;

public class EtatFrais {

    private String idEtat;
    private String libelle;
    private List<FicheFrais> fichesFrais = new ArrayList<>();

    public EtatFrais() {
    }

    public EtatFrais(String idEtat, String libelle) {
        this.idEtat = idEtat;
        this.libelle = libelle;
    }

    public String getIdEtat() {
        return idEtat;
    }

    public void setIdEtat(String idEtat) {
        this.idEtat = idEtat;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public List<FicheFrais> getFichesFrais() {
        return fichesFrais;
    }

    public void setFichesFrais(List<FicheFrais> fichesFrais) {
        this.fichesFrais = fichesFrais;
    }

    @Override
    public String toString() {
        return "EtatFrais{" +
                "idEtat='" + idEtat + '\'' +
                ", libelle='" + libelle + '\'' +
                '}';
    }
}