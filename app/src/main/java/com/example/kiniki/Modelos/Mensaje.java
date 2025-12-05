package com.example.kiniki.Modelos;

public class Mensaje {

    private String senderId;
    private String receiverId;
    private String mensaje;
    private long timestamp;

    public Mensaje() {}

    public Mensaje(String senderId, String receiverId, String mensaje, long timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.mensaje = mensaje;
        this.timestamp = timestamp;
    }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
