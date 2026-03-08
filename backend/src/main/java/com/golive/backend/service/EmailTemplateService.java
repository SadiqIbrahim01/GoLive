package com.golive.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailTemplateService {

    @Value("${app.name:GoLive}")
    private String appName;

    @Value("${app.url:http://localhost:3000}")
    private String appUrl;

    @Value("${app.support.email:support@golive.com}")
    private String supportEmail;

    // ─── Layout ───────────────────────────────────────────

    private String wrapInLayout(String title, String content) {
        return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>%s</title>
        </head>
        <body style="margin:0;padding:0;background-color:#0f0f0f;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;">
            <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#0f0f0f;padding:40px 20px;">
                <tr>
                    <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="max-width:600px;width:100%%;">
                            <tr>
                                <td style="background:linear-gradient(135deg,#6441a5,#9b59b6);padding:30px;text-align:center;border-radius:12px 12px 0 0;">
                                    <h1 style="margin:0;color:#ffffff;font-size:28px;font-weight:700;">🔴 %s</h1>
                                    <p style="margin:5px 0 0;color:rgba(255,255,255,0.8);font-size:14px;">Live Streaming Platform</p>
                                </td>
                            </tr>
                            <tr>
                                <td style="background:#1a1a2e;padding:40px;border-radius:0 0 12px 12px;">
                                    %s
                                </td>
                            </tr>
                            <tr>
                                <td style="padding:24px;text-align:center;">
                                    <p style="margin:0;color:#666;font-size:12px;">© 2026 %s. All rights reserved.</p>
                                    <p style="margin:8px 0 0;color:#666;font-size:12px;">
                                        Need help? <a href="mailto:%s" style="color:#9b59b6;text-decoration:none;">Contact Support</a>
                                    </p>
                                </td>
                            </tr>
                        </table>
                    </td>
                </tr>
            </table>
        </body>
        </html>
        """.formatted(title, appName, content, appName, supportEmail);
    }

    private String button(String url, String text) {
        return """
        <table cellpadding="0" cellspacing="0" style="margin:24px auto;">
            <tr>
                <td style="background:linear-gradient(135deg,#6441a5,#9b59b6);border-radius:8px;">
                    <a href="%s" style="display:inline-block;padding:14px 32px;color:#ffffff;text-decoration:none;font-size:16px;font-weight:600;">%s</a>
                </td>
            </tr>
        </table>
        """.formatted(url, text);
    }

    private String infoBox(String html) {
        return "<div style=\"background:#16213e;border-left:4px solid #6441a5;border-radius:4px;padding:16px;margin:20px 0;\">%s</div>".formatted(html);
    }

    private String h2(String text) {
        return "<h2 style=\"margin:0 0 16px;color:#ffffff;font-size:22px;font-weight:600;\">%s</h2>".formatted(text);
    }

    private String p(String text) {
        return "<p style=\"margin:0 0 16px;color:#b0b0b0;font-size:15px;line-height:1.6;\">%s</p>".formatted(text);
    }

    private String small(String text) {
        return "<p style=\"margin:16px 0 0;color:#666;font-size:12px;text-align:center;\">%s</p>".formatted(text);
    }

    // ─── Templates ────────────────────────────────────────

    public String welcomeEmail(String username) {
        String content = h2("Welcome to " + appName + ", " + username + "! 🎉")
                + p("You're now part of the fastest-growing live streaming community. Start streaming, discover content, and connect with viewers worldwide.")
                + infoBox("""
                    <p style="margin:0 0 8px;color:#9b59b6;font-weight:600;font-size:14px;">🚀 GET STARTED</p>
                    <p style="margin:0 0 6px;color:#b0b0b0;font-size:14px;">📺 <strong style="color:#fff;">Go Live</strong> — Start your first stream</p>
                    <p style="margin:0 0 6px;color:#b0b0b0;font-size:14px;">🔍 <strong style="color:#fff;">Discover</strong> — Find amazing streams</p>
                    <p style="margin:0;color:#b0b0b0;font-size:14px;">✂️ <strong style="color:#fff;">Clips</strong> — Share your best moments</p>
                    """)
                + button(appUrl + "/dashboard", "Go to Dashboard")
                + small("If you didn't create this account, please ignore this email.");
        return wrapInLayout("Welcome to " + appName, content);
    }

    public String emailVerificationEmail(String username, String verificationToken) {
        String verifyUrl = appUrl + "/verify-email?token=" + verificationToken;
        String content = h2("Verify Your Email Address ✉️")
                + p("Hi " + username + ", thanks for signing up! Please verify your email address to activate your account.")
                + button(verifyUrl, "Verify Email Address")
                + infoBox("""
                    <p style="margin:0 0 4px;color:#666;font-size:12px;">Or copy this link into your browser:</p>
                    <p style="margin:0;color:#9b59b6;font-size:12px;word-break:break-all;">%s</p>
                    """.formatted(verifyUrl))
                + small("This link expires in 24 hours. If you didn't create this account, please ignore this email.");
        return wrapInLayout("Verify Your Email - " + appName, content);
    }

    public String passwordResetEmail(String username, String resetToken) {
        String resetUrl = appUrl + "/reset-password?token=" + resetToken;
        // CHANGED: From "Reset Your Password 🔐" to "Account Security Update 🔐"
        String content = h2("Account Security Update 🔐")
                + p("Hi " + username + ", we received a request to update your password. Click below to create a new password.")
                + button(resetUrl, "Update Password")
                + infoBox("""
                    <p style="margin:0 0 8px;color:#e74c3c;font-weight:600;font-size:14px;">⚠️ SECURITY NOTICE</p>
                    <p style="margin:0;color:#b0b0b0;font-size:13px;">This link expires in <strong style="color:#fff;">1 hour</strong>. If you didn't request this, please contact support immediately.</p>
                    """)
                + small("If you didn't request this, please ignore this email.");
        return wrapInLayout("Account Security Update - " + appName, content);
    }

    public String passwordChangedEmail(String username) {
        String content = h2("Password Changed Successfully ✅")
                + p("Hi " + username + ", your password has been changed successfully.")
                + infoBox("""
                    <p style="margin:0 0 8px;color:#e74c3c;font-weight:600;font-size:14px;">⚠️ NOT YOU?</p>
                    <p style="margin:0;color:#b0b0b0;font-size:13px;">If you didn't make this change, reset your password immediately and contact support.</p>
                    """)
                + button(appUrl + "/login", "Sign In to Your Account")
                + small("This is an automated security notification.");
        return wrapInLayout("Password Changed - " + appName, content);
    }

    public String newFollowerEmail(String username, String followerUsername) {
        String content = h2("You have a new follower! 🎉")
                + p("<strong style=\"color:#fff;\">" + followerUsername + "</strong> is now following your channel on " + appName + ".")
                + button(appUrl + "/profile/" + followerUsername, "View " + followerUsername + "'s Profile")
                + small("You can manage notification preferences in your account settings.");
        return wrapInLayout("New Follower - " + appName, content);
    }

    public String subscriptionReceivedEmail(String streamerUsername, String subscriberUsername,
                                            String tierName, double amount) {
        String content = h2("New Subscription! 💜")
                + p("<strong style=\"color:#fff;\">" + subscriberUsername + "</strong> just subscribed to your channel!")
                + infoBox("""
                    <p style="margin:0 0 6px;color:#b0b0b0;font-size:14px;">Subscriber: <strong style="color:#fff;">%s</strong></p>
                    <p style="margin:0 0 6px;color:#b0b0b0;font-size:14px;">Tier: <strong style="color:#9b59b6;">%s</strong></p>
                    <p style="margin:0;color:#b0b0b0;font-size:14px;">Amount: <strong style="color:#2ecc71;">$%.2f</strong></p>
                    """.formatted(subscriberUsername, tierName, amount))
                + button(appUrl + "/dashboard/earnings", "View Your Earnings")
                + small("Thank you for creating amazing content!");
        return wrapInLayout("New Subscription - " + appName, content);
    }

    public String donationReceivedEmail(String streamerUsername, String donorUsername,
                                        double amount, String message) {
        String msgSection = (message != null && !message.isBlank())
                ? infoBox("<p style=\"margin:0 0 4px;color:#666;font-size:12px;\">MESSAGE</p>"
                + "<p style=\"margin:0;color:#fff;font-style:italic;\">\"" + message + "\"</p>")
                : "";
        String content = h2("You received a donation! 💰")
                + p("<strong style=\"color:#fff;\">" + donorUsername + "</strong> donated "
                + "<strong style=\"color:#2ecc71;\">$" + String.format("%.2f", amount) + "</strong> to your channel!")
                + msgSection
                + button(appUrl + "/dashboard/earnings", "View Earnings")
                + small("Keep up the amazing content!");
        return wrapInLayout("New Donation - " + appName, content);
    }

    public String streamLiveEmail(String followerUsername, String streamerUsername,
                                  String streamTitle, String streamUrl) {
        String content = h2(streamerUsername + " is LIVE! 🔴")
                + p("Hey " + followerUsername + ", <strong style=\"color:#fff;\">" + streamerUsername + "</strong> just started streaming!")
                + infoBox("<p style=\"margin:0 0 4px;color:#666;font-size:12px;\">NOW STREAMING</p>"
                + "<p style=\"margin:0;color:#fff;font-size:16px;font-weight:600;\">" + streamTitle + "</p>")
                + button(streamUrl, "Watch Now 🎮")
                + small("You can manage notification preferences in your account settings.");
        return wrapInLayout(streamerUsername + " is Live - " + appName, content);
    }
}