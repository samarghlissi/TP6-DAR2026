package corbaClient;

import javax.naming.Context;
import javax.naming.InitialContext;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;

public class BanqueClient {

    public static void main(String[] args) {
        try {
            Context ctx = new InitialContext();

            org.omg.CORBA.Object ref = (org.omg.CORBA.Object) ctx.lookup("BK");

            
            IBanqueRemote stub = IBanqueRemoteHelper.narrow(ref);

            
            System.out.println("=== Creation de comptes");
            stub.creerCompte(new Compte(1, 1000f));
            stub.creerCompte(new Compte(2, 500f));
            System.out.println("Comptes 1 et 2 crees.");

            System.out.println("=== Versement de 200 sur le compte 1");
            stub.verser(200f, 1);
            afficher(stub.getCompte(1));

            System.out.println("=== Retrait de 150 sur le compte 2");
            stub.retirer(150f, 2);
            afficher(stub.getCompte(2));

            System.out.println("=== Liste de tous les comptes");
            for (Compte c : stub.getComptes()) {
                afficher(c);
            }

            System.out.println("=== Conversion de 100 EUR en DT");
            System.out.println("100 EUR = " + stub.conversion(100f) + " DT");

            
            System.out.println("=== Cas d'erreur");
            try {
                stub.creerCompte(new Compte(1, 300f));
            } catch (org.omg.CORBA.SystemException e) {
                System.out.println("Erreur attendue (compte existant) : " + e.getMessage());
            }
            try {
                stub.getCompte(99);
            } catch (org.omg.CORBA.SystemException e) {
                System.out.println("Erreur attendue (compte inexistant) : " + e.getMessage());
            }
            try {
                stub.retirer(100000f, 2);
            } catch (org.omg.CORBA.SystemException e) {
                System.out.println("Erreur attendue (solde insuffisant) : " + e.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void afficher(Compte c) {
        System.out.println("Compte [code=" + c.code + ", solde=" + c.solde + "]");
    }
}
