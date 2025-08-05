// src/App.js
import React, { useState, useEffect } from "react";
import { BrowserRouter as Router, Routes, Route, Link, useNavigate, Navigate } from "react-router-dom";
import Signup from "./components/Signup";
import Signin from "./components/Signin";
import CategoryList from "./components/CategoryList";
import SearchResults from "./components/SearchResults";
import ProductList from "./components/ProductList";
import "bootstrap/dist/css/bootstrap.min.css";
import axios from 'axios';

// Create a reusable Axios instance
export const axiosInstance = axios.create({
  baseURL: "http://localhost:8080/api"
});

// Add a request interceptor to attach the JWT token
axiosInstance.interceptors.request.use(config => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, error => {
  return Promise.reject(error);
});

// Navigation component
const Navigation = ({ isLoggedIn, setIsLoggedIn, onSearchSubmit }) => {
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState("");

  const handleSignOut = () => {
    localStorage.removeItem("token");
    setIsLoggedIn(false);
    navigate("/");
  };

  const handleSearchChange = (e) => {
    setSearchQuery(e.target.value);
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    onSearchSubmit(searchQuery);
    navigate("/search-results");
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-light shadow-sm">
      <div className="container-fluid">
        <Link className="navbar-brand" to="/">E-Commerce</Link>
        <div className="collapse navbar-collapse">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0">
            <li className="nav-item">
              <Link className="nav-link" to="/products">All Products</Link>
            </li>
          </ul>
        </div>
        <div className="d-flex align-items-center">
          {isLoggedIn && (
            <form className="d-flex me-2" onSubmit={handleSearchSubmit}>
              <input
                className="form-control"
                type="search"
                placeholder="Search"
                aria-label="Search"
                value={searchQuery}
                onChange={handleSearchChange}
              />
            </form>
          )}
          {isLoggedIn ? (
            <button className="btn btn-outline-primary" onClick={handleSignOut}>
              Sign Out
            </button>
          ) : (
            <>
              <Link className="btn btn-outline-primary me-2" to="/signin">Sign In</Link>
              <Link className="btn btn-primary" to="/signup">Sign Up</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

// App component with public routes for browsing
function App() {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [searchResults, setSearchResults] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    const token = localStorage.getItem("token");
    setIsLoggedIn(!!token);
  }, []);

  const handleSearch = async (query) => {
    if (!query) {
      setSearchResults(null);
      return;
    }

    setLoading(true);
    setError(null);
    setSearchResults(null);
    
    // Regex to find "under" or "below" followed by a number
    const priceRegex = /(under|below)\s*(\d+(\.\d{1,2})?)/i;
    const priceMatch = query.match(priceRegex);
    
    let maxPrice = null;
    let newQuery = query;

    if (priceMatch) {
      maxPrice = parseFloat(priceMatch[2]);
      // Remove the price part from the query for the keyword search
      newQuery = query.replace(priceMatch[0], '').trim();
    }
    
    try {
      const response = await axiosInstance.get(
        `/search?query=${newQuery}${maxPrice ? `&maxPrice=${maxPrice}` : ''}`
      );
      
      setSearchResults(response.data);
    } catch (err) {
      console.error("Error during backend API call:", err);
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Router>
      <div className="d-flex flex-column min-vh-100">
        <Navigation isLoggedIn={isLoggedIn} setIsLoggedIn={setIsLoggedIn} onSearchSubmit={handleSearch} />
        <div className="flex-grow-1">
          <Routes>
            <Route path="/signup" element={isLoggedIn ? <Navigate to="/" /> : <Signup />} />
            <Route path="/signin" element={isLoggedIn ? <Navigate to="/" /> : <Signin setIsLoggedIn={setIsLoggedIn} />} />
            <Route path="/products" element={isLoggedIn ? <ProductList /> : <Navigate to="/signin" />} />
            <Route path="/category/:categoryId/products" element={<ProductList />} />
            <Route path="/search-results" element={isLoggedIn ? <SearchResults results={searchResults} loading={loading} error={error} /> : <Navigate to="/signin" />} />
            {/* The home page now redirects to signin if the user is not logged in */}
            <Route path="/" element={isLoggedIn ? <CategoryList /> : <Navigate to="/signin" />} />
          </Routes>
        </div>
      </div>
    </Router>
  );
}

export default App;
