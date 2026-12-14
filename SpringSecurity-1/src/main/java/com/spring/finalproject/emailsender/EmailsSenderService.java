package com.spring.finalproject.emailsender;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailsSenderService {

	private JavaMailSender mailSender;
	
	public EmailsSenderService(JavaMailSender mailSender) {this.mailSender = mailSender;}
	
	public void sendEmail(String to, String subject, String body) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("parthakbari999@gmail.com");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, true); // ✅ Enables HTML email

        mailSender.send(message);

        System.out.println("✅ Email Sent Successfully!");
    }

}
