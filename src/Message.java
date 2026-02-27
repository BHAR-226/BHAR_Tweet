public class Message {
    String receiver;
    String content;
    String sender;


    public Message(String sender,String content , String receiver) {
        this.sender = sender;
        this.content = content;
        this.receiver = receiver;
    }
    public String format (){
        return sender + ";" + content + ";" + receiver;
    }
    public static Message unformat (String line) {
        String[] parts = line.split(";",3);
        if (parts.length !=3){ return null;}
        Message message = new Message(parts[0],parts[1],parts[2]);
        return message;
    }








    public String getSender() {return sender;}

    public void setContent(String content) {
        this.content = content;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public String getReceiver() {
        return receiver;
    }
    public void setReceiver(String receiver) {}
}
