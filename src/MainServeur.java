public class MainServeur {
    public static void main(String[] args) {
        Serveur tweetServeur = new Serveur();
        tweetServeur.startServer(5000);
    }
}
