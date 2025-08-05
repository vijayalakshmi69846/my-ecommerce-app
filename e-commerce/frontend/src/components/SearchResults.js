import React, { useState } from 'react';
import { Link } from 'react-router-dom';

const RESULTS_PER_PAGE = 6;

const SearchResults = ({ results, loading, error }) => {
  const [currentPage, setCurrentPage] = useState(1);

  if (loading) {
    return (
      <div className="container mt-5 text-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container mt-5 text-center alert alert-danger">
        <p>An error occurred while fetching search results. Please try again.</p>
      </div>
    );
  }

  const products = results?.products || [];

  if (!products.length) {
    return (
      <div className="container mt-5 text-center">
        <p>No products found. Try again with a different search term.</p>
      </div>
    );
  }

  // Pagination logic
  const totalPages = Math.ceil(products.length / RESULTS_PER_PAGE);
  const startIndex = (currentPage - 1) * RESULTS_PER_PAGE;
  const endIndex = startIndex + RESULTS_PER_PAGE;
  const paginatedProducts = products.slice(startIndex, endIndex);

  return (
    <div className="container mt-5">
      <h2 className="mb-4">Search Results</h2>

      <div>
        <h3 className="mb-3">Products</h3>
        <div className="row row-cols-1 row-cols-md-3 g-4">
          {paginatedProducts.map((product, index) => (
            <div className="col" key={product.product_id || product.id || index}>
              <div className="card h-100 shadow-sm border-0">
                <img
                  src={product.product_image || product.productImage}
                  className="card-img-top"
                  alt={product.product_name || product.productName}
                  style={{ height: '200px', objectFit: 'contain' }}
                  onError={(e) => {
                    e.target.onerror = null;
                    e.target.src = 'https://placehold.co/600x400/E5E7EB/4B5563?text=No+Image';
                  }}
                />
                <div className="card-body d-flex flex-column">
                  <h5 className="card-title">
                    {product.product_name || product.productName}
                  </h5>
                  <p className="card-text text-muted mb-auto">
                    {product.product_description || product.productDescription}
                  </p>
                  <div className="mt-3">
                    <span className="fw-bold">Price:</span>{' '}
                    ${product.product_price ?? product.productPrice ?? 'N/A'}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Pagination Controls */}
        <div className="d-flex justify-content-between align-items-center mt-4">
          <button
            className="btn btn-primary"
            disabled={currentPage === 1}
            onClick={() => setCurrentPage((prev) => prev - 1)}
          >
            Previous
          </button>
          <span>
            Page {currentPage} of {totalPages}
          </span>
          <button
            className="btn btn-primary"
            disabled={currentPage === totalPages}
            onClick={() => setCurrentPage((prev) => prev + 1)}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
};

export default SearchResults;
