import React, { useState } from "react";
import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";
// This is the crucial line to import the Bootstrap Icons CSS
import "bootstrap-icons/font/bootstrap-icons.css";
function Signup() {
  const [form, setForm] = useState({
    firstName: "",
    lastName: "",
    dob: "",
    email: "",
    password: "",
    confirmPassword: "", 
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [formErrors, setFormErrors] = useState({});
  const [emailExists, setEmailExists] = useState(false);
  const [showPassword, setShowPassword] = useState(false); // State to toggle password visibility

  // Patterns
  const namePattern = /^[A-Za-z\s]+$/;
  const strongPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[\W_]).{6,}$/;

  // Validate a single field
  const validateField = (name, value, allFormValues) => {
    switch (name) {
      case "firstName":
        if (!value.trim()) return "First name is required";
        if (!namePattern.test(value)) return "First name must contain only letters";
        break;
      case "lastName":
        if (!value.trim()) return "Last name is required";
        if (!namePattern.test(value)) return "Last name must contain only letters";
        break;
      case "dob":
        if (!value) return "Date of birth is required";
        break;
      case "email":
        if (!value) return "Email is required";
        if (!/\S+@\S+\.\S+/.test(value)) return "Email is invalid";
        if (emailExists) return "Email already exists";
        break;
      case "password":
        if (!value) return "Password is required";
        if (!strongPattern.test(value)) return "Password must contain uppercase, lowercase, digit, and special character";
        if (allFormValues.confirmPassword && value !== allFormValues.confirmPassword) return "Passwords do not match";
        break;
      case "confirmPassword":
        if (!value) return "Confirm password is required";
        if (allFormValues.password && value !== allFormValues.password) return "Passwords do not match";
        break;
      default:
        break;
    }
    return "";
  };

  // Validate all fields
  const validate = () => {
    const errors = {};
    Object.keys(form).forEach((key) => {
      const err = validateField(key, form[key], form);
      if (err) errors[key] = err;
    });
    return errors;
  };

  // Check if email exists in DB
  const checkEmailExists = async (email) => {
    if (!email || !/\S+@\S+\.\S+/.test(email)) {
      setEmailExists(false);
      return;
    }
    try {
      const res = await axios.get(`http://localhost:8080/api/auth/check-email?email=${encodeURIComponent(email)}`);
      setEmailExists(res.data.exists);
      setFormErrors((prev) => ({
        ...prev,
        email: res.data.exists ? "Email already exists" : "",
      }));
    } catch {
      setEmailExists(false);
    }
  };

  // Handle field change and validate immediately
  const handleChange = (e) => {
    const { name, value } = e.target;
    const newForm = { ...form, [name]: value };
    setForm(newForm);

    // Validate this field
    let fieldError = validateField(name, value, newForm);

    // For email, check existence if format is valid
    if (name === "email" && !fieldError) {
      checkEmailExists(value);
    } else if (name === "email") {
      setEmailExists(false);
    }

    // Also re-validate the password/confirm password if one of them changes
    if (name === "password" || name === "confirmPassword") {
      const passwordError = validateField("password", newForm.password, newForm);
      const confirmPasswordError = validateField("confirmPassword", newForm.confirmPassword, newForm);
      setFormErrors((prev) => ({
        ...prev,
        password: passwordError,
        confirmPassword: confirmPasswordError,
      }));
    } else {
      setFormErrors((prev) => ({
        ...prev,
        [name]: fieldError,
      }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    const errors = validate();
    if (Object.keys(errors).length > 0 || emailExists) {
      setFormErrors(errors);
      return;
    }
    try {
      // Create a payload without confirmPassword to send to the backend
      const { confirmPassword, ...signupPayload } = form;
      await axios.post("http://localhost:8080/api/auth/signup", signupPayload);
      setSuccess("Signup successful! Please sign in.");
      setForm({
        firstName: "",
        lastName: "",
        dob: "",
        email: "",
        password: "",
        confirmPassword: "",
      });
      setFormErrors({});
      setEmailExists(false);
    } catch (err) {
      setError(err.response?.data?.message || "Signup failed");
    }
  };

  const togglePasswordVisibility = () => {
    setShowPassword((prev) => !prev);
  };

  const isDisabled =
    !form.firstName ||
    !form.lastName ||
    !form.dob ||
    !form.email ||
    !form.password ||
    !form.confirmPassword ||
    Object.values(formErrors).some((v) => v) ||
    emailExists;

  return (
    <div className="container mt-5">
      <div className="row justify-content-center">
        <div className="col-md-6">
          <h2 className="mb-4 text-center">Sign Up</h2>
          <form onSubmit={handleSubmit} className="border p-4 rounded bg-light shadow">
            <div className="mb-3">
              <label className="form-label">First Name</label>
              <input
                name="firstName"
                className={`form-control ${formErrors.firstName ? "is-invalid" : ""}`}
                placeholder="First Name"
                value={form.firstName}
                onChange={handleChange}
                required
              />
              {formErrors.firstName && <div className="invalid-feedback">{formErrors.firstName}</div>}
            </div>
            <div className="mb-3">
              <label className="form-label">Last Name</label>
              <input
                name="lastName"
                className={`form-control ${formErrors.lastName ? "is-invalid" : ""}`}
                placeholder="Last Name"
                value={form.lastName}
                onChange={handleChange}
                required
              />
              {formErrors.lastName && <div className="invalid-feedback">{formErrors.lastName}</div>}
            </div>
            <div className="mb-3">
              <label className="form-label">Date of Birth</label>
              <input
                name="dob"
                type="date"
                className={`form-control ${formErrors.dob ? "is-invalid" : ""}`}
                value={form.dob}
                onChange={handleChange}
                required
              />
              {formErrors.dob && <div className="invalid-feedback">{formErrors.dob}</div>}
            </div>
            <div className="mb-3">
              <label className="form-label">Email</label>
              <input
                name="email"
                type="email"
                className={`form-control ${formErrors.email ? "is-invalid" : ""}`}
                placeholder="Email"
                value={form.email}
                onChange={handleChange}
                required
              />
              {formErrors.email && <div className="invalid-feedback">{formErrors.email}</div>}
            </div>

            {/* Password Field */}
            <div className="mb-3">
              <label className="form-label">Password</label>
              <div className="position-relative">
                <input
                  name="password"
                  type={showPassword ? "text" : "password"}
                  className={`form-control ${formErrors.password ? "is-invalid" : ""}`}
                  placeholder="Password"
                  value={form.password}
                  onChange={handleChange}
                  required
                />
                <button
                  type="button"
                  onClick={togglePasswordVisibility}
                  className="btn btn-outline-secondary border-0"
                  style={{ position: "absolute", right: "5px", top: "50%", transform: "translateY(-50%)" }}
                >
                  <i className={`bi ${showPassword ? 'bi-eye-slash' : 'bi-eye'}`}></i>
                </button>
                {formErrors.password && <div className="invalid-feedback">{formErrors.password}</div>}
              </div>
            </div>
            
            {/* Confirm Password Field */}
            <div className="mb-3">
              <label className="form-label">Confirm Password</label>
              <div className="position-relative">
                <input
                  name="confirmPassword"
                  type={showPassword ? "text" : "password"}
                  className={`form-control ${formErrors.confirmPassword ? "is-invalid" : ""}`}
                  placeholder="Confirm Password"
                  value={form.confirmPassword}
                  onChange={handleChange}
                  required
                />
                <button
                  type="button"
                  onClick={togglePasswordVisibility}
                  className="btn btn-outline-secondary border-0"
                  style={{ position: "absolute", right: "5px", top: "50%", transform: "translateY(-50%)" }}
                >
                  <i className={`bi ${showPassword ? 'bi-eye-slash' : 'bi-eye'}`}></i>
                </button>
                {formErrors.confirmPassword && <div className="invalid-feedback">{formErrors.confirmPassword}</div>}
              </div>
            </div>
            
            <button type="submit" className="btn btn-primary w-100" disabled={isDisabled}>
              Sign Up
            </button>
            {error && <div className="alert alert-danger mt-3">{error}</div>}
            {success && <div className="alert alert-success mt-3">{success}</div>}
          </form>
        </div>
      </div>
    </div>
  );
}

export default Signup;
