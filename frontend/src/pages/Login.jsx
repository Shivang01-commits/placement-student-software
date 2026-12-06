import { useAuth } from "../auth/AuthContext";
import "./Login.css";

export default function Login() {
  const { login } = useAuth();

  return (
    <div className="login-page">
      <div className="login-container">
        {/* Left branding section */}
        <div className="login-brand">
          <div className="brand-logo">A</div>

          <h1>Academic ERP</h1>

          <p className="brand-tagline">
            Your journey to a successful career starts here.
          </p>

          <div className="brand-decoration">
            <div className="decoration-circle circle-one"></div>
            <div className="decoration-circle circle-two"></div>
            <div className="decoration-circle circle-three"></div>

            <div className="academic-icon">🎓</div>
          </div>

          <p className="brand-footer">
            Empowering students. Connecting opportunities.
          </p>
        </div>

        {/* Right login section */}
        <div className="login-form-section">
          <div className="login-content">
            <span className="welcome-label">WELCOME TO YOUR PORTAL</span>

            <h2>Welcome Back</h2>

            <p className="login-description">
              Sign in to access your academic and placement dashboard.
            </p>

            <button className="google-login-button" onClick={login}>
              <span className="google-symbol">G</span>
              Continue with Google
            </button>

            <p className="login-note">
              Sign in using your registered institutional email account.
            </p>
          </div>

          <div className="login-copyright">
            © 2026 Academic ERP. All rights reserved.
          </div>
        </div>
      </div>
    </div>
  );
}
