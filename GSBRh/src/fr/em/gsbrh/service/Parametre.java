package fr.em.gsbrh.service;

import java.util.HashMap;
import fr.em.gsbrh.parser.FichierTexte;

public class Parametre {

	private static String nomFichier = "paramAppli.ini";
	 private static HashMap<String, String> listeChemin = null;
	 	
	 public static String getUrlBd(){ 
	 	lectureFichier();
	 	return listeChemin.get("urlBd");
	 }
	 	
	 public static String getUserBd() {
	 	lectureFichier();
	 	return listeChemin.get("userBd");
	 }
	 
	 public static String getPwdBd() {
	 	lectureFichier();
	 	return listeChemin.get("pwdBd");
	 }
	 	
	 private static void lectureFichier() {
	    if (listeChemin == null) {
	        FichierTexte f = new FichierTexte();
	        f.openFileReader(nomFichier);
	        listeChemin = new HashMap<String, String>();
	        String ligne = null;
	            
	        while ((ligne = f.readLigne()) != null) {
	            String elem[] = ligne.split("=");
	            if (elem.length > 1) {
	                listeChemin.put(elem[0], elem[1]);
            }
            }
            f.closeFileReader();
        }
    }
}
