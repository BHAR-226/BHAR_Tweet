import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
public class Serveur {
    private ServerSocket serverSocket;
    private static final Logger logger =  LogManager.getLogger(Serveur.class);
    private Map<String, PrintWriter> clients= new ConcurrentHashMap<>();

    public Serveur(){
    }
    public void startServer(int port){
        try {
            serverSocket= new ServerSocket(port);
            System.out.println("Serveur started ");
            logger.info("Serveur started in port {}", port);
            while (true){
                System.out.println("je suis dans la boucle while");
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nouvelle connection");
                logger.info("New connection from {}", clientSocket.getInetAddress());
                 ClientHandler handler = new ClientHandler(clientSocket);
                 handler.start();
            }
        }
        catch (IOException e){
            logger.error("Echec lors du lancement du serveur"+e.getMessage());
        }
    }
    private class ClientHandler extends Thread{
        private Socket socket;
        private PrintWriter writer;
        private BufferedReader reader;
        private String username;

        public ClientHandler(Socket socket){
            this.socket = socket;
        }
        @Override
        public void run (){
            try {
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                writer = new PrintWriter(socket.getOutputStream(), true);
                logger.info("Initialisation des flux");

                username = reader.readLine();

                Message user= Message.unformat(username);
                username= user.getSender();
                System.out.println("l'utilisateur est : "+username);
                if(username==null || username.isEmpty()){
                    logger.warn("Username non valide, Fermeture de la connexion");
                    socket.close();
                    return;
                }
                clients.put(username, writer);
                logger.info("Client registered !");

                String donnee;
                while ((donnee = reader.readLine())!=null){
                    Message msg = Message.unformat(donnee);
                    if (msg==null){
                        logger.warn("Message non valide: "+donnee);
                        continue;
                    }
                    logger.info("message reçu");

                    //envoie au recepteur
                    PrintWriter recieverWriter = clients.get(msg.getReceiver());
                    if (recieverWriter!=null){
                        recieverWriter.println(msg.format());
                        logger.info("message envoyé à "+msg.getReceiver());
                    }
                    else{
                        logger.warn("Destinateur {} introuvable",msg.getReceiver());
                    }
                }
            }
            catch (IOException e){
                logger.error("Echec lors de l'initialisation du client "+e.getMessage());
            }
            finally {
                try {
                    if (username != null){
                        clients.remove(username);
                        logger.info("Client {} disconnected !", username);
                    }
                    if (socket!=null && !socket.isClosed()){
                        socket.close();
                    }
                }
                catch (IOException e){
                    logger.error("Erreur fermeture socket : {}, e.getMessage()" );
                }
            }


        }

    }
}
