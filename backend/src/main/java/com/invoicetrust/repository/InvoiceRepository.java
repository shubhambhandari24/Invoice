package com.invoicetrust.repository;

import com.invoicetrust.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    
    // Find invoices by validation status
    List<Invoice> findByValidationStatus(String validationStatus);
    
    // Find invoices by approval status
    List<Invoice> findByApprovalStatus(String approvalStatus);
    
    // Find by vendor name and invoice number (for duplicate checking)
    List<Invoice> findByVendorNameAndInvoiceNumber(String vendorName, String invoiceNumber);
}
