import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Link } from "react-router-dom";
import { useEffect } from "react";
import "./Login.css";

function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();
  useEffect(()=>{
    const isLoggedIn = localStorage.getItem('isLoggedIn');

    if(isLoggedIn ===  "true"){
      navigate("/dashboard");
    }
  },[navigate])

const handleLogin = async (e) => {
  e.preventDefault();

  try {

    const response = await fetch(
      "http://localhost:8080/login",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ email, password }),
      }
    );

if (response.ok) {

    const token = await response.text();

    // Save token
    localStorage.setItem("token", token);

    // Login flag
    localStorage.setItem("isLoggedIn", "true");

    // Redirect
    navigate("/dashboard");

  } else {

    alert("Invalid credentials");

  }

  } catch (error) {
    alert("Backend not reachable!");
    console.error(error);
  }
};

 return (
  <div className="login-container">

    <div className="login-box">

      <h2>Login</h2>

      <form onSubmit={handleLogin}>

        <input
          type="text"
          placeholder="Enter Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />

        <input
          type="password"
          placeholder="Enter Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />

        <button type="submit">
          Login
        </button>

      </form>

      <p>
        Don't have an account?{" "}
        <Link to="/register">
          Register
        </Link>
      </p>

    </div>

  </div>
);
}

export default Login;
