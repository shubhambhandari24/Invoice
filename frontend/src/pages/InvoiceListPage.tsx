import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { invoiceApi } from '../services/api';
import type { Invoice } from '../types/invoice';

export default function InvoiceListPage() {
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  useEffect(() => {
    let cancelled = false;

    const loadInvoices = async () => {
      try {
        const response = await invoiceApi.getAllInvoices();
        if (cancelled) return;
        if (response.success) {
          // Sort by created date (newest first)
          const sorted = [...response.data].sort(
            (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
          );
          setInvoices(sorted);
        } else {
          setError(response.message);
        }
      } catch (err: any) {
        if (!cancelled) {
          setError(err.response?.data?.message || 'Failed to load invoices');
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    void loadInvoices();

    return () => {
      cancelled = true;
    };
  }, []);

  const getStatusColor = (status: string) => {
    if (status === 'SAFE_TO_APPROVE') return 'bg-green-100 text-green-800';
    if (status === 'NEEDS_REVIEW') return 'bg-yellow-100 text-yellow-800';
    return 'bg-gray-100 text-gray-800';
  };

  const getApprovalStatusColor = (status: string) => {
    if (status === 'APPROVED') return 'bg-green-100 text-green-800';
    if (status === 'FLAGGED') return 'bg-red-100 text-red-800';
    return 'bg-blue-100 text-blue-800';
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Loading invoices...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8 flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">All Invoices</h1>
            <p className="mt-2 text-gray-600">
              {invoices.length} invoice{invoices.length !== 1 ? 's' : ''} total
            </p>
          </div>
          <button
            onClick={() => navigate('/')}
            className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded-md font-medium"
          >
            + Upload New Invoice
          </button>
        </div>

        {/* Error */}
        {error && (
          <div className="mb-6 bg-red-50 border border-red-200 rounded-md p-4">
            <p className="text-sm text-red-800">{error}</p>
          </div>
        )}

        {/* Invoice List */}
        {invoices.length === 0 ? (
          <div className="bg-white rounded-lg shadow p-12 text-center">
            <svg
              className="mx-auto h-16 w-16 text-gray-400 mb-4"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
              />
            </svg>
            <h3 className="text-lg font-medium text-gray-900 mb-2">No invoices yet</h3>
            <p className="text-gray-600 mb-4">Get started by uploading your first invoice</p>
            <button
              onClick={() => navigate('/')}
              className="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700"
            >
              Upload Invoice
            </button>
          </div>
        ) : (
          <div className="bg-white shadow overflow-hidden sm:rounded-md">
            <ul className="divide-y divide-gray-200">
              {invoices.map((invoice) => (
                <li
                  key={invoice.id}
                  onClick={() => navigate(`/review/${invoice.id}`)}
                  className="hover:bg-gray-50 cursor-pointer transition-colors"
                >
                  <div className="px-6 py-5">
                    <div className="flex items-center justify-between">
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center space-x-3 mb-2">
                          <p className="text-lg font-semibold text-gray-900 truncate">
                            {invoice.vendorName || 'Unknown Vendor'}
                          </p>
                          <span className={`px-3 py-1 rounded-full text-xs font-medium ${getStatusColor(invoice.validationStatus)}`}>
                            {invoice.validationStatus === 'SAFE_TO_APPROVE' ? '✓ Safe' : '⚠ Review'}
                          </span>
                          <span className={`px-3 py-1 rounded-full text-xs font-medium ${getApprovalStatusColor(invoice.approvalStatus)}`}>
                            {invoice.approvalStatus}
                          </span>
                        </div>
                        <div className="flex items-center space-x-4 text-sm text-gray-500">
                          <span>Invoice #: {invoice.invoiceNumber || 'N/A'}</span>
                          <span>•</span>
                          <span>{invoice.originalFilename}</span>
                          <span>•</span>
                          <span>{new Date(invoice.createdAt).toLocaleDateString()}</span>
                        </div>
                      </div>
                      <div className="flex items-center space-x-6">
                        <div className="text-right">
                          <p className="text-2xl font-bold text-gray-900">
                            ${invoice.totalAmount?.toFixed(2) || '0.00'}
                          </p>
                          <p className="text-sm text-gray-500">{invoice.currency || 'USD'}</p>
                        </div>
                        <svg
                          className="h-6 w-6 text-gray-400"
                          fill="none"
                          viewBox="0 0 24 24"
                          stroke="currentColor"
                        >
                          <path
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            strokeWidth={2}
                            d="M9 5l7 7-7 7"
                          />
                        </svg>
                      </div>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          </div>
        )}
      </div>
    </div>
  );
}
