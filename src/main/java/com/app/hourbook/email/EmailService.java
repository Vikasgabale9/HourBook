package com.app.hourbook.email;

import java.security.SecureRandom;
import java.util.concurrent.CompletableFuture;

import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String fromEmail) {

        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    @Async
    public CompletableFuture<String> sendOtpEmail(String to, String otp)
            throws Exception {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("Recipient email is required");
        }

        if (otp == null || !otp.matches("\\d{6}")) {
            throw new IllegalArgumentException("OTP must contain exactly six digits");
        }

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);

        // OTP in the subject => visible in inbox list & notifications
        helper.setSubject(otp + " is your HourBook verification code");

        helper.setText(buildPlainText(otp), buildOtpHtml(otp));
        mailSender.send(message);

        return CompletableFuture.completedFuture(otp);
    }

    /** Plain-text fallback (also used by some clients for previews). */
    private String buildPlainText(String otp) {
        return "Your HourBook verification code is " + otp + ".\n\n"
                + "It expires in 5 minutes.\n"
                + "Never share this code with anyone.\n"
                + "If you didn't request it, you can safely ignore this email.";
    }

    private String buildOtpHtml(String otp) {

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <meta name="color-scheme" content="light">
              <meta name="supported-color-schemes" content="light">
              <title>HourBook Email Verification</title>
            </head>

            <body style="margin:0;padding:0;background:#eef2fb;
                         font-family:'Segoe UI',Roboto,Arial,Helvetica,sans-serif;
                         color:#16213a;-webkit-text-size-adjust:100%%;">

              <!-- Preheader: shown in inbox preview next to the subject -->
              <div style="display:none;font-size:1px;line-height:1px;
                          max-height:0;max-width:0;opacity:0;overflow:hidden;
                          mso-hide:all;color:#eef2fb;">
                Your HourBook code: %1$s. Expires in 5 minutes.
                &zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;
                &zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;
              </div>

              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0"
                     style="background:#eef2fb;padding:36px 12px;">
                <tr>
                  <td align="center">

                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0"
                           style="max-width:540px;background:#ffffff;border-radius:22px;
                                  overflow:hidden;
                                  box-shadow:0 12px 40px rgba(21,62,170,0.12);">

                      <!-- Top accent bar -->
                      <tr>
                        <td style="height:6px;line-height:6px;font-size:0;
                                   background:#22c55e;
                                   background-image:linear-gradient(90deg,#22c55e,#3b82f6,#6366f1);">
                          &nbsp;
                        </td>
                      </tr>

                      <!-- Header -->
                      <tr>
                        <td style="padding:34px 28px 30px;text-align:center;
                                   background:#0f2d8a;
                                   background-image:linear-gradient(135deg,#0f2d8a 0%%,#2457d6 60%%,#4f8bff 100%%);">

                          <div style="display:inline-block;width:54px;height:54px;
                                      line-height:54px;border-radius:16px;
                                      background:#ffffff;color:#2457d6;
                                      font-size:26px;font-weight:800;
                                      text-align:center;">
                            H
                          </div>

                          <div style="margin-top:14px;font-size:30px;font-weight:800;
                                      letter-spacing:-0.5px;color:#ffffff;">
                            HourBook
                          </div>

                          <div style="margin-top:6px;font-size:13px;
                                      letter-spacing:0.5px;color:#d6e3ff;">
                            Your game. Your ground. Your time.
                          </div>
                        </td>
                      </tr>

                      <!-- Intro -->
                      <tr>
                        <td style="padding:36px 32px 8px;text-align:center;">

                          <div style="display:inline-block;padding:6px 14px;
                                      border-radius:999px;background:#e8f0ff;
                                      font-size:11px;font-weight:700;
                                      color:#2457d6;letter-spacing:1.8px;
                                      text-transform:uppercase;">
                            Email verification
                          </div>

                          <h1 style="margin:18px 0 10px;font-size:27px;
                                     line-height:1.3;color:#16213a;">
                            Welcome to HourBook! &#127951;
                          </h1>

                          <p style="margin:0;font-size:15px;line-height:1.75;
                                    color:#5a6679;">
                            You're one step away from booking your favourite
                            sports grounds. Use the code below to verify
                            your email address.
                          </p>
                        </td>
                      </tr>

                      <!-- OTP box -->
                      <tr>
                        <td style="padding:24px 32px 10px;">

                          <div style="padding:28px 12px;text-align:center;
                                      background:#f4f8ff;
                                      background-image:linear-gradient(180deg,#f4f8ff,#eaf1ff);
                                      border:2px dashed #9db9f5;
                                      border-radius:18px;">

                            <div style="font-size:11px;font-weight:700;
                                        color:#5b6b87;letter-spacing:2.5px;">
                              YOUR ONE-TIME PASSWORD
                            </div>

                            <div style="margin-top:14px;font-size:44px;
                                        font-weight:800;letter-spacing:12px;
                                        padding-left:12px;color:#1d4ed8;
                                        font-family:'Courier New',Consolas,monospace;">
                              %1$s
                            </div>

                            <div style="margin-top:16px;">
                              <span style="display:inline-block;padding:6px 14px;
                                           border-radius:999px;background:#fff4e0;
                                           color:#b45309;font-size:12px;
                                           font-weight:700;">
                                &#9201; Expires in 5 minutes
                              </span>
                            </div>
                          </div>
                        </td>
                      </tr>

                      <!-- Security note -->
                      <tr>
                        <td style="padding:18px 32px 30px;">

                          <div style="padding:16px 18px;border-radius:12px;
                                      background:#fff8f1;border-left:4px solid #f59e0b;">
                            <p style="margin:0;font-size:13px;line-height:1.7;
                                      color:#7a5a2b;">
                              <strong>Stay safe:</strong> never share this code
                              with anyone. HourBook will never ask for your OTP
                              over a phone call, SMS or chat.
                            </p>
                          </div>

                          <p style="margin:20px 0 0;font-size:13px;line-height:1.7;
                                    color:#6b778c;text-align:center;">
                            Didn't request this code? You can safely ignore
                            this email &mdash; your account is secure.
                          </p>
                        </td>
                      </tr>

                      <!-- Footer -->
                      <tr>
                        <td style="padding:22px 24px;text-align:center;
                                   background:#f7f9ff;border-top:1px solid #e8eefb;">

                          <div style="font-size:13px;font-weight:800;color:#2457d6;">
                            HourBook
                          </div>

                          <div style="margin-top:6px;font-size:11px;
                                      line-height:1.7;color:#8a96ab;">
                            Book sports grounds by the hour.<br>
                            This is an automated email, please do not reply.
                          </div>
                        </td>
                      </tr>

                    </table>

                  </td>
                </tr>
              </table>

            </body>
            </html>
            """.formatted(otp);
    }

    // Name kept as-is so existing callers don't break
    public String genrateOtp() {

        int otp = 100000 + secureRandom.nextInt(900000);

        return String.valueOf(otp);
    }
}