import axios from 'axios';

// Create axios instance with base URL
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Invoice types
export interface Invoice {
  id: number;
  originalFilename: string;
  fileType: string;
  vendorName: string | null;
  invoiceNumber: string | null;
  invoiceDate: string | null;
  dueDate: string | null;
  subtotal: number | null;
  taxAmount: number | null;
  totalAmount: number | null;
  currency: string | null;
  lineItemsJson: string | null;
  validationStatus: string;
  validationMessages: string | null;
  approvalStatus: string;
  reviewedBy: string | null;
  reviewNotes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

// API functions
export const invoiceApi = {
  // Upload invoice
  uploadInvoice: async (file: File): Promise<ApiResponse<Invoice>> => {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await api.post<ApiResponse<Invoice>>('/invoices/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  // Get all invoices
  getAllInvoices: async (): Promise<ApiResponse<Invoice[]>> => {
    const response = await api.get<ApiResponse<Invoice[]>>('/invoices');
    return response.data;
  },

  // Get invoice by ID
  getInvoiceById: async (id: number): Promise<ApiResponse<Invoice>> => {
    const response = await api.get<ApiResponse<Invoice>>(`/invoices/${id}`);
    return response.data;
  },

  // Update invoice
  updateInvoice: async (id: number, updates: Partial<Invoice>): Promise<ApiResponse<Invoice>> => {
    const response = await api.put<ApiResponse<Invoice>>(`/invoices/${id}`, updates);
    return response.data;
  },

  // Approve invoice
  approveInvoice: async (id: number, reviewedBy: string): Promise<ApiResponse<Invoice>> => {
    const response = await api.post<ApiResponse<Invoice>>(`/invoices/${id}/approve`, { reviewedBy });
    return response.data;
  },

  // Flag invoice
  flagInvoice: async (id: number, reviewedBy: string, notes: string): Promise<ApiResponse<Invoice>> => {
    const response = await api.post<ApiResponse<Invoice>>(`/invoices/${id}/flag`, { reviewedBy, notes });
    return response.data;
  },

  // Health check
  healthCheck: async (): Promise<ApiResponse<string>> => {
    const response = await api.get<ApiResponse<string>>('/invoices/health');
    return response.data;
  },
};

export default api;
