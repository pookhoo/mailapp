package com.example.mailappp;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import javax.mail.Address;
import javax.mail.BodyPart;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;

public class MailHelper {

    private static final String TAG = "MailHelper";
    private static final String PREFS_NAME = "mail_prefs";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";

    // Яндекс почта
    private static final String IMAP_HOST = "imap.yandex.ru";
    private static final int IMAP_PORT = 993;
    private static final String SMTP_HOST = "smtp.yandex.ru";
    private static final int SMTP_PORT = 465;

    private Context context;
    private String email;
    private String password;

    public MailHelper(Context context) {
        this.context = context;
        loadCredentials();
    }

    public void saveCredentials(String email, String password) {
        this.email = email;
        this.password = password;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .apply();
    }

    private void loadCredentials() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        email = prefs.getString(KEY_EMAIL, "");
        password = prefs.getString(KEY_PASSWORD, "");
    }

    public boolean isLoggedIn() {
        return !email.isEmpty() && !password.isEmpty();
    }

    public void logout() {
        email = "";
        password = "";
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    public String getEmail() {
        return email;
    }

    // Интерфейсы
    public interface LoginCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface EmailListCallback {
        void onSuccess(List<Email> emails);
        void onError(String message);
    }

    public interface SendCallback {
        void onSuccess();
        void onError(String message);
    }

    private String decodeText(String text) {
        if (text == null) return "";
        try {
            return MimeUtility.decodeText(text);
        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "Decode error", e);
            return text;
        }
    }

    public void login(String email, String password, LoginCallback callback) {
        new Thread(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.imap.host", IMAP_HOST);
                props.put("mail.imap.port", String.valueOf(IMAP_PORT));
                props.put("mail.imap.ssl.enable", "true");
                props.put("mail.imap.connectiontimeout", "10000");
                props.put("mail.imap.timeout", "10000");

                Session session = Session.getInstance(props);
                Store store = session.getStore("imap");
                store.connect(IMAP_HOST, email, password);

                Log.d(TAG, "Login successful");
                store.close();

                saveCredentials(email, password);
                callback.onSuccess();

            } catch (MessagingException e) {
                Log.e(TAG, "Login error", e);
                callback.onError("Ошибка входа. Проверьте email и пароль приложения.");
            }
        }).start();
    }

    public void fetchEmails(String folderName, int count, EmailListCallback callback) {
        new Thread(() -> {
            List<Email> emails = new ArrayList<>();
            Store store = null;
            Folder folder = null;

            try {
                Properties props = new Properties();
                props.put("mail.imap.host", IMAP_HOST);
                props.put("mail.imap.port", String.valueOf(IMAP_PORT));
                props.put("mail.imap.ssl.enable", "true");
                props.put("mail.imap.connectiontimeout", "10000");
                props.put("mail.imap.timeout", "10000");

                Session session = Session.getInstance(props);
                store = session.getStore("imap");
                store.connect(IMAP_HOST, email, password);

                folder = store.getFolder(folderName);
                folder.open(Folder.READ_ONLY);

                int total = folder.getMessageCount();
                int start = Math.max(1, total - count + 1);

                Message[] messages = folder.getMessages(start, total);

                for (int i = messages.length - 1; i >= 0; i--) {
                    Message msg = messages[i];
                    Email emailObj = new Email();

                    // От кого
                    Address[] fromAddresses = msg.getFrom();
                    if (fromAddresses != null && fromAddresses.length > 0) {
                        emailObj.setFrom(decodeText(fromAddresses[0].toString()));
                    }

                    // Кому
                    Address[] toAddresses = msg.getRecipients(Message.RecipientType.TO);
                    if (toAddresses != null && toAddresses.length > 0) {
                        emailObj.setTo(decodeText(toAddresses[0].toString()));
                    }

                    // Тема
                    String subject = msg.getSubject();
                    emailObj.setSubject(subject != null ? decodeText(subject) : "(Без темы)");

                    // Дата
                    emailObj.setDate(msg.getSentDate() != null ? msg.getSentDate() : new Date());

                    // Прочитано
                    emailObj.setRead(msg.isSet(javax.mail.Flags.Flag.SEEN));

                    // Тело письма
                    emailObj.setBody(getTextFromMessage(msg));

                    emails.add(emailObj);
                }

                Log.d(TAG, "Fetched " + emails.size() + " emails");
                callback.onSuccess(emails);

            } catch (Exception e) {
                Log.e(TAG, "Fetch error", e);
                callback.onError("Ошибка загрузки писем");
            } finally {
                try {
                    if (folder != null && folder.isOpen()) folder.close(false);
                    if (store != null) store.close();
                } catch (MessagingException e) {
                    Log.e(TAG, "Close error", e);
                }
            }
        }).start();
    }

    private String getTextFromMessage(Message message) {
        try {
            if (message.isMimeType("text/plain")) {
                return message.getContent().toString();
            } else if (message.isMimeType("text/html")) {
                String html = message.getContent().toString();
                return android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_COMPACT).toString();
            } else if (message.isMimeType("multipart/*")) {
                Multipart multipart = (Multipart) message.getContent();
                StringBuilder result = new StringBuilder();

                for (int i = 0; i < multipart.getCount(); i++) {
                    BodyPart bodyPart = multipart.getBodyPart(i);
                    if (bodyPart.isMimeType("text/plain")) {
                        result.append(bodyPart.getContent().toString());
                    } else if (bodyPart.isMimeType("text/html")) {
                        String html = bodyPart.getContent().toString();
                        result.append(android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_COMPACT).toString());
                    }
                }
                return result.toString();
            }
        } catch (Exception e) {
            Log.e(TAG, "Parse error", e);
        }
        return "";
    }

    public void sendEmail(String to, String subject, String body, SendCallback callback) {
        new Thread(() -> {
            try {
                Log.d(TAG, "Preparing to send email...");

                Properties props = new Properties();
                props.put("mail.smtp.host", SMTP_HOST);
                props.put("mail.smtp.port", String.valueOf(SMTP_PORT));
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.ssl.enable", "true");
                props.put("mail.smtp.ssl.trust", SMTP_HOST);
                props.put("mail.smtp.connectiontimeout", "10000");
                props.put("mail.smtp.timeout", "10000");
                props.put("mail.smtp.writetimeout", "10000");

                Session session = Session.getInstance(props, new javax.mail.Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(email, password);
                    }
                });

                session.setDebug(true);

                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(email));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
                message.setSubject(subject, "UTF-8");
                message.setText(body, "UTF-8", "plain");
                message.setSentDate(new Date());

                Log.d(TAG, "Sending email to: " + to);
                Transport.send(message);

                Log.d(TAG, "Email sent successfully!");
                callback.onSuccess();

            } catch (MessagingException e) {
                Log.e(TAG, "Send error", e);
                String errorMsg = "Ошибка отправки";
                if (e.getMessage() != null) {
                    errorMsg += ": " + e.getMessage();
                }
                callback.onError(errorMsg);
            }
        }).start();
    }
}