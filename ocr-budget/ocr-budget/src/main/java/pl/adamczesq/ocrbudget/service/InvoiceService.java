package pl.adamczesq.ocrbudget.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.adamczesq.ocrbudget.model.Invoice;
import pl.adamczesq.ocrbudget.repository.InvoiceRepository;


@Service
public class InvoiceService {
    private final StorageService storageService;
    private final OcrService ocrService;
    private final InvoiceRepository invoiceRepository;

    public InvoiceService(final StorageService storageService, final OcrService ocrService, InvoiceRepository invoiceRepository) {
        this.storageService = storageService;
        this.ocrService = ocrService;
        this.invoiceRepository = invoiceRepository;
    }

    public void uploadFiles3(MultipartFile file, String username) throws IOException {
        Invoice invoice = new Invoice();
        invoice.setCreatorName(username);
        storageService.uploadFile(file, invoice);
        invoiceRepository.save(invoice);
    }

    @Transactional
    public void ocrDocument(String invoiceId) throws IOException {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElse(null);
        if (invoice != null) {
            String fileKey = invoice.getFileKey();
            invoiceRepository.save(ocrService.processInvoice(storageService.downloadFile(fileKey), invoice));
        }

    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public List<Invoice> getInvoicesByOwner(String owner) {
        return invoiceRepository.findByCreatorName(owner);
    }

    public MultipartFile downloadFile(String invoiceId) throws IOException {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElse(null);
        return invoice != null ? storageService.downloadFile(invoice.getFileKey()) : null;
    }

    public void removeFile(String invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElse(null);
        if (invoice != null) {
            this.storageService.deleteFile(invoice.getFileKey());
            this.storageService.deleteFile(invoice.getImageKey());
            this.invoiceRepository.delete(invoice);
        }

    }
}