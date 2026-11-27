package com.hirehub.hirehub.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendSelectionEmail(String toEmail, String jobTitle) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Congratulations! You are Selected 🎉");
        message.setText("We are pleased to inform you that your resume has been shortlisted for the position of "
                + jobTitle
                + ". Our recruitment team will contact you soon with further details regarding the interview process.");

        mailSender.send(message);
    }

    public void sendRejectionEmail(String toEmail, String jobTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Application Update — HireHub");
        message.setText(
                "Dear Candidate,\n\n" +
                        "Thank you for applying for the position: " + jobTitle + "\n\n" +
                        "After careful consideration, we regret to inform you that we will " +
                        "not be moving forward with your application at this time.\n\n" +
                        "We encourage you to keep exploring other opportunities on HireHub. " +
                        "Your profile remains active and recruiters can still find you.\n\n" +
                        "Best of luck in your job search!\n" +
                        "The HireHub Team");
        mailSender.send(message);
    }
}
