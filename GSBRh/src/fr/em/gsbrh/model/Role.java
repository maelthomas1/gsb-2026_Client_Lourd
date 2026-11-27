package fr.em.gsbrh.model;

import java.util.ArrayList;
import java.util.List;

public class Role {

    private String idRole;
    private String libelle;
    private List<Utilisateur> utilisateurs = new ArrayList<>();

    public Role() {
    }

    public Role(String idRole, String libelle) {
        this.idRole = idRole;
        this.libelle = libelle;
    }

    public String getIdRole() {
        return idRole;
    }

    public void setIdRole(String idRole) {
        this.idRole = idRole;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public List<Utilisateur> getUtilisateurs() {
        return utilisateurs;
    }

    public void setUtilisateurs(List<Utilisateur> utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public String toString() {
        return "Role{" +
                "idRole='" + idRole + '\'' +
                ", libelle='" + libelle + '\'' +
                '}';
    }
}