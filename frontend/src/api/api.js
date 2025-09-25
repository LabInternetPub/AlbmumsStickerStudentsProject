import axios from "axios";

const api = axios.create({
    baseURL: "http://localhost:8080/api", // Adjust to your backend's base URL
});

api.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if (token) {
        config.headers.Authorization = `Bearer ${token.trim()}`;
    }
    return config;
});

// Flag to avoid multiple token refresh calls at the same time
let isRefreshing = false;
let subscribers = [];

const onRefreshed = (newToken) => {
    subscribers.forEach((callback) => callback(newToken));
    subscribers = [];
};

const addSubscriber = (callback) => {
    subscribers.push(callback);
};

// Response Interceptor for handling 401
api.interceptors.response.use(
    (response) => response, // Pass through successful responses
    async (error) => {
        const originalRequest = error.config;

        // If a 401 error is received
        if (error.response && error.response.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true;

            // If a refresh is already in progress, queue the request
            if (isRefreshing) {
                return new Promise((resolve) => {
                    addSubscriber((newToken) => {
                        originalRequest.headers.Authorization = `Bearer ${newToken}`;
                        resolve(axios(originalRequest));
                    });
                });
            }

            // Set the refreshing flag
            isRefreshing = true;

            try {
                const refreshToken = localStorage.getItem("refreshToken"); // Store a refresh token during login
                const response = await axios.post(
                    "http://localhost:8080/api/auth/refresh",
                    {},
                    {
                        headers: {
                            Authorization: `Bearer ${refreshToken}`,
                        },
                    }
                );

                const newToken = response.data.accessToken;

                // Store the new token
                localStorage.setItem("token", newToken);

                // Update all queued requests
                onRefreshed(newToken);

                // Retry the original request with the new token
                originalRequest.headers.Authorization = `Bearer ${newToken}`;
                return axios(originalRequest);
            } catch (refreshError) {
                console.error("Token refresh failed:", refreshError.response?.data || refreshError.message);

                // Clear tokens and redirect to login
                localStorage.removeItem("token");
                localStorage.removeItem("refreshToken");
                window.location.href = "/login"; // Adjust to your login route
                return Promise.reject(refreshError);
            } finally {
                isRefreshing = false;
            }
        }

        return Promise.reject(error); // For non-401 errors
    }
);

export default api;
