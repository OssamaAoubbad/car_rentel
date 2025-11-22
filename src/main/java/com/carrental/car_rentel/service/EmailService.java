package com.carrental.car_rentel.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.name:Préférence Car}")
    private String appName;

    @Value("${app.company:Préférence Car - Location de Véhicules}")
    private String companyName;

    @Value("${app.support.phone:+212 5XX-XXXXXX}")
    private String supportPhone;

    @Value("${app.support.email:contact@preferencecar.ma}")
    private String supportEmail;

    /**
     * Méthode simple pour texte brut (gardée pour compatibilité)
     */
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(to);
            mail.setSubject(subject);
            mail.setText(body);
            mailSender.send(mail);

            log.info("Email texte envoyé avec succès à : {}", to);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email à : {} - {}", to, e.getMessage());
            throw new RuntimeException("Impossible d'envoyer l'email", e);
        }
    }

    /**
     * Méthode pour envoyer des emails HTML
     */
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("Email HTML envoyé avec succès à : {}", to);

        } catch (MessagingException e) {
            log.error("Erreur lors de l'envoi de l'email HTML à : {} - {}", to, e.getMessage());
            throw new RuntimeException("Impossible d'envoyer l'email HTML", e);
        }
    }

    /**
     * Email de confirmation d'inscription
     */
    public void sendConfirmationEmail(String to, String name, String token) {
        try {
            String subject = "✅ Confirmez votre compte - " + appName;
            String htmlBody = buildModernConfirmationEmail(name, token);
            sendHtmlEmail(to, subject, htmlBody);

        } catch (Exception e) {
            log.warn("Échec envoi HTML, fallback vers texte simple pour : {}", to);
            String subject = "Confirmez votre compte - " + appName;
            String textBody = buildSimpleConfirmationEmail(name, token);
            sendEmail(to, subject, textBody);
        }
    }

    /**
     * Email de bienvenue après confirmation
     */
    public void sendWelcomeEmail(String to, String name) {
        try {
            String subject = "🎉 Bienvenue chez " + appName + " !";
            String htmlBody = buildWelcomeEmail(name);
            sendHtmlEmail(to, subject, htmlBody);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de bienvenue à : {}", to);
        }
    }

    /**
     * Email de confirmation de réservation
     */
    public void sendBookingConfirmationEmail(String to, String name, String vehicleModel,
                                             String startDate, String endDate, String bookingRef) {
        try {
            String subject = "🚗 Confirmation de réservation - " + bookingRef;
            String htmlBody = buildBookingConfirmationEmail(name, vehicleModel, startDate, endDate, bookingRef);
            sendHtmlEmail(to, subject, htmlBody);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de confirmation de réservation à : {}", to);
        }
    }

    /**
     * Email de rappel avant la location
     */
    public void sendReminderEmail(String to, String name, String vehicleModel,
                                  String pickupDate, String pickupLocation) {
        try {
            String subject = "⏰ Rappel : Votre location commence demain - " + appName;
            String htmlBody = buildReminderEmail(name, vehicleModel, pickupDate, pickupLocation);
            sendHtmlEmail(to, subject, htmlBody);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de rappel à : {}", to);
        }
    }

    /**
     * Email de remerciement après retour du véhicule
     */
    public void sendThankYouEmail(String to, String name, String vehicleModel) {
        try {
            String subject = "❤️ Merci pour votre confiance - " + appName;
            String htmlBody = buildThankYouEmail(name, vehicleModel);
            sendHtmlEmail(to, subject, htmlBody);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de remerciement à : {}", to);
        }
    }

    /**
     * Email de réinitialisation de mot de passe
     */
    public void sendResetPasswordEmail(String to, String name, String token) {
        try {
            String subject = "🔐 Réinitialisation de votre mot de passe - " + appName;
            String htmlBody = buildResetPasswordEmail(name, token);
            sendHtmlEmail(to, subject, htmlBody);

        } catch (Exception e) {
            log.warn("Échec envoi HTML, fallback vers texte simple pour : {}", to);
            String subject = "Réinitialisation de votre mot de passe - " + appName;
            String textBody = buildSimpleResetPasswordEmail(name, token);
            sendEmail(to, subject, textBody);
        }
    }

    /**
     * Template HTML moderne - Email de confirmation d'inscription
     */
    private String buildModernConfirmationEmail(String name, String token) {
        String confirmLink = frontendUrl + "/confirm?token=" + token;

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>")
                .append("<html lang=\"fr\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>Confirmation de compte</title>")
                .append("<style>")
                .append(getCommonStyles())
                .append("</style>")
                .append("</head>")
                .append("<body>")
                .append("<div class=\"container\">")
                .append("<div class=\"header\">")
                .append("<div class=\"logo\">🚗</div>")
                .append("<h1>").append(appName).append("</h1>")
                .append("<p>Votre partenaire location de confiance</p>")
                .append("</div>")
                .append("<div class=\"content\">")
                .append("<div class=\"greeting\">Bonjour ").append(name).append(" ! 👋</div>")
                .append("<div class=\"message\">")
                .append("<p><strong>Bienvenue chez ").append(appName).append(" !</strong> 🎉</p>")
                .append("<p>Nous sommes ravis de vous compter parmi nos clients. Pour finaliser la création de votre compte et accéder à tous nos véhicules, veuillez confirmer votre adresse email.</p>")
                .append("<p>Une fois votre compte activé, vous pourrez :</p>")
                .append("<ul style=\"margin: 15px 0; padding-left: 20px;\">")
                .append("<li>Parcourir notre flotte de véhicules disponibles</li>")
                .append("<li>Réserver en ligne en quelques clics</li>")
                .append("<li>Gérer vos réservations facilement</li>")
                .append("<li>Bénéficier d'offres exclusives</li>")
                .append("</ul>")
                .append("</div>")
                .append("<div class=\"cta-container\">")
                .append("<a href=\"").append(confirmLink).append("\" class=\"cta-button\">")
                .append("✅ Confirmer mon compte")
                .append("</a>")
                .append("</div>")
                .append("<div class=\"security-note\">")
                .append("<strong>🔒 Note de sécurité</strong>")
                .append("<p>Ce lien est valide pendant 24 heures. Si le lien expire, vous pourrez demander un nouveau lien de confirmation.</p>")
                .append("</div>")
                .append("<div class=\"alternative-link\">")
                .append("<p><strong>Le bouton ne fonctionne pas ?</strong> Copiez et collez ce lien dans votre navigateur :</p>")
                .append("<a href=\"").append(confirmLink).append("\">").append(confirmLink).append("</a>")
                .append("</div>")
                .append("</div>")
                .append(buildFooter())
                .append("</div>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    /**
     * Template HTML - Email de bienvenue
     */
    private String buildWelcomeEmail(String name) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>")
                .append("<html lang=\"fr\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>Bienvenue !</title>")
                .append("<style>")
                .append(getCommonStyles())
                .append(".header { background: linear-gradient(135deg, #28a745 0%, #20c997 100%); }")
                .append("</style>")
                .append("</head>")
                .append("<body>")
                .append("<div class=\"container\">")
                .append("<div class=\"header\">")
                .append("<div class=\"logo\">🎉</div>")
                .append("<h1>Compte activé avec succès !</h1>")
                .append("<p>Bienvenue dans la famille Préférence Car</p>")
                .append("</div>")
                .append("<div class=\"content\">")
                .append("<div class=\"greeting\">Félicitations ").append(name).append(" ! 🚀</div>")
                .append("<div class=\"message\">")
                .append("<p>Votre compte a été activé avec succès ! Vous pouvez maintenant accéder à toute notre flotte de véhicules.</p>")
                .append("<p><strong>Prêt à réserver votre premier véhicule ?</strong></p>")
                .append("<p>Découvrez nos catégories :</p>")
                .append("<ul style=\"margin: 15px 0; padding-left: 20px;\">")
                .append("<li>🚙 SUV & 4x4 - Pour vos aventures</li>")
                .append("<li>🚗 Citadines - Économiques et pratiques</li>")
                .append("<li>🏎️ Berlines Premium - Confort et élégance</li>")
                .append("<li>🚐 Utilitaires - Pour vos déménagements</li>")
                .append("</ul>")
                .append("</div>")
                .append("<div class=\"cta-container\">")
                .append("<a href=\"").append(frontendUrl).append("/vehicles\" class=\"cta-button\" style=\"background: linear-gradient(135deg, #28a745 0%, #20c997 100%);\">")
                .append("🚗 Découvrir nos véhicules")
                .append("</a>")
                .append("</div>")
                .append("</div>")
                .append(buildFooter())
                .append("</div>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    /**
     * Template HTML - Confirmation de réservation
     */
    private String buildBookingConfirmationEmail(String name, String vehicleModel,
                                                 String startDate, String endDate, String bookingRef) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>")
                .append("<html lang=\"fr\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>Confirmation de réservation</title>")
                .append("<style>")
                .append(getCommonStyles())
                .append(".booking-details { background: #f8f9fa; border-radius: 8px; padding: 20px; margin: 20px 0; border-left: 4px solid #667eea; }")
                .append(".booking-details .detail-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #e9ecef; }")
                .append(".booking-details .detail-row:last-child { border-bottom: none; }")
                .append(".booking-details .label { font-weight: 600; color: #2c3e50; }")
                .append(".booking-details .value { color: #667eea; font-weight: 500; }")
                .append("</style>")
                .append("</head>")
                .append("<body>")
                .append("<div class=\"container\">")
                .append("<div class=\"header\">")
                .append("<div class=\"logo\">🚗</div>")
                .append("<h1>Réservation confirmée !</h1>")
                .append("<p>Référence : ").append(bookingRef).append("</p>")
                .append("</div>")
                .append("<div class=\"content\">")
                .append("<div class=\"greeting\">Bonjour ").append(name).append(" ! 👋</div>")
                .append("<div class=\"message\">")
                .append("<p><strong>Votre réservation est confirmée !</strong> 🎉</p>")
                .append("<p>Nous avons bien reçu votre réservation. Voici les détails :</p>")
                .append("</div>")
                .append("<div class=\"booking-details\">")
                .append("<div class=\"detail-row\">")
                .append("<span class=\"label\">🚙 Véhicule :</span>")
                .append("<span class=\"value\">").append(vehicleModel).append("</span>")
                .append("</div>")
                .append("<div class=\"detail-row\">")
                .append("<span class=\"label\">📅 Début :</span>")
                .append("<span class=\"value\">").append(startDate).append("</span>")
                .append("</div>")
                .append("<div class=\"detail-row\">")
                .append("<span class=\"label\">📅 Fin :</span>")
                .append("<span class=\"value\">").append(endDate).append("</span>")
                .append("</div>")
                .append("<div class=\"detail-row\">")
                .append("<span class=\"label\">📋 Référence :</span>")
                .append("<span class=\"value\">").append(bookingRef).append("</span>")
                .append("</div>")
                .append("</div>")
                .append("<div class=\"security-note\">")
                .append("<strong>📋 Documents à prévoir</strong>")
                .append("<p>Pour récupérer votre véhicule, pensez à apporter :")
                .append("<ul style=\"margin: 10px 0; padding-left: 20px;\">")
                .append("<li>Votre permis de conduire valide</li>")
                .append("<li>Une pièce d'identité</li>")
                .append("<li>Un justificatif de domicile récent</li>")
                .append("<li>Une carte bancaire pour le dépôt de garantie</li>")
                .append("</ul>")
                .append("</p>")
                .append("</div>")
                .append("<div class=\"cta-container\">")
                .append("<a href=\"").append(frontendUrl).append("/bookings/").append(bookingRef).append("\" class=\"cta-button\">")
                .append("📱 Voir ma réservation")
                .append("</a>")
                .append("</div>")
                .append("</div>")
                .append(buildFooter())
                .append("</div>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    /**
     * Template HTML - Rappel avant location
     */
    private String buildReminderEmail(String name, String vehicleModel,
                                      String pickupDate, String pickupLocation) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>")
                .append("<html lang=\"fr\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>Rappel de location</title>")
                .append("<style>")
                .append(getCommonStyles())
                .append(".header { background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%); }")
                .append("</style>")
                .append("</head>")
                .append("<body>")
                .append("<div class=\"container\">")
                .append("<div class=\"header\">")
                .append("<div class=\"logo\">⏰</div>")
                .append("<h1>Votre location commence bientôt !</h1>")
                .append("<p>Préparez-vous pour votre départ</p>")
                .append("</div>")
                .append("<div class=\"content\">")
                .append("<div class=\"greeting\">Bonjour ").append(name).append(" ! 👋</div>")
                .append("<div class=\"message\">")
                .append("<p><strong>Votre location commence demain !</strong> 🚗</p>")
                .append("<p>Nous avons hâte de vous accueillir. Voici un rappel de votre réservation :</p>")
                .append("<ul style=\"margin: 15px 0; padding-left: 20px;\">")
                .append("<li><strong>Véhicule :</strong> ").append(vehicleModel).append("</li>")
                .append("<li><strong>Date de retrait :</strong> ").append(pickupDate).append("</li>")
                .append("<li><strong>Lieu de retrait :</strong> ").append(pickupLocation).append("</li>")
                .append("</ul>")
                .append("<p>N'oubliez pas d'apporter tous les documents nécessaires !</p>")
                .append("</div>")
                .append("<div class=\"cta-container\">")
                .append("<a href=\"").append(frontendUrl).append("/bookings\" class=\"cta-button\" style=\"background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);\">")
                .append("📋 Voir mes réservations")
                .append("</a>")
                .append("</div>")
                .append("</div>")
                .append(buildFooter())
                .append("</div>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    /**
     * Template HTML - Réinitialisation de mot de passe
     */
    private String buildResetPasswordEmail(String name, String token) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>")
                .append("<html lang=\"fr\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>Réinitialisation de mot de passe</title>")
                .append("<style>")
                .append(getCommonStyles())
                .append(".header { background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%); }")
                .append("</style>")
                .append("</head>")
                .append("<body>")
                .append("<div class=\"container\">")
                .append("<div class=\"header\">")
                .append("<div class=\"logo\">🔐</div>")
                .append("<h1>Réinitialisation de mot de passe</h1>")
                .append("<p>Sécurisez votre compte</p>")
                .append("</div>")
                .append("<div class=\"content\">")
                .append("<div class=\"greeting\">Bonjour ").append(name).append(" ! 👋</div>")
                .append("<div class=\"message\">")
                .append("<p><strong>Vous avez demandé à réinitialiser votre mot de passe</strong></p>")
                .append("<p>Nous avons reçu une demande de réinitialisation de mot de passe pour votre compte ").append(appName).append(".</p>")
                .append("<p>Pour créer un nouveau mot de passe, cliquez sur le bouton ci-dessous :</p>")
                .append("</div>")
                .append("<div class=\"cta-container\">")
                .append("<a href=\"").append(resetLink).append("\" class=\"cta-button\" style=\"background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);\">")
                .append("🔑 Réinitialiser mon mot de passe")
                .append("</a>")
                .append("</div>")
                .append("<div class=\"security-note\">")
                .append("<strong>⚠️ Important - Sécurité</strong>")
                .append("<p>Ce lien est valide pendant <strong>1 heure</strong> seulement. Après ce délai, vous devrez faire une nouvelle demande.</p>")
                .append("<p style=\"margin-top: 10px;\"><strong>Vous n'avez pas demandé cette réinitialisation ?</strong><br>")
                .append("Si vous n'êtes pas à l'origine de cette demande, ignorez cet email. Votre mot de passe actuel reste inchangé et votre compte est en sécurité.</p>")
                .append("</div>")
                .append("<div class=\"alternative-link\">")
                .append("<p><strong>Le bouton ne fonctionne pas ?</strong> Copiez et collez ce lien dans votre navigateur :</p>")
                .append("<a href=\"").append(resetLink).append("\">").append(resetLink).append("</a>")
                .append("</div>")
                .append("<div class=\"message\" style=\"margin-top: 30px; padding-top: 20px; border-top: 1px solid #e9ecef;\">")
                .append("<p style=\"font-size: 14px; color: #666;\">")
                .append("<strong>💡 Conseils pour un mot de passe sécurisé :</strong></p>")
                .append("<ul style=\"font-size: 14px; color: #666; margin: 10px 0; padding-left: 20px;\">")
                .append("<li>Minimum 8 caractères</li>")
                .append("<li>Mélangez majuscules et minuscules</li>")
                .append("<li>Incluez des chiffres et des caractères spéciaux</li>")
                .append("<li>N'utilisez pas d'informations personnelles</li>")
                .append("</ul>")
                .append("</div>")
                .append("</div>")
                .append(buildFooter())
                .append("</div>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    /**
     * Template HTML - Remerciement
     */
    private String buildThankYouEmail(String name, String vehicleModel) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>")
                .append("<html lang=\"fr\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>Merci !</title>")
                .append("<style>")
                .append(getCommonStyles())
                .append(".header { background: linear-gradient(135deg, #e91e63 0%, #9c27b0 100%); }")
                .append("</style>")
                .append("</head>")
                .append("<body>")
                .append("<div class=\"container\">")
                .append("<div class=\"header\">")
                .append("<div class=\"logo\">❤️</div>")
                .append("<h1>Merci pour votre confiance !</h1>")
                .append("<p>Votre satisfaction est notre priorité</p>")
                .append("</div>")
                .append("<div class=\"content\">")
                .append("<div class=\"greeting\">Bonjour ").append(name).append(" ! 👋</div>")
                .append("<div class=\"message\">")
                .append("<p><strong>Merci d'avoir choisi ").append(appName).append(" !</strong> 🙏</p>")
                .append("<p>Nous espérons que votre expérience avec notre <strong>").append(vehicleModel).append("</strong> a été agréable.</p>")
                .append("<p>Votre avis compte pour nous ! Partagez votre expérience et aidez-nous à nous améliorer.</p>")
                .append("<p><strong>Bénéficiez de 10% de réduction sur votre prochaine location en laissant un avis !</strong> 🎁</p>")
                .append("</div>")
                .append("<div class=\"cta-container\">")
                .append("<a href=\"").append(frontendUrl).append("/review\" class=\"cta-button\" style=\"background: linear-gradient(135deg, #e91e63 0%, #9c27b0 100%);\">")
                .append("⭐ Laisser un avis")
                .append("</a>")
                .append("</div>")
                .append("</div>")
                .append(buildFooter())
                .append("</div>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    /**
     * Styles CSS communs
     */
    private String getCommonStyles() {
        return "* { margin: 0; padding: 0; box-sizing: border-box; }"
                + "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; background-color: #f8f9fa; padding: 20px 0; }"
                + ".container { max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1); }"
                + ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 40px 30px; text-align: center; color: white; }"
                + ".logo { width: 80px; height: 80px; background-color: rgba(255, 255, 255, 0.2); border-radius: 50%; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center; font-size: 32px; font-weight: bold; }"
                + ".header h1 { font-size: 28px; margin-bottom: 8px; font-weight: 600; }"
                + ".header p { font-size: 16px; opacity: 0.9; }"
                + ".content { padding: 40px 30px; }"
                + ".greeting { font-size: 24px; margin-bottom: 20px; color: #2c3e50; font-weight: 600; }"
                + ".message { font-size: 16px; line-height: 1.8; margin-bottom: 30px; color: #555; }"
                + ".message p { margin-bottom: 15px; }"
                + ".cta-container { text-align: center; margin: 30px 0; }"
                + ".cta-button { display: inline-block; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white !important; padding: 18px 40px; text-decoration: none; border-radius: 50px; font-weight: 600; font-size: 16px; transition: all 0.3s ease; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3); }"
                + ".cta-button:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4); }"
                + ".security-note { background: linear-gradient(135deg, #fff3cd 0%, #ffeaa7 100%); border-left: 4px solid #f39c12; border-radius: 8px; padding: 20px; margin: 25px 0; }"
                + ".security-note strong { color: #856404; display: block; margin-bottom: 8px; font-size: 16px; }"
                + ".security-note p { color: #856404; font-size: 14px; margin: 0; }"
                + ".alternative-link { margin-top: 25px; padding: 20px; background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%); border-radius: 8px; border-left: 4px solid #667eea; }"
                + ".alternative-link p { font-size: 14px; color: #666; margin-bottom: 10px; }"
                + ".alternative-link a { word-break: break-all; color: #667eea; text-decoration: none; font-weight: 500; }"
                + ".footer { background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%); padding: 30px; text-align: center; border-top: 1px solid #e9ecef; }"
                + ".footer .app-name { font-size: 18px; font-weight: 700; color: #2c3e50; margin-bottom: 5px; }"
                + ".footer .company { font-size: 14px; color: #666; margin-bottom: 15px; }"
                + ".footer .contact { font-size: 13px; color: #888; margin: 10px 0; }"
                + ".footer .disclaimer { font-size: 12px; color: #999; margin-top: 15px; line-height: 1.4; }"
                + "@media (max-width: 600px) { .container { margin: 10px; border-radius: 8px; } .header, .content, .footer { padding: 25px 20px; } .header h1 { font-size: 24px; } .greeting { font-size: 20px; } .cta-button { display: block; text-align: center; padding: 16px 30px; } }";
    }

    /**
     * Footer HTML commun
     */
    private String buildFooter() {
        return "<div class=\"footer\">"
                + "<div class=\"app-name\">" + appName + "</div>"
                + "<div class=\"company\">" + companyName + "</div>"
                + "<div class=\"contact\">📞 " + supportPhone + " | 📧 " + supportEmail + "</div>"
                + "<div class=\"disclaimer\">"
                + "Cet email a été envoyé automatiquement, merci de ne pas y répondre.<br>"
                + "Pour toute question, contactez notre service client."
                + "</div>"
                + "</div>";
    }

    /**
     * Fallback texte simple
     */
    private String buildSimpleConfirmationEmail(String name, String token) {
        String confirmLink = frontendUrl + "/confirm?token=" + token;

        return "Bonjour " + name + ",\n\n"
                + "Bienvenue chez " + appName + " ! 🎉\n\n"
                + "Merci de vous être inscrit sur notre plateforme de location de véhicules.\n"
                + "Veuillez cliquer sur le lien ci-dessous pour activer votre compte :\n\n"
                + confirmLink + "\n\n"
                + "Ce lien est valide pendant 24 heures pour des raisons de sécurité.\n\n"
                + "Si vous n'avez pas créé de compte, vous pouvez ignorer cet email.\n\n"
                + "Cordialement,\n"
                + "L'équipe " + appName + "\n"
                + companyName + "\n"
                + "Tél : " + supportPhone + "\n"
                + "Email : " + supportEmail;
    }

    /**
     * Fallback texte simple - Réinitialisation de mot de passe
     */
    private String buildSimpleResetPasswordEmail(String name, String token) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;

        return "Bonjour " + name + ",\n\n"
                + "Vous avez demandé à réinitialiser votre mot de passe pour votre compte " + appName + ".\n\n"
                + "Pour créer un nouveau mot de passe, cliquez sur le lien ci-dessous :\n\n"
                + resetLink + "\n\n"
                + "⚠️ IMPORTANT :\n"
                + "- Ce lien est valide pendant 1 heure seulement\n"
                + "- Si vous n'avez pas demandé cette réinitialisation, ignorez cet email\n"
                + "- Votre mot de passe actuel reste inchangé tant que vous ne créez pas un nouveau\n\n"
                + "Conseils pour un mot de passe sécurisé :\n"
                + "- Minimum 8 caractères\n"
                + "- Mélangez majuscules et minuscules\n"
                + "- Incluez des chiffres et des caractères spéciaux\n"
                + "- N'utilisez pas d'informations personnelles\n\n"
                + "Si vous avez besoin d'aide, contactez notre service client :\n"
                + "Tél : " + supportPhone + "\n"
                + "Email : " + supportEmail + "\n\n"
                + "Cordialement,\n"
                + "L'équipe " + appName + "\n"
                + companyName;
    }
}