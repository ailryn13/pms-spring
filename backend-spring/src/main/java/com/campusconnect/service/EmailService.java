package com.campusconnect.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Email Service for sending various types of emails.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username:noreply@campusconnect.com}")
    private String fromEmail;
    
    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;
    
    /**
     * Send a simple text email
     */
    @Async
    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
        }
    }
    
    /**
     * Send HTML email
     */
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            
            mailSender.send(message);
            log.info("HTML email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send HTML email to: {}", to, e);
        }
    }
    
    /**
     * Send password reset email
     */
    @Async
    public void sendPasswordResetEmail(String to, String token) {
        String resetUrl = frontendUrl + "/reset-password?token=" + token;
        
        String subject = "Password Reset Request - CampusConnect";
        String body = String.format("""
            <html>
            <body>
                <h2>Password Reset Request</h2>
                <p>You have requested to reset your password for CampusConnect.</p>
                <p>Click the link below to reset your password:</p>
                <p><a href="%s">Reset Password</a></p>
                <p>If you didn't request this, please ignore this email.</p>
                <p>This link will expire in 1 hour.</p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, resetUrl);
        
        sendHtmlEmail(to, subject, body);
    }
    
    /**
     * Send student invitation email
     */
    @Async
    public void sendInvitationEmail(String to, String invitationToken, String collegeName) {
        String registerUrl = frontendUrl + "/register?token=" + invitationToken;
        
        String subject = "Invitation to Join " + collegeName + " - CampusConnect";
        String body = String.format("""
            <html>
            <body>
                <h2>You're Invited!</h2>
                <p>You have been invited to join <strong>%s</strong> on CampusConnect.</p>
                <p>CampusConnect is a placement management system that helps connect students with opportunities.</p>
                <p>Click the link below to complete your registration:</p>
                <p><a href="%s">Complete Registration</a></p>
                <p>This invitation link will expire in 7 days.</p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, collegeName, registerUrl);
        
        sendHtmlEmail(to, subject, body);
    }
    
    /**
     * Send verification status email
     */
    @Async
    public void sendVerificationStatusEmail(String to, String studentName, boolean approved, String notes) {
        String subject = "Profile Verification " + (approved ? "Approved" : "Rejected") + " - CampusConnect";
        String status = approved ? "approved" : "rejected";
        String color = approved ? "#28a745" : "#dc3545";
        
        String body = String.format("""
            <html>
            <body>
                <h2>Profile Verification Update</h2>
                <p>Dear %s,</p>
                <p>Your profile has been <strong style="color: %s">%s</strong>.</p>
                %s
                <p>If you have any questions, please contact your college placement cell.</p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, studentName, color, status,
                notes != null && !notes.isBlank() ? "<p><strong>Notes:</strong> " + notes + "</p>" : "");
        
        sendHtmlEmail(to, subject, body);
    }
    
    /**
     * Send job drive notification email
     */
    @Async
    public void sendJobDriveNotification(String to, String studentName, String companyName, 
                                          String jobTitle, String deadline) {
        String subject = "New Job Opportunity: " + companyName + " - CampusConnect";
        
        String body = String.format("""
            <html>
            <body>
                <h2>New Job Opportunity!</h2>
                <p>Dear %s,</p>
                <p>A new job opportunity matching your profile is available:</p>
                <div style="background-color: #f8f9fa; padding: 15px; border-radius: 5px;">
                    <h3 style="color: #007bff; margin: 0;">%s</h3>
                    <p style="font-size: 18px; margin: 5px 0;"><strong>%s</strong></p>
                    <p style="color: #6c757d;">Application Deadline: %s</p>
                </div>
                <p>Login to CampusConnect to apply and view more details.</p>
                <p><a href="%s/jobs">View Job Details</a></p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, studentName, companyName, jobTitle, deadline, frontendUrl);
        
        sendHtmlEmail(to, subject, body);
    }
    
    /**
     * Send announcement notification email
     */
    @Async
    public void sendAnnouncementEmail(String to, String title, String content, String priority) {
        String subject = (priority.equals("HIGH") ? "[URGENT] " : "") + title + " - CampusConnect";
        
        String priorityColor = switch (priority) {
            case "HIGH" -> "#dc3545";
            case "MEDIUM" -> "#ffc107";
            default -> "#28a745";
        };
        
        String body = String.format("""
            <html>
            <body>
                <h2 style="color: %s;">%s</h2>
                <div style="background-color: #f8f9fa; padding: 15px; border-radius: 5px;">
                    %s
                </div>
                <p>View more details on CampusConnect.</p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, priorityColor, title, content);
        
        sendHtmlEmail(to, subject, body);
    }
    
    /**
     * Send application status update email
     */
    @Async
    public void sendApplicationStatusEmail(String to, String studentName, String companyName, 
                                            String jobTitle, String status) {
        String subject = "Application Update: " + companyName + " - CampusConnect";
        
        String statusColor = switch (status.toUpperCase()) {
            case "SELECTED", "ACCEPTED" -> "#28a745";
            case "REJECTED" -> "#dc3545";
            case "SHORTLISTED" -> "#007bff";
            default -> "#6c757d";
        };
        
        String body = String.format("""
            <html>
            <body>
                <h2>Application Status Update</h2>
                <p>Dear %s,</p>
                <p>Your application for <strong>%s</strong> at <strong>%s</strong> has been updated.</p>
                <div style="background-color: #f8f9fa; padding: 15px; border-radius: 5px; text-align: center;">
                    <h3 style="color: %s; margin: 0;">Status: %s</h3>
                </div>
                <p>Login to CampusConnect for more details.</p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, studentName, jobTitle, companyName, statusColor, status);
        
        sendHtmlEmail(to, subject, body);
    }
    
    /**
     * Send welcome email after registration
     */
    @Async
    public void sendWelcomeEmail(String to, String name, String collegeName) {
        String subject = "Welcome to CampusConnect!";
        
        String body = String.format("""
            <html>
            <body>
                <h2>Welcome to CampusConnect!</h2>
                <p>Dear %s,</p>
                <p>Your account has been created successfully for <strong>%s</strong>.</p>
                <h3>Getting Started:</h3>
                <ol>
                    <li>Complete your profile with academic details</li>
                    <li>Upload your resume</li>
                    <li>Wait for profile verification by your college</li>
                    <li>Start applying to job opportunities!</li>
                </ol>
                <p><a href="%s/dashboard">Go to Dashboard</a></p>
                <br>
                <p>Best regards,<br>CampusConnect Team</p>
            </body>
            </html>
            """, name, collegeName, frontendUrl);
        
        sendHtmlEmail(to, subject, body);
    }
}
