package com.example.mailappp;

import java.io.Serializable;
import java.util.Date;

public class Email implements Serializable {

    private String from;
    private String to;
    private String subject;
    private String body;
    private Date date;
    private boolean isRead;

    public Email() {}

    public Email(String from, String to, String subject, String body, Date date) {
        this.from = from;
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.date = date;
        this.isRead = false;
    }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getSenderName() {
        if (from == null) return "Неизвестно";
        if (from.contains("<")) {
            return from.substring(0, from.indexOf("<")).trim();
        }
        if (from.contains("@")) {
            return from.substring(0, from.indexOf("@"));
        }
        return from;
    }

    public String getInitial() {
        String name = getSenderName();
        return name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
    }
}