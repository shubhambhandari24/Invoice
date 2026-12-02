import axios from 'axios';
import type { Invoice, ApiResponse } from '../types/invoice';

// Create axios instance with base URL
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Re-export types
export type { Invoice, ApiResponse };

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
