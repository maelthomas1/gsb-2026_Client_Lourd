package fr.em.gsbrh.model;

public class LigneFraisForfait {

    private int quantite;
    private FicheFrais ficheFrais;
    private FraisForfait fraisForfait;

    public LigneFraisForfait() {
    }

    public LigneFraisForfait(int quantite) {
        this.quantite = quantite;
    }

    public LigneFraisForfait(int quantite, FicheFrais ficheFrais, FraisForfait fraisForfait) {
        this.quantite = quantite;
        this.ficheFrais = ficheFrais;
        this.fraisForfait = fraisForfait;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public FicheFrais getFicheFrais() {
        return ficheFrais;
    }

    public void setFicheFrais(FicheFrais ficheFrais) {
        this.ficheFrais = ficheFrais;
    }

    public FraisForfait getFraisForfait() {
        return fraisForfait;
    }

    public void setFraisForfait(FraisForfait fraisForfait) {
        this.fraisForfait = fraisForfait;
    }

    @Override
    public String toString() {
        return "LigneFraisForfait{" +
                "quantite=" + quantite +
                ", fraisForfait=" + (fraisForfait != null ? fraisForfait.getIdFraisForfait() : null) +
                '}';
    }
}