package pl.adamczesq.ocrbudget.controller;

import java.io.IOException;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pl.adamczesq.ocrbudget.model.Invoice;
import pl.adamczesq.ocrbudget.service.InvoiceService;

@RestController
@RequestMapping({"/api/receipts"})
public class InvoiceController {
    private final InvoiceService invoiceService;

    public InvoiceController(final InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping({"/invoicesByCreator/{creatorName}"})
    public List<Invoice> getByCreatorName(@PathVariable String creatorName) {
        return invoiceService.getInvoicesByOwner(creatorName);
    }

    @GetMapping({"/allInvoices"})
    public List<Invoice> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }

    @PostMapping(value = {"/upload"}, consumes = {"multipart/form-data"})
    public void uploadReceipt(@RequestParam("file") MultipartFile file, @RequestParam("username") String username) throws IOException {
        invoiceService.uploadFiles3(file, username);
    }

    @PostMapping({"/ocr"})
    public void ocrDocument(@RequestBody String fileUrl) throws IOException {
        invoiceService.ocrDocument(fileUrl);
    }

    @GetMapping({"/downloadImage/{invoiceId}"})
    public ResponseEntity<Resource> downloadImage(@PathVariable String invoiceId) throws IOException {
        byte[] imageData = invoiceService.downloadFile(invoiceId).getBytes();
        ByteArrayResource resource = new ByteArrayResource(imageData);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=invoice-" + invoiceId + ".jpg");
        headers.add("Content-Type", "image/jpeg");
        return ResponseEntity.ok().headers(headers).contentLength(imageData.length).body(resource);
    }

    @DeleteMapping({"/deleteFile/{invoiceId}"})
    public void deleteFile(@PathVariable String invoiceId) throws IOException {
        invoiceService.removeFile(invoiceId);
    }
}