// src/components/ProductList.js
import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { axiosInstance } from '../App';

const ProductCard = ({ product }) => {
  if (!product) return null;

  return (
    <div className="col-md-4 mb-4" key={product.productId}>
      <div className="card shadow-sm h-100 border-0 rounded-3">
        <img 
          src={product.productImage}
          className="card-img-top rounded-top-3" 
          alt={product.productName}
          style={{ height: '200px', objectFit: 'contain' }}
          onError={(e) => { 
            e.target.onerror = null; 
            e.target.src = "https://placehold.co/600x400/E5E7EB/4B5563?text=No+Image"; 
          }}
        />
        <div className="card-body d-flex flex-column">
          <h5 className="card-title fw-bold text-truncate">{product.productName}</h5>
          <p className="card-text text-muted flex-grow-1">{product.productDescription}</p>
          <div className="mt-auto pt-3 border-top">
            <div className="d-flex justify-content-between align-items-center mb-2">
              <span className="fw-bolder fs-5 text-primary">${product.productPrice}</span>
              <small className="text-muted">Quantity: {product.productQuantity}</small>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

const ProductList = () => {
  const { categoryId } = useParams();
  const navigate = useNavigate();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    const fetchProducts = async () => {
      setLoading(true);
      setError(null);
      try {
        let response;
        if (categoryId) {
          response = await axiosInstance.get(`/products/category/${categoryId}`);
          setProducts(response.data); 
        } else {
          response = await axiosInstance.get(`/products`, {
            params: {
              page: currentPage,
              size: 9
            }
          });
          setProducts(response.data.content);
          setTotalPages(response.data.totalPages);
        }
      } catch (err) {
        setError("Failed to fetch products. Please check the backend server and URL.");
      } finally {
        setLoading(false);
      }
    };
    fetchProducts();
  }, [categoryId, currentPage]);

  const handlePageChange = (pageNumber) => {
    setCurrentPage(pageNumber);
  };

  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center" style={{ height: '100vh' }}>
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  if (error) {
    return <div className="alert alert-danger text-center mt-5">{error}</div>;
  }
  
  return (
    <div className="container mt-5">
      {categoryId && (
  <div className="d-flex justify-content-end mb-3">
    <button 
      className="btn btn-outline-secondary"
      onClick={() => navigate("/")}
    >
      ← Back to Categories
    </button>
  </div>
)}

<h2 className="mb-4 text-center">
  {categoryId ? "Products in Category" : "All Products"}
</h2>

      <div className="row">
        {products.length > 0 ? (
          products.map(product => (
            <ProductCard key={product.productId || product.id} product={product} />
          ))
        ) : (
          <div className="col-12 text-center text-muted">
            No products available.
          </div>
        )}
      </div>

      {/* Pagination - only shown if not filtered by category */}
      {!categoryId && totalPages > 1 && (
        <nav aria-label="Product Page Navigation" className="mt-4">
          <ul className="pagination justify-content-center">
            <li className={`page-item ${currentPage === 0 ? 'disabled' : ''}`}>
              <button 
                className="page-link" 
                onClick={() => handlePageChange(currentPage - 1)}
                disabled={currentPage === 0}
              >
                Previous
              </button>
            </li>

            {Array.from({ length: totalPages }, (_, index) => (
              <li 
                key={index} 
                className={`page-item ${currentPage === index ? 'active' : ''}`}
              >
                <button 
                  className="page-link" 
                  onClick={() => handlePageChange(index)}
                >
                  {index + 1}
                </button>
              </li>
            ))}

            <li className={`page-item ${currentPage === totalPages - 1 ? 'disabled' : ''}`}>
              <button 
                className="page-link" 
                onClick={() => handlePageChange(currentPage + 1)}
                disabled={currentPage === totalPages - 1}
              >
                Next
              </button>
            </li>
          </ul>
        </nav>
      )}
    </div>
  );
};

export default ProductList;
