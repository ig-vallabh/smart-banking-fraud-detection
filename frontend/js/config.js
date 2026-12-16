// Central API base URL configuration (update for AWS EC2 deployment)
window.APP_CONFIG = {
  API_BASE_URL: localStorage.getItem("API_BASE_URL") || "http://localhost:8080/api"
};
