import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { invoiceApi } from '../services/api';
import type { Invoice } from '../types/invoice';

export default function ReviewPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  
  const [invoice, setInvoice] = useState<Invoice | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [approving, setApproving] = useState(false);
  const [flagging, setFlagging] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [showFlagForm, setShowFlagForm] = useState(false);
  const [flagNotes, setFlagNotes] = useState('');
  const [actionMessage, setActionMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const [editForm, setEditForm] = useState({
    vendorName: '',
    invoiceNumber: '',
    currency: 'USD',
    invoiceDate: '',
    dueDate: '',
    subtotal: '',
    taxAmount: '',
    totalAmount: '',
  });

  useEffect(() => {
    if (!id) return;
    let cancelled = false;
    const invoiceId = parseInt(id, 10);

    const loadInvoice = async () => {
      try {
        const response = await invoiceApi.getInvoiceById(invoiceId);
        if (cancelled) return;
        if (response.success) {
          setInvoice(response.data);
        } else {
          setError(response.message);
        }
      } catch (err: any) {
        if (!cancelled) {
          setError(err.response?.data?.message || 'Failed to load invoice');
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    void loadInvoice();

    return () => {
      cancelled = true;
    };
  }, [id]);

  const startEditing = () => {
    if (!invoice) return;
    setEditForm({
      vendorName: invoice.vendorName || '',
      invoiceNumber: invoice.invoiceNumber || '',
      currency: invoice.currency || 'USD',
      invoiceDate: invoice.invoiceDate || '',
      dueDate: invoice.dueDate || '',
      subtotal: invoice.subtotal !== null && invoice.subtotal !== undefined ? String(invoice.subtotal) : '',
      taxAmount: invoice.taxAmount !== null && invoice.taxAmount !== undefined ? String(invoice.taxAmount) : '',
      totalAmount: invoice.totalAmount !== null && invoice.totalAmount !== undefined ? String(invoice.totalAmount) : '',
    });
    setActionMessage(null);
    setIsEditing(true);
  };

  const handleSaveEdits = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!invoice) return;

    setSaving(true);
    setActionMessage(null);
    try {
      const payload: Partial<Invoice> = {
        vendorName: editForm.vendorName.trim(),
        invoiceNumber: editForm.invoiceNumber.trim(),
        currency: editForm.currency.trim() || 'USD',
        invoiceDate: editForm.invoiceDate ? editForm.invoiceDate : null,
        dueDate: editForm.dueDate ? editForm.dueDate : null,
        subtotal: editForm.subtotal !== '' ? Number(editForm.subtotal) : null,
        taxAmount: editForm.taxAmount !== '' ? Number(editForm.taxAmount) : null,
        totalAmount: editForm.totalAmount !== '' ? Number(editForm.totalAmount) : null,
      };
      const response = await invoiceApi.updateInvoice(invoice.id, payload);
      if (response.success) {
        setInvoice(response.data);
        setIsEditing(false);
        setActionMessage({
          type: 'success',
          text:
            response.data.validationStatus === 'SAFE_TO_APPROVE'
              ? 'Changes saved and re-validated — invoice is now Safe to Approve.'
              : 'Changes saved and re-validated. Please check remaining validation issues.',
        });
      }
    } catch (err: any) {
      setActionMessage({
        type: 'error',
        text: err.response?.data?.message || 'Failed to save corrections',
      });
    } finally {
      setSaving(false);
    }
  };

  const handleApprove = async () => {
    if (!invoice) return;
    
    setApproving(true);
    setActionMessage(null);
    try {
      const response = await invoiceApi.approveInvoice(invoice.id, 'Accounts Clerk');
      if (response.success) {
        setInvoice(response.data);
        setActionMessage({ type: 'success', text: 'Invoice approved successfully!' });
      }
    } catch (err: any) {
      setActionMessage({
        type: 'error',
        text: err.response?.data?.message || 'Failed to approve invoice',
      });
    } finally {
      setApproving(false);
    }
  };

  const handleFlag = async () => {
    if (!invoice) return;
    
    setFlagging(true);
    setActionMessage(null);
    try {
      const response = await invoiceApi.flagInvoice(invoice.id, 'Accounts Clerk', flagNotes.trim());
      if (response.success) {
        setInvoice(response.data);
        setShowFlagForm(false);
        setFlagNotes('');
        setActionMessage({ type: 'success', text: 'Invoice flagged for review.' });
      }
    } catch (err: any) {
      setActionMessage({
        type: 'error',
        text: err.response?.data?.message || 'Failed to flag invoice',
      });
    } finally {
      setFlagging(false);
    }
  };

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

  const parseValidationMessages = (messages: string | null): string[] => {
    if (!messages) return [];
    try {
      return JSON.parse(messages);
    } catch {
      return [];
    }
  };

  const parseLineItems = (lineItemsJson: string | null) => {
    if (!lineItemsJson) return [];
    try {
      return JSON.parse(lineItemsJson);
    } catch {
      return [];
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Loading invoice...</p>
        </div>
      </div>
    );
  }

  if (error || !invoice) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 mb-4">{error || 'Invoice not found'}</p>
          <button
            onClick={() => navigate('/invoices')}
            className="text-blue-600 hover:text-blue-800"
          >
            ← Back to Invoices
          </button>
        </div>
      </div>
    );
  }

  const validationMessages = parseValidationMessages(invoice.validationMessages);
  const lineItems = parseLineItems(invoice.lineItemsJson);

  return (
    <div className="min-h-screen bg-gray-50 py-8 px-4 sm:px-6 lg:px-8">
      <div className="max-w-6xl mx-auto">
        {/* Header */}
        <div className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <button
              onClick={() => navigate('/invoices')}
              className="text-blue-600 hover:text-blue-800 mb-2 inline-flex items-center"
            >
              ← Back to Invoices
            </button>
            <h1 className="text-3xl font-bold text-gray-900">Invoice Review</h1>
          </div>
          {!isEditing && (
            <button
              onClick={startEditing}
              className="px-4 py-2 rounded-md border border-gray-300 bg-white text-gray-700 hover:bg-gray-50 font-medium shadow-sm self-start sm:self-auto"
            >
              ✎ Edit Extracted Fields
            </button>
          )}
        </div>

        {/* Action Feedback Banner */}
        {actionMessage && (
          <div
            className={`mb-6 rounded-lg p-4 border ${
              actionMessage.type === 'success'
                ? 'bg-green-50 border-green-200 text-green-800'
                : 'bg-red-50 border-red-200 text-red-800'
            }`}
          >
            <p className="text-sm font-medium">{actionMessage.text}</p>
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Left Column: Invoice Details */}
          <div className="space-y-6">
            {/* File Info */}
            <div className="bg-white rounded-lg shadow p-6">
              <h2 className="text-xl font-semibold mb-4">File Information</h2>
              <div className="space-y-2">
                <p className="text-sm"><span className="font-medium">Filename:</span> {invoice.originalFilename}</p>
                <p className="text-sm"><span className="font-medium">File Type:</span> {invoice.fileType}</p>
                <p className="text-sm"><span className="font-medium">Uploaded:</span> {new Date(invoice.createdAt).toLocaleString()}</p>
              </div>
            </div>

            {/* Status */}
            <div className="bg-white rounded-lg shadow p-6">
              <h2 className="text-xl font-semibold mb-4">Status</h2>
              <div className="space-y-3">
                <div>
                  <span className="text-sm font-medium text-gray-600">Validation Status:</span>
                  <span className={`ml-2 px-3 py-1 rounded-full text-sm font-medium ${getStatusColor(invoice.validationStatus)}`}>
                    {invoice.validationStatus === 'SAFE_TO_APPROVE' ? '✓ Safe to Approve' : '⚠ Needs Review'}
                  </span>
                </div>
                <div>
                  <span className="text-sm font-medium text-gray-600">Approval Status:</span>
                  <span className={`ml-2 px-3 py-1 rounded-full text-sm font-medium ${getApprovalStatusColor(invoice.approvalStatus)}`}>
                    {invoice.approvalStatus}
                  </span>
                </div>
                {invoice.reviewedBy && (
                  <p className="text-sm text-gray-600">
                    <span className="font-medium">Reviewed by:</span> {invoice.reviewedBy}
                  </p>
                )}
                {invoice.reviewNotes && (
                  <p className="text-sm text-gray-600">
                    <span className="font-medium">Review notes:</span> {invoice.reviewNotes}
                  </p>
                )}
              </div>
            </div>

            {/* Validation Messages */}
            {validationMessages.length > 0 && (
              <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-6">
                <h2 className="text-xl font-semibold mb-4 text-yellow-800">Validation Issues</h2>
                <ul className="space-y-2">
                  {validationMessages.map((msg, idx) => (
                    <li key={idx} className="text-sm text-yellow-800 flex items-start">
                      <span className="mr-2">⚠</span>
                      <span>{msg}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}

            {/* Extracted Data */}
            <div className="bg-white rounded-lg shadow p-6">
              <div className="flex items-center justify-between mb-4">
                <h2 className="text-xl font-semibold">Extracted Invoice Data</h2>
                {isEditing && (
                  <span className="text-xs font-medium px-2.5 py-1 rounded bg-blue-50 text-blue-700">
                    Editing Mode
                  </span>
                )}
              </div>
              {isEditing ? (
                <form id="edit-invoice-form" onSubmit={handleSaveEdits} className="space-y-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700">Vendor Name</label>
                    <input
                      type="text"
                      value={editForm.vendorName}
                      onChange={(e) => setEditForm({ ...editForm, vendorName: e.target.value })}
                      className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Invoice Number</label>
                      <input
                        type="text"
                        value={editForm.invoiceNumber}
                        onChange={(e) => setEditForm({ ...editForm, invoiceNumber: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Currency</label>
                      <input
                        type="text"
                        value={editForm.currency}
                        onChange={(e) => setEditForm({ ...editForm, currency: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Invoice Date</label>
                      <input
                        type="date"
                        value={editForm.invoiceDate}
                        onChange={(e) => setEditForm({ ...editForm, invoiceDate: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Due Date</label>
                      <input
                        type="date"
                        value={editForm.dueDate}
                        onChange={(e) => setEditForm({ ...editForm, dueDate: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-3 gap-3 pt-2 border-t border-gray-100">
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Subtotal</label>
                      <input
                        type="number"
                        step="0.01"
                        value={editForm.subtotal}
                        onChange={(e) => setEditForm({ ...editForm, subtotal: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Tax</label>
                      <input
                        type="number"
                        step="0.01"
                        value={editForm.taxAmount}
                        onChange={(e) => setEditForm({ ...editForm, taxAmount: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700">Total</label>
                      <input
                        type="number"
                        step="0.01"
                        value={editForm.totalAmount}
                        onChange={(e) => setEditForm({ ...editForm, totalAmount: e.target.value })}
                        className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
                      />
                    </div>
                  </div>
                  <div className="flex space-x-3 pt-2">
                    <button
                      type="submit"
                      disabled={saving}
                      className="flex-1 py-2.5 px-4 rounded-md font-medium text-white bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400"
                    >
                      {saving ? 'Saving & Re-validating...' : 'Save & Re-validate'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setIsEditing(false)}
                      className="py-2.5 px-4 rounded-md font-medium border border-gray-300 text-gray-700 bg-white hover:bg-gray-50"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              ) : (
                <div className="space-y-3">
                  <div>
                    <label className="block text-sm font-medium text-gray-600">Vendor Name</label>
                    <p className="mt-1 text-lg">{invoice.vendorName || 'Not extracted'}</p>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-600">Invoice Number</label>
                      <p className="mt-1">{invoice.invoiceNumber || 'Not extracted'}</p>
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-600">Currency</label>
                      <p className="mt-1">{invoice.currency || 'USD'}</p>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-600">Invoice Date</label>
                      <p className="mt-1">{invoice.invoiceDate || 'Not extracted'}</p>
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-600">Due Date</label>
                      <p className="mt-1">{invoice.dueDate || 'Not extracted'}</p>
                    </div>
                  </div>
                </div>
              )}
            </div>
          </div>

          {/* Right Column: Financial Details */}
          <div className="space-y-6">
            {/* Line Items */}
            {lineItems.length > 0 && (
              <div className="bg-white rounded-lg shadow p-6">
                <h2 className="text-xl font-semibold mb-4">Line Items</h2>
                <div className="overflow-x-auto">
                  <table className="min-w-full divide-y divide-gray-200">
                    <thead className="bg-gray-50">
                      <tr>
                        <th className="px-3 py-2 text-left text-xs font-medium text-gray-500 uppercase">Description</th>
                        <th className="px-3 py-2 text-right text-xs font-medium text-gray-500 uppercase">Qty</th>
                        <th className="px-3 py-2 text-right text-xs font-medium text-gray-500 uppercase">Price</th>
                        <th className="px-3 py-2 text-right text-xs font-medium text-gray-500 uppercase">Amount</th>
                      </tr>
                    </thead>
                    <tbody className="bg-white divide-y divide-gray-200">
                      {lineItems.map((item: any, idx: number) => (
                        <tr key={idx}>
                          <td className="px-3 py-2 text-sm">{item.description}</td>
                          <td className="px-3 py-2 text-sm text-right">{item.quantity}</td>
                          <td className="px-3 py-2 text-sm text-right">${Number(item.unitPrice ?? 0).toFixed(2)}</td>
                          <td className="px-3 py-2 text-sm text-right">${Number(item.amount ?? 0).toFixed(2)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {/* Financial Summary */}
            <div className="bg-white rounded-lg shadow p-6">
              <h2 className="text-xl font-semibold mb-4">Financial Summary</h2>
              <div className="space-y-3">
                <div className="flex justify-between">
                  <span className="text-gray-600">Subtotal:</span>
                  <span className="font-medium">${invoice.subtotal?.toFixed(2) || '0.00'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-600">Tax:</span>
                  <span className="font-medium">${invoice.taxAmount?.toFixed(2) || '0.00'}</span>
                </div>
                <div className="flex justify-between pt-3 border-t-2 border-gray-200">
                  <span className="text-lg font-semibold">Total:</span>
                  <span className="text-lg font-bold text-green-600">
                    ${invoice.totalAmount?.toFixed(2) || '0.00'}
                  </span>
                </div>
              </div>
            </div>

            {/* Actions */}
            <div className="bg-white rounded-lg shadow p-6">
              <h2 className="text-xl font-semibold mb-4">Actions</h2>
              {validationMessages.length > 0 && invoice.approvalStatus !== 'APPROVED' && (
                <p className="text-xs text-amber-700 bg-amber-50 border border-amber-200 rounded p-2.5 mb-3">
                  Resolve validation issues via <strong>Edit Extracted Fields</strong> before approving, or flag this invoice for review.
                </p>
              )}
              <div className="space-y-3">
                <button
                  onClick={handleApprove}
                  disabled={approving || invoice.approvalStatus === 'APPROVED' || validationMessages.length > 0}
                  className={`w-full py-3 px-4 rounded-md font-medium text-white ${
                    invoice.approvalStatus === 'APPROVED' || validationMessages.length > 0
                      ? 'bg-gray-400 cursor-not-allowed'
                      : 'bg-green-600 hover:bg-green-700'
                  }`}
                >
                  {approving ? 'Approving...' : invoice.approvalStatus === 'APPROVED' ? 'Already Approved' : '✓ Approve Invoice'}
                </button>
                {showFlagForm ? (
                  <div className="border border-red-200 bg-red-50 rounded-md p-3 space-y-2">
                    <label className="block text-xs font-medium text-red-900">
                      Review Notes (optional)
                    </label>
                    <textarea
                      rows={2}
                      value={flagNotes}
                      onChange={(e) => setFlagNotes(e.target.value)}
                      placeholder="e.g. Duplicate of INV-2024-001 or total mismatch..."
                      className="w-full rounded border border-red-300 bg-white px-2.5 py-1.5 text-sm focus:outline-none focus:ring-1 focus:ring-red-500"
                    />
                    <div className="flex space-x-2">
                      <button
                        onClick={handleFlag}
                        disabled={flagging}
                        className="flex-1 py-2 px-3 rounded-md text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-gray-400"
                      >
                        {flagging ? 'Flagging...' : 'Confirm Flag'}
                      </button>
                      <button
                        onClick={() => {
                          setShowFlagForm(false);
                          setFlagNotes('');
                        }}
                        className="py-2 px-3 rounded-md text-sm font-medium border border-gray-300 bg-white text-gray-700 hover:bg-gray-50"
                      >
                        Cancel
                      </button>
                    </div>
                  </div>
                ) : (
                  <button
                    onClick={() => setShowFlagForm(true)}
                    disabled={flagging || invoice.approvalStatus === 'FLAGGED'}
                    className={`w-full py-3 px-4 rounded-md font-medium text-white ${
                      invoice.approvalStatus === 'FLAGGED'
                        ? 'bg-gray-400 cursor-not-allowed'
                        : 'bg-red-600 hover:bg-red-700'
                    }`}
                  >
                    {invoice.approvalStatus === 'FLAGGED' ? 'Already Flagged' : '⚠ Flag for Review'}
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
