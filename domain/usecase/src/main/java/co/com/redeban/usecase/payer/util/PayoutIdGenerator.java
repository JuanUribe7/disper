package co.com.redeban.usecase.payer.util;

import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.payout.Payout;
import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@UtilityClass
public class PayoutIdGenerator {

    public static String generateDeterministicDisbursementId(Payout payout) {
        try {
            // Combinar datos únicos del payout para generar hash
            // NOTA: Solo usamos datos que sean consistentes entre procesamientos del mismo CSV
            StringBuilder contentBuilder = new StringBuilder();
            contentBuilder.append(payout.getNit() != null ? payout.getNit() : "")
                         .append("|")
                         .append(payout.getDigitalToken() != null ? payout.getDigitalToken() : "")
                         .append("|")
                         .append(payout.getTotalAmount() != null ? payout.getTotalAmount().toString() : "0")
                         .append("|")
                         .append(payout.getRecipients() != null ? payout.getRecipients().size() : 0);
            
            // Agregar hash de contenido de recipients para mayor determinismo
            if (payout.getRecipients() != null) {
                for (int i = 0; i < payout.getRecipients().size(); i++) {
                    var recipient = payout.getRecipients().get(i);
                    contentBuilder.append("|")
                                 .append(recipient.getSerial() != null ? recipient.getSerial() : "")
                                 .append("|")
                                 .append(recipient.getKey() != null ? recipient.getKey() : "")
                                 .append("|")
                                 .append(recipient.getAmount() != null ? recipient.getAmount().toString() : "0");
                }
            }
            
            String content = contentBuilder.toString();
            
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            
            // Convertir a hex string (primeros 16 chars para legibilidad)
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < Math.min(8, hash.length); i++) {
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            
            return "DISB-" + hexString.toString().toUpperCase();
        } catch (Exception e) {
            // En caso de error, usar UUID como fallback
            return "DISB-" + UUID.randomUUID().toString().substring(0, 16).replace("-", "").toUpperCase();
        }
    }

    public static String generateDeterministicTransactionId(Payout payout, DisbursementRecipient recipient) {
        try {
            // Combinar datos únicos del recipient dentro del payout
            String content = String.join("|",
                payout.getNit(),
                payout.getDigitalToken(),
                payout.getOriginDateTime(),
                recipient.getSerial(),
                recipient.getKey(),
                recipient.getAmount().toString(),
                recipient.getTaxRate() != null ? recipient.getTaxRate().toString() : "0"
            );
            
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < Math.min(8, hash.length); i++) {
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            
            return "TXN-" + hexString.toString().toUpperCase();
        } catch (Exception e) {
            // En caso de error, usar UUID como fallback
            return "TXN-" + UUID.randomUUID().toString().substring(0, 16).replace("-", "").toUpperCase();
        }
    }

    public static void generateAndSetTransactionIds(Payout payout) {
        if (payout.getRecipients() != null) {
            payout.getRecipients()
                .stream()
                .filter(recipient -> recipient != null) // Filter out null recipients
                .forEach(recipient -> 
                    recipient.setTransactionId(generateDeterministicTransactionId(payout, recipient)));
        }
    }
}