package model;
import java.io.Serializable;

public class Message implements Serializable {
    private String sender;
    private String text;
    private boolean isFile;
    private byte[] fileData;
    private String fileName;

    // Tin nhắn text
    public Message(String sender, String text) {
        this.sender = sender;
        this.text = text;
        this.isFile = false;
    }

    // Tin nhắn file
    public Message(String sender, String fileName, byte[] fileData) {
        this.sender = sender;
        this.fileName = fileName;
        this.fileData = fileData;
        this.isFile = true;
    }

    public boolean isFile() { return isFile; }
    public String getSender() { return sender; }
    public String getText() { return text; }
    public String getFileName() { return fileName; }
    public byte[] getFileData() { return fileData; }

    @Override
    public String toString() {
        if (isFile) {
            return sender + " đã gửi file: " + fileName;
        } else {
            return sender + ": " + text;
        }
    }
}
