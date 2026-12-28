package com.project.inventory_management.service;

import com.project.inventory_management.entity.Inventory;
import com.project.inventory_management.repository.InventoryRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {

    private final InventoryRepository inventoryRepository;

    public PdfService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public byte[] generateInventoryPdf(Long userId) {
        List<Inventory> inventories = inventoryRepository.findAll(userId);
        PDDocument document = new PDDocument();
        try {
            PDPage page = new PDPage();
            document.addPage(page);
            PDPageContentStream stream = new PDPageContentStream(document, page);
            try {
                drawReport(document, stream, inventories);
            } finally {
                stream.close();
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            try { document.close(); } catch (Exception ignored) {}
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private void drawReport(PDDocument document, PDPageContentStream stream, List<Inventory> inventories) throws Exception {
        float margin = 50;
        float y = 750;
        float x = margin;
        String[] headers = {"ID", "Name", "Category", "Qty", "Unit Price", "Total Price", "Created At"};
        float[] colWidths = {30f, 110f, 90f, 40f, 70f, 70f, 110f};
        float totalWidth = 0;
        for (float w : colWidths) totalWidth += w;

        stream.setFont(PDType1Font.HELVETICA_BOLD, 18);
        stream.beginText();
        stream.newLineAtOffset(x, y);
        stream.showText("Inventory Report");
        stream.endText();

        y -= 30;
        stream.setFont(PDType1Font.HELVETICA, 10);
        stream.beginText();
        stream.newLineAtOffset(x, y);
        stream.showText("Generated on: " + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        stream.endText();

        y -= 40;
        drawHeader(stream, x, y, headers, colWidths);
        y -= 15;
        drawLine(stream, x, y, totalWidth);
        y -= 15;

        stream.setFont(PDType1Font.HELVETICA, 9);
        for (Inventory inv : inventories) {
            if (y < 60) {
                stream = newPage(document, stream);
                y = 750;
                drawHeader(stream, x, y, headers, colWidths);
                y -= 15;
                drawLine(stream, x, y, totalWidth);
                y -= 15;
            }
            float tx = x;
            String[] values = {
                String.valueOf(inv.getId()),
                inv.getName(),
                inv.getCategory(),
                String.valueOf(inv.getQuantity()),
                inv.getUnitPrice() != null ? inv.getUnitPrice().toString() : "0",
                inv.getTotalPrice() != null ? inv.getTotalPrice().toString() : "0",
                inv.getCreatedAt() != null ? inv.getCreatedAt().toString() : ""
            };
            for (int i = 0; i < values.length; i++) {
                stream.beginText();
                stream.newLineAtOffset(tx, y);
                stream.showText(values[i]);
                stream.endText();
                tx += colWidths[i];
            }
            y -= 14;
        }
    }

    private PDPageContentStream newPage(PDDocument document, PDPageContentStream oldStream) throws Exception {
        oldStream.close();
        PDPage newPage = new PDPage();
        document.addPage(newPage);
        return new PDPageContentStream(document, newPage);
    }

    private void drawHeader(PDPageContentStream stream, float x, float y, String[] headers, float[] colWidths) throws Exception {
        stream.setFont(PDType1Font.HELVETICA_BOLD, 9);
        float tx = x;
        for (int i = 0; i < headers.length; i++) {
            stream.beginText();
            stream.newLineAtOffset(tx, y);
            stream.showText(headers[i]);
            stream.endText();
            tx += colWidths[i];
        }
    }

    private void drawLine(PDPageContentStream stream, float x, float y, float width) throws Exception {
        stream.moveTo(x, y);
        stream.lineTo(x + width, y);
        stream.stroke();
    }
}
