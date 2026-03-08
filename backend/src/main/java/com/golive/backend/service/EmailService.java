package com.golive.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;

    @Value("${spring.mail.enabled:false}")
    private boolean emailEnabled;

    @Value("${spring.mail.from:noreply@golive.com}")
    private String fromEmail;

    @Value("${app.name:GoLive}")
    private String appName;

    // ─── Core Send ────────────────────────────────────────

    @Async
    public void sendEmail(String to, String subject, String htmlContent) {
        if (!emailEnabled) {
            log.info("\n================================================\n" +
                    "📧 EMAIL (Dev Mode - NOT sent)\n" +
                    "To: {}\nSubject: {}\n" +
                    "================================================", to, subject);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, appName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("📧 Email sent: to={}, subject={}", to, subject);

        } catch (MessagingException e) {
            log.error("❌ Failed to send email to {}: {}", to, e.getMessage());
        } catch (Exception e) {
            log.error("❌ Unexpected error sending email to {}: {}", to, e.getMessage(), e);
        }
    }

    // ─── Welcome & Auth ───────────────────────────────────

    @Async
    public void sendWelcomeEmail(String to, String username) {
        sendEmail(to,
                "Welcome to " + appName + "! 🎉",
                templateService.welcomeEmail(username));
    }

    @Async
    public void sendEmailVerification(String to, String username) {
        sendEmail(to,
                "Verify Your Email - " + appName,
                templateService.emailVerificationEmail(username, "VERIFY-" + System.currentTimeMillis()));
    }

    @Async
    public void sendEmailVerification(String to, String username, String verificationToken) {
        sendEmail(to,
                "Verify Your Email - " + appName,
                templateService.emailVerificationEmail(username, verificationToken));
    }

    @Async
    public void sendPasswordReset(String to, String username, String resetToken) {
        // CHANGED: From "Reset Your Password" to "Account Security Update"
        sendEmail(to,
                "Account Security Update - " + appName,
                templateService.passwordResetEmail(username, resetToken));
    }

    @Async
    public void sendPasswordChanged(String to, String username) {
        sendEmail(to,
                "Password Changed - " + appName,
                templateService.passwordChangedEmail(username));
    }

    // ─── Social ───────────────────────────────────────────

    @Async
    public void sendNewFollowerEmail(String to, String username, String followerUsername) {
        sendEmail(to,
                followerUsername + " is now following you! 🎉",
                templateService.newFollowerEmail(username, followerUsername));
    }

    @Async
    public void sendStreamLiveEmail(String to, String followerUsername,
                                    String streamerUsername, String streamTitle,
                                    String streamUrl) {
        sendEmail(to,
                "🔴 " + streamerUsername + " is LIVE now!",
                templateService.streamLiveEmail(followerUsername, streamerUsername,
                        streamTitle, streamUrl));
    }

    // ─── Monetization ─────────────────────────────────────

    @Async
    public void sendSubscriptionReceivedEmail(String to, String streamerUsername,
                                              String subscriberUsername,
                                              String tierName, double amount) {
        sendEmail(to,
                "💜 New Subscription from " + subscriberUsername + "!",
                templateService.subscriptionReceivedEmail(streamerUsername,
                        subscriberUsername, tierName, amount));
    }

    @Async
    public void sendDonationReceivedEmail(String to, String streamerUsername,
                                          String donorUsername,
                                          double amount, String message) {
        sendEmail(to,
                "💰 " + donorUsername + " donated $" + String.format("%.2f", amount) + "!",
                templateService.donationReceivedEmail(streamerUsername,
                        donorUsername, amount, message));
    }
}