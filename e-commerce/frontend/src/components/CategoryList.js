// src/components/CategoryList.js
import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';

// A sample Category Card component to display a single category
const CategoryCard = ({ category }) => {
  return (
    <div className="col-md-4 mb-4">
      <Link to={`/category/${category.categoryId}/products`} className="text-decoration-none">
        <div className="card shadow-sm h-100">
          <img 
            src={category.imageUrl} 
            className="card-img-top" 
            alt={category.name} 
            style={{ height: '200px', objectFit: 'cover' }}
          />
          <div className="card-body">
            <h5 className="card-title">{category.name}</h5>
            <p className="card-text">{category.description}</p>
          </div>
        </div>
      </Link>
    </div>
  );
};
const CategoryList = () => {
  const [categories, setCategories] = useState([]);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // The base URL of your backend API
  const API_URL = 'http://localhost:8080/api/categories';

  // useEffect hook to fetch data whenever the currentPage changes
  useEffect(() => {
    const fetchCategories = async () => {
      setLoading(true);
      setError(null);
      try {
        // Fetch data from the backend with pagination parameters
        const response = await axios.get(API_URL, {
          params: {
            page: currentPage,
            size: 9 // Display 9 categories per page
          }
        });
        setCategories(response.data.content); // Correctly get the content from the page object
        setTotalPages(response.data.totalPages);
      } catch (err) {
        setError("Failed to fetch categories. Please check the backend server.");
      } finally {
        setLoading(false);
      }
    };
    fetchCategories();
  }, [currentPage]);

  // Handle page change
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
      <h2 className="mb-4">Product Categories</h2>
      <div className="row">
        {categories.map(category => (
          <CategoryCard key={category.categoryId} category={category} />
        ))}
      </div>
      
      {/* Pagination controls */}
      {totalPages > 1 && (
        <nav aria-label="Category Page Navigation" className="mt-4">
          <ul className="pagination justify-content-center">
            {/* Previous button */}
            <li className={`page-item ${currentPage === 0 ? 'disabled' : ''}`}>
              <button 
                className="page-link" 
                onClick={() => handlePageChange(currentPage - 1)}
                disabled={currentPage === 0}
              >
                Previous
              </button>
            </li>
            
            {/* Numbered pages */}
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
            
            {/* Next button */}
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


export default CategoryList;
