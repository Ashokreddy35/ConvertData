package PdfTranslation.controller;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import PdfTranslation.service.PdfTranslateService;

@RestController
@RequestMapping("/translate")
public class PdfTranslateController {

    private final PdfTranslateService pdfTranslateService;

    public PdfTranslateController(PdfTranslateService pdfTranslateService) {
        this.pdfTranslateService = pdfTranslateService;
    }

    @PostMapping("/pdf-to-telugu")
    public ResponseEntity<byte[]> translatePdf(@RequestParam("file") MultipartFile file) throws IOException {
        byte[] pdfBytes = pdfTranslateService.translatePdfToTeluguAndGeneratePdf(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=translated-telugu.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
