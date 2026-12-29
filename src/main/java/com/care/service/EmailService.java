package com.care.service;

import com.care.dto.OrderDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.agent}")
    private String agentEmail;

    public void sendOrderConfirmation(OrderDto order)
            throws MessagingException {

        var client = order.getClient();

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                message,
                true,
                StandardCharsets.UTF_8.name()
        );

        helper.setFrom("no-reply@company.com");
        helper.setTo(agentEmail);
        helper.setSubject(
                "Order Confirmation - " + order.getOrderId()
        );

        helper.setText(buildHtmlContent(order), true);

        mailSender.send(message);
    }

    private String buildHtmlContent(OrderDto order) {

        var client = order.getClient();

        var formatter = DateTimeFormatter.ofPattern(
                "dd/MM/yyyy HH:mm"
        );

        var products = order.getProducts()
                .stream()
                .map(product -> """
                        <tr>
                            <td style="padding: 10px; border: 1px solid #ddd;">
                                %s
                            </td>
                            <td style="padding: 10px; border: 1px solid #ddd;">
                                %s
                            </td>
                            <td style="padding: 10px; border: 1px solid #ddd;">
                                %s
                            </td>
                        </tr>
                        """.formatted(
                        escapeHtml(product.getProductName().name()),
                        escapeHtml(product.getPackageName().name()),
                        escapeHtml(product.getStatus().name())
                ))
                .collect(Collectors.joining());

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                </head>
                <body style="font-family: Arial, sans-serif;
                             color: #333;
                             line-height: 1.6;">

                    <h2 style="color: #2457a7;">
                        Order Confirmation
                    </h2>

                    <h3>Order Details</h3>
                    <p><strong>Order Number:</strong> %s</p>
                    <p><strong>Order Date:</strong> %s</p>

                    <h3>Customer Information</h3>
                    <p><strong>Name:</strong> %s %s</p>
                    <p><strong>Email:</strong> %s</p>
                    <p><strong>Phone:</strong> %s</p>

                    <h3>Installation Details</h3>
                    <p><strong>Address:</strong> %s</p>
                    <p><strong>Installation Date:</strong> %s</p>

                    <h3>Ordered Products</h3>

                    <table style="width: 100%%;
                                  border-collapse: collapse;">
                        <thead>
                            <tr style="background-color: #f2f2f2;">
                                <th style="padding: 10px; border: 1px solid #ddd;">
                                    Product
                                </th>
                                <th style="padding: 10px; border: 1px solid #ddd;">
                                    Package
                                </th>
                                <th style="padding: 10px; border: 1px solid #ddd;">
                                    Status
                                </th>
                            </tr>
                        </thead>
                        <tbody>
                            %s
                        </tbody>
                    </table>

                    <br>

                    <p>
                        <strong>Customer Support Team</strong>
                    </p>

                </body>
                </html>
                """.formatted(
                order.getOrderId(),
                order.getCreatedOn().format(formatter),
                escapeHtml(client.getFirstName()),
                escapeHtml(client.getLastName()),
                escapeHtml(client.getEmail()),
                escapeHtml(client.getPhoneNumber()),
                escapeHtml(client.getInstallationAddress()),
                order.getClient().getInstallationDate().format(formatter),
                products
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}