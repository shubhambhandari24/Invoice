package com.invoicetrust.repository;

import com.invoicetrust.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    
    // Find invoices by validation status
    List<Invoice> findByValidationStatus(String validationStatus);
    
    // Find invoices by approval status
    List<Invoice> findByApprovalStatus(String approvalStatus);
    
    // Find by vendor name and invoice number (for exact duplicate checking)
    List<Invoice> findByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(String vendorName, String invoiceNumber);

    // Find by vendor name, total amount, and date (for possible duplicate checking)
    List<Invoice> findByVendorNameIgnoreCaseAndTotalAmountAndInvoiceDate(
            String vendorName, BigDecimal totalAmount, LocalDate invoiceDate);
}
