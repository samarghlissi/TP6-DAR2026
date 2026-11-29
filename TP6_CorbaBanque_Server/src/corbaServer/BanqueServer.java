package corbaServer;

import javax.naming.Context;
import javax.naming.InitialContext;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

import service.BanqueImpl;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            ORB orb = ORB.init(args, null);

            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            Context ctx = new InitialContext();

            BanqueImpl servant = new BanqueImpl();

            org.omg.CORBA.Object ref = rootPOA.servant_to_reference(servant);
            ctx.rebind("BK", ref);
            System.out.println("Serveur Banque CORBA pret : objet 'BK' enregistre dans l'annuaire.");

            orb.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
