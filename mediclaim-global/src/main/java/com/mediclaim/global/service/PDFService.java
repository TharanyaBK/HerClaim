package com.mediclaim.global.service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.mediclaim.global.model.Treatment;
import com.mediclaim.global.util.QRCodeGenerator;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PDFService {

    public byte[] generate(Treatment t) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // Header
        doc.add(new Paragraph("MediClaim Global")
                .setFont(bold)
                .setFontSize(24)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.BLUE));

        doc.add(new Paragraph("Insurance Claim Receipt")
                .setFont(bold)
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER));

        doc.add(new Paragraph(""));

        // Table
        Table table = new Table(UnitValue.createPercentArray(2));
        table.setWidth(UnitValue.createPercentValue(90));
        table.setHorizontalAlignment(HorizontalAlignment.CENTER);
        table.setBorder(Border.NO_BORDER);

        table.addCell(new Cell().add(new Paragraph("Patient Name").setFont(bold)).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph(t.getPatientName())).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph("Hospital").setFont(bold)).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph(t.getHospital())).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph("Date").setFont(bold)).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph(t.getTreatmentDate().toString())).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph("Amount").setFont(bold)).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph("₹" + t.getAmount())).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph("Diagnosis").setFont(bold)).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph(t.getDiagnosis())).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph("Doctor").setFont(bold)).setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph(t.getDoctorName())).setBorder(Border.NO_BORDER));

        doc.add(table);
        doc.add(new Paragraph(""));

        // Verification
        doc.add(new Paragraph("Verified on Ethereum Blockchain")
                .setFont(bold)
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GREEN));

        doc.add(new Paragraph(""));

        // QR Code
        String url = "https://sepolia.etherscan.io/tx/" + t.getBlockchainTx();
        byte[] qrBytes = QRCodeGenerator.generate(url, 300, 300);
        System.out.println("QR Code generated. Bytes: " + qrBytes.length);

        if (qrBytes != null && qrBytes.length > 500) {
            Image qr = new Image(ImageDataFactory.create(qrBytes, true));
            qr.setWidth(180);
            qr.setHeight(180);
            qr.setHorizontalAlignment(HorizontalAlignment.CENTER);
            doc.add(qr);

            doc.add(new Paragraph("Scan to verify on Etherscan")
                    .setFont(regular)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER));
        } else {
            doc.add(new Paragraph("Verification Link: " + url)
                    .setFont(regular)
                    .setFontSize(8)
                    .setTextAlignment(TextAlignment.CENTER));
        }

        doc.add(new Paragraph(""));

        // Footer
        doc.add(new Paragraph("MediClaim Global Pvt Ltd | support@mediclaim.global | +91 98765 43210")
                .setFont(regular)
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY));

        doc.close();
        return baos.toByteArray();
    }
}
