package service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.omg.CORBA.BAD_PARAM;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemotePOA;

public class BanqueImpl extends IBanqueRemotePOA {

    private static final double TAUX_EUR_DT = 3.4;   

  
    private final Map<Integer, Compte> comptes = new LinkedHashMap<Integer, Compte>();


    private Compte chercher(int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            throw new BAD_PARAM("Compte inexistant : " + code);
        }
        return c;
    }

    public synchronized void creerCompte(Compte cpte) {
        if (comptes.containsKey(cpte.code)) {
            throw new BAD_PARAM("Le compte " + cpte.code + " existe deja");
        }
        comptes.put(cpte.code, new Compte(cpte.code, cpte.solde));
        System.out.println("Compte cree : code=" + cpte.code + ", solde=" + cpte.solde);
    }

    public synchronized void verser(float mt, int code) {
        if (mt <= 0) {
            throw new BAD_PARAM("Montant invalide : " + mt);
        }
        Compte c = chercher(code);
        c.solde += mt;
        System.out.println("Versement de " + mt + " sur le compte " + code + " -> solde=" + c.solde);
    }

    public synchronized void retirer(float mt, int code) {
        if (mt <= 0) {
            throw new BAD_PARAM("Montant invalide : " + mt);
        }
        Compte c = chercher(code);
        if (c.solde < mt) {
            throw new BAD_PARAM("Solde insuffisant sur le compte " + code);
        }
        c.solde -= mt;
        System.out.println("Retrait de " + mt + " sur le compte " + code + " -> solde=" + c.solde);
    }

    public synchronized Compte getCompte(int code) {
        Compte c = chercher(code);
        return new Compte(c.code, c.solde);
    }

    public synchronized Compte[] getComptes() {
        Compte[] liste = new Compte[comptes.size()];
        int i = 0;
        for (Compte c : comptes.values()) {
            liste[i++] = new Compte(c.code, c.solde);
        }
        return liste;
    }

    public double conversion(float mt) {
        return mt * TAUX_EUR_DT;
    }
}
