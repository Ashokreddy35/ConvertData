package PdfTranslation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

@Service
public class PdfTranslateService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public byte[] translatePdfToTeluguAndGeneratePdf(MultipartFile file) throws IOException {
        String extractedText = extractTextFromPdf(file);
        String teluguText = callLibreTranslateApi(extractedText);
        return createTeluguPdf(teluguText);
    }

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String callLibreTranslateApi(String text) throws IOException {
        String apiUrl = "https://libretranslate.com/translate";

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(apiUrl);
            post.setHeader("Content-Type", "application/json");

            String json = objectMapper.createObjectNode()
                    .put("q", text)
                    .put("source", "en")
                    .put("target", "te")
                    .put("format", "text")
                    // .put("api_key", "YOUR_API_KEY")
                    .toString();

            post.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));

            return client.execute(post, response -> {
                String rawResponse = new String(response.getEntity().getContent().readAllBytes());
                JsonNode jsonResponse = objectMapper.readTree(rawResponse);
                if (jsonResponse.has("translatedText")) {
                    return jsonResponse.get("translatedText").asText();
                } else {
                    throw new IOException("Unexpected API response: " + rawResponse);
                }
            });
        }
    }

    private byte[] createTeluguPdf(String teluguText) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (InputStream fontStream = getClass().getResourceAsStream("/fonts/NotoSansTelugu-Regular.ttf")) {
                PDType0Font teluguFont = PDType0Font.load(document, fontStream);

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.setFont(teluguFont, 14);
                    contentStream.beginText();
                    contentStream.setLeading(16f);
                    contentStream.newLineAtOffset(50, 700);

                    for (String line : teluguText.split("\n")) {
                        contentStream.showText(line);
                        contentStream.newLine();
                    }

                    contentStream.endText();
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }
}
