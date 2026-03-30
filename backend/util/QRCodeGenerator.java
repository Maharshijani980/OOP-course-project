package backend.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.awt.image.BufferedImage;

/**
 * QR Code Generator utility class
 * Uses ZXing library to generate QR codes for parking tickets
 */
public class QRCodeGenerator {
    
    /**
     * Generate QR Code image from text data
     * @param data Text data to encode in QR code
     * @param width QR code width
     * @param height QR code height
     * @return BufferedImage of QR code
     */
    public static BufferedImage generateQRCode(String data, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, width, height);
            return MatrixToImageWriter.toBufferedImage(bitMatrix);
        } catch (WriterException e) {
            System.err.println("Error generating QR code: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Generate QR Code with default size (200x200)
     * @param data Text data to encode
     * @return BufferedImage of QR code
     */
    public static BufferedImage generateQRCode(String data) {
        return generateQRCode(data, 200, 200);
    }
}
