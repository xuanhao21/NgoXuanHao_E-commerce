package com.ecommerce.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public void sendPasswordResetEmail(String toEmail, String resetToken) throws MessagingException {
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
        
        String htmlContent = buildPasswordResetEmail(resetLink);
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Đặt lại mật khẩu - E-commerce System");
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }

    private String buildPasswordResetEmail(String resetLink) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                ".header { background-color: #000; color: #fff; padding: 20px; text-align: center; }" +
                ".content { padding: 30px; background-color: #f9f9f9; }" +
                ".button { display: inline-block; padding: 12px 30px; background-color: #000; color: #fff !important; " +
                "text-decoration: none; border-radius: 5px; margin: 20px 0; font-weight: bold; }" +
                ".footer { padding: 20px; text-align: center; color: #666; font-size: 12px; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<div class='header'>" +
                "<h1>Đặt lại mật khẩu</h1>" +
                "</div>" +
                "<div class='content'>" +
                "<p>Xin chào,</p>" +
                "<p>Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản của mình.</p>" +
                "<p>Nhấn vào nút bên dưới để đặt lại mật khẩu:</p>" +
                "<div style='text-align: center;'>" +
                "<a href='" + resetLink + "' class='button'>Đặt lại mật khẩu</a>" +
                "</div>" +
                "<p><strong>Lưu ý:</strong> Link này sẽ hết hạn sau 1 giờ.</p>" +
                "<p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.</p>" +
                "</div>" +
                "<div class='footer'>" +
                "<p>© 2024 E-commerce System. All rights reserved.</p>" +
                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}
