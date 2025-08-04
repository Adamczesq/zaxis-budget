package pl.adamczesq.ocrbudget.service;

import com.azure.ai.documentintelligence.DocumentIntelligenceClient;
import com.azure.ai.documentintelligence.DocumentIntelligenceClientBuilder;
import com.azure.ai.documentintelligence.models.AddressValue;
import com.azure.ai.documentintelligence.models.AnalyzeDocumentOptions;
import com.azure.ai.documentintelligence.models.AnalyzeOperationDetails;
import com.azure.ai.documentintelligence.models.AnalyzeResult;
import com.azure.ai.documentintelligence.models.AnalyzedDocument;
import com.azure.ai.documentintelligence.models.DocumentField;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.util.polling.SyncPoller;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.adamczesq.ocrbudget.model.Invoice;
import pl.adamczesq.ocrbudget.model.InvoiceItem;
import pl.adamczesq.ocrbudget.model.InvoiceSummary;

@Service
public class OcrService {
    private final DocumentIntelligenceClient client;

    public OcrService(@Value("${azure.document-intelligence.endpoint}") String endpoint, @Value("${azure.document-intelligence.key1}") String key) {
        this.client = (new DocumentIntelligenceClientBuilder()).credential(new AzureKeyCredential(key)).endpoint(endpoint).buildClient();
    }

    public Invoice processInvoice(MultipartFile multipartFile, Invoice invoice) throws IOException {
        Path tempFile = Files.createTempFile(null, multipartFile.getOriginalFilename());
        multipartFile.transferTo(tempFile.toFile());
        SyncPoller<AnalyzeOperationDetails, AnalyzeResult> poller =
                client.beginAnalyzeDocument("prebuilt-invoice", new AnalyzeDocumentOptions(Files.readAllBytes(tempFile)));
        AnalyzeResult analyzeResult = poller.getFinalResult();
        return analyzeResult != null && analyzeResult.getDocuments() != null && !analyzeResult.getDocuments().isEmpty() ?
                mapToInvoice(analyzeResult.getDocuments().getFirst(), invoice) : null;
    }

    private Invoice mapToInvoice(AnalyzedDocument document, Invoice invoice) {
        Map<String, DocumentField> fields = document.getFields();
        invoice.setInvoiceNumber(getFieldValueAsString(fields, "InvoiceId"));
        invoice.setIssueDate(getFieldValueAsDate(fields, "InvoiceDate"));
        invoice.setDueDate(getFieldValueAsDate(fields, "DueDate"));
        invoice.setSaleDate(getFieldValueAsDate(fields, "BillingDate"));
        invoice.setTotalGross(getFieldValueAsDouble(fields, "InvoiceTotal"));
        invoice.setTotalNet(getFieldValueAsDouble(fields, "SubTotal"));
        invoice.setTotalTax(getFieldValueAsDouble(fields, "TotalTax"));
        invoice.setFormOfPayment(getFieldValueAsString(fields, "PaymentDetails"));
        AddressValue sellerAddress = getFieldValueAsAddress(fields, "VendorAddress");
        invoice.setSellerName(getFieldValueAsString(fields, "VendorName"));
        invoice.setSellerTaxId(getFieldValueAsString(fields, "VendorTaxId"));
        if (sellerAddress != null) {
            invoice.setSellerAddress1(sellerAddress.getStreetAddress());
            invoice.setSellerCity(sellerAddress.getCity());
            invoice.setSellerPostcode(sellerAddress.getPostalCode());
            invoice.setSellerCountry(sellerAddress.getCountryRegion());
        }

        AddressValue buyerAddress = getFieldValueAsAddress(fields, "CustomerAddress");
        invoice.setBuyerName(getFieldValueAsString(fields, "CustomerName"));
        invoice.setBuyerTaxId(getFieldValueAsString(fields, "VendorTaxId"));
        if (buyerAddress != null) {
            invoice.setBuyerAddress1(buyerAddress.getStreetAddress());
            invoice.setBuyerCity(buyerAddress.getCity());
            invoice.setBuyerPostcode(buyerAddress.getPostalCode());
            invoice.setBuyerCountry(buyerAddress.getCountryRegion());
        }

        this.setItems(fields, invoice);
        this.setSummary(invoice.getItems(), invoice);
        return invoice;
    }

    private String getFieldValueAsString(Map<String, DocumentField> fields, String fieldName) {
        DocumentField field = fields.get(fieldName);
        return field != null ? field.getContent() : null;
    }

    private LocalDate getFieldValueAsDate(Map<String, DocumentField> fields, String fieldName) {
        DocumentField field = fields.get(fieldName);
        return field != null ? field.getValueDate() : null;
    }

    private Double getFieldValueAsDouble(Map<String, DocumentField> fields, String fieldName) {
        DocumentField field = fields.get(fieldName);
        return field != null ? Double.parseDouble(field.getContent().replaceAll("[^\\d.,-]", "").replace(",", ".")) : null;
    }

    private AddressValue getFieldValueAsAddress(Map<String, DocumentField> fields, String fieldName) {
        DocumentField field = fields.get(fieldName);
        return field != null ? field.getValueAddress() : null;
    }

    private void setItems(Map<String, DocumentField> fields, Invoice invoice) {
        List<DocumentField> items = fields.get("Items").getValueList();

        for (DocumentField documentField : items) {
            InvoiceItem invoiceItem = new InvoiceItem();
            invoiceItem.setQty(getFieldValueAsString(documentField.getValueMap(), "Quantity"));
            invoiceItem.setPrice(getFieldValueAsDouble(documentField.getValueMap(), "UnitPrice"));
            invoiceItem.setUnit(getFieldValueAsString(documentField.getValueMap(), "Unit"));
            invoiceItem.setTaxAmount(getFieldValueAsDouble(documentField.getValueMap(), "Tax"));
            invoiceItem.setTotal(getFieldValueAsDouble(documentField.getValueMap(), "Amount"));
            invoiceItem.setTotalNet(getFieldValueAsDouble(documentField.getValueMap(), "UnitPrice"));
            invoiceItem.setTaxLabel(getFieldValueAsString(documentField.getValueMap(), "TaxRate"));
            invoiceItem.setItemIndex(getFieldValueAsString(documentField.getValueMap(), "ProductCode"));
            invoiceItem.setDescription(getFieldValueAsString(documentField.getValueMap(), "Description"));
            invoice.addItem(invoiceItem);
        }

    }

    private void setSummary(Set<InvoiceItem> invoiceItems, Invoice invoice) {
        Map<String, InvoiceSummary> summariesMap = new HashMap();

        for (InvoiceItem invoiceItem : invoiceItems) {
            String vatRate = invoiceItem.getTaxLabel();
            InvoiceSummary summary = summariesMap.computeIfAbsent(vatRate, (key) -> {
                InvoiceSummary newSummary = new InvoiceSummary();
                newSummary.setVatRate(key);
                return newSummary;
            });
            summary.setNetValue(Math.round((summary.getNetValue() + invoiceItem.getNetValue()) * 100.0) / 100.0);
            summary.setGrossValue(Math.round((summary.getGrossValue() + invoiceItem.getTotal()) * 100.0) / 100.0);
            summary.setVatValue(Math.round((summary.getVatValue() + invoiceItem.getTaxAmount()) * 100.0) / 100.0);
        }
        summariesMap.values().forEach(invoice::addSummary);
    }
}