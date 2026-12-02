import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import UploadPage from './pages/UploadPage';
import ReviewPage from './pages/ReviewPage';
import InvoiceListPage from './pages/InvoiceListPage';

function App() {
  return (
    <Router>
      <div className="min-h-screen bg-gray-50 flex flex-col">
        {/* Header */}
        <header className="bg-white shadow-sm">
          <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
            <div className="flex items-center justify-between">
              <Link to="/" className="flex items-center space-x-3">
                <div className="bg-blue-600 text-white p-2 rounded-lg">
                  <svg className="h-8 w-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                  </svg>
                </div>
                <div>
                  <h1 className="text-2xl font-bold text-gray-900">InvoiceTrust AI</h1>
                  <p className="text-sm text-gray-600">AI-Powered Invoice Processing</p>
                </div>
              </Link>
              <nav className="flex space-x-6">
                <Link to="/" className="text-gray-700 hover:text-blue-600 font-medium">Upload</Link>
                <Link to="/invoices" className="text-gray-700 hover:text-blue-600 font-medium">Invoices</Link>
              </nav>
            </div>
          </div>
        </header>

        {/* Routes */}
        <main className="flex-1">
          <Routes>
            <Route path="/" element={<UploadPage />} />
            <Route path="/invoices" element={<InvoiceListPage />} />
            <Route path="/review/:id" element={<ReviewPage />} />
          </Routes>
        </main>

        {/* Footer */}
        <footer className="bg-white border-t border-gray-200 mt-12">
          <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
            <p className="text-center text-sm text-gray-500">
              InvoiceTrust AI - SmartDocs Developer Challenge 2024
            </p>
          </div>
        </footer>
      </div>
    </Router>
  );
}

export default App;
