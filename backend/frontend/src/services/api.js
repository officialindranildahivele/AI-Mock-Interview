import axios from "axios";

const apiHost = import.meta.env.VITE_API_HOST;
const apiOrigin = apiHost
  ? `https://${apiHost.includes(".") ? apiHost : `${apiHost}.onrender.com`}`
  : null;

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ||
  (apiOrigin ? `${apiOrigin}/api` : "http://localhost:8000/api");

const API = axios.create({
  baseURL: API_BASE_URL,
});

API.interceptors.request.use(
  (config) => {
    const token =
      localStorage.getItem("token");

    if (token) {
      config.headers.Authorization =
        `Bearer ${token}`;
    }

    return config;
  }
);

export default API;