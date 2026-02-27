import java.io.*;
import java.net.Socket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
public class Client {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    private static final Logger logger = LogManager.getLogger(Client.class);

    public Client() {

    }

    public void connectToServer(String host,int port) {
        try {
            socket = new Socket(host, port);
            logger.info("Connected to the server");

            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        }
        catch(IOException e) {
            logger.error("Could not connect to the server : \n{}",e.getMessage());
        }
    }
    public void sendMessage(Message msg){
        if (writer!=null){
            writer.println(msg.format());
            logger.info("Message sent : {}", msg.format());
        }
        else {
            logger.warn("Message not sent : {}", msg.format());
        }


    }
    public void readMessage () throws IOException {
        if (reader==null){
            logger.warn("Pas de flux de lecture valide");
            return;
        }
        new Thread(()->{
            String line;
            try{
                while ((line= reader.readLine()) !=null){
                    Message msg= Message.unformat(line);
                    System.out.println(msg.getSender()+" : "+ msg.getContent());
                    logger.info(" Reception of a message sent by "+msg.getSender());
                }
                logger.info("Connexion au serveur est fermée");
            }
            catch (IOException e){
                logger.error("Error lors de la lecture du message :\n"+e.getMessage());
            }
        }).start();

    }
    public void close()  {
        try{
            if (reader!=null){reader.close();}
            if (writer!=null){writer.close();}
            if (socket !=null && !socket.isClosed()){socket=null;}
            logger.info("Close de la connexion");
        }
        catch (IOException e){
            logger.error("Error lors de la fermeture du client :\n"+e.getMessage());
        }
    }


}
