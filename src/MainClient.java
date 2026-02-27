import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class MainClient {
    public static void main (String[] args){

        System.out.println("___Bienvenu sur l'appli de messageri TWEET___");
        try {
            Client client = new Client();
            client.connectToServer("192.168.11.116", 5000);
            //ici le thread exécutant la lecture des messages
            client.readMessage();

            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Entez votre Username");
            String userName = consoleReader.readLine();

            client.sendMessage(new Message(userName,"Serveur",userName));
            System.out.println("_____Commencez à discuter !! (taper 'exit' pour quitter)_____");
            String contenu;
            while ((contenu=consoleReader.readLine())!=null) {
                if (contenu.equalsIgnoreCase("exit")) {
                    System.out.println("Déconnexion...");
                    client.close();
                    break;
                }

                System.out.println("Destinataire : ");
                String destinataire = consoleReader.readLine();
                Message message = new Message(userName, contenu, destinataire);
                client.sendMessage(message);
            }
        }

        catch(IOException e){
            System.err.println("erreur client : "+e.getMessage());
        }

    }
}
