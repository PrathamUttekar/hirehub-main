/**
 * HireHub Unified API Client
 * Centralizes all network requests, JWT header attachment, error handling,
 * and session lifecycle management.
 */

const BASE_URL = "http://localhost:8080/api";

// ─── Core HTTP Client ──────────────────────────────────────────────
async function apiRequest(endpoint, options = {}) {
    const token = localStorage.getItem("token");
    const headers = {
        ...(options.headers || {})
    };

    // Attach JWT if present and not already specified
    if (token && !headers["Authorization"]) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    // Attach Content-Type for JSON payloads
    if (options.body && !(options.body instanceof FormData) && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json";
    }

    const config = {
        ...options,
        headers
    };

    try {
        const response = await fetch(`${BASE_URL}${endpoint}`, config);

        // Auto-handle session expiration (401 Unauthorized)
        if (response.status === 401 && !endpoint.includes("/login")) {
            localStorage.clear();
            if (!window.location.pathname.endsWith("login.html")) {
                window.location.href = "login.html?expired=1";
            }
            throw new Error("Session expired. Please log in again.");
        }

        return response;
    } catch (err) {
        console.error(`API Error [${endpoint}]:`, err);
        throw err;
    }
}

// ─── Unified API Services ──────────────────────────────────────────
const api = {
    // Auth Service
    auth: {
        async login(emailOrPhone, password) {
            const res = await apiRequest("/login", {
                method: "POST",
                body: JSON.stringify({ emailOrPhone, password })
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.message || "Invalid credentials");
            return data;
        },

        async register(userData) {
            const res = await apiRequest("/register", {
                method: "POST",
                body: JSON.stringify(userData)
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.message || "Registration failed");
            return data;
        },

        logout() {
            localStorage.clear();
            window.location.href = "login.html";
        },

        getToken() {
            return localStorage.getItem("token");
        },

        getUser() {
            const token = localStorage.getItem("token");
            if (!token) return null;
            try {
                const payload = JSON.parse(atob(token.split(".")[1]));
                return {
                    email: payload.sub,
                    role: payload.role || localStorage.getItem("role"),
                    userId: localStorage.getItem("userId"),
                    name: localStorage.getItem("name")
                };
            } catch {
                return null;
            }
        }
    },

    // Jobs Service
    jobs: {
        async getAll() {
            const res = await apiRequest("/jobs");
            if (!res.ok) throw new Error("Failed to fetch jobs");
            return res.json();
        },

        async getById(id) {
            const res = await apiRequest(`/jobs/${id}`);
            if (!res.ok) throw new Error("Job not found");
            return res.json();
        },

        async post(jobData) {
            const res = await apiRequest("/jobs", {
                method: "POST",
                body: JSON.stringify(jobData)
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.message || "Failed to post job");
            return data;
        },

        async delete(id) {
            const res = await apiRequest(`/jobs/${id}`, { method: "DELETE" });
            if (!res.ok) throw new Error("Failed to delete job");
            return res.json();
        },

        async search(keyword) {
            const res = await apiRequest(`/jobs/search?keyword=${encodeURIComponent(keyword)}`);
            if (!res.ok) throw new Error("Search failed");
            return res.json();
        }
    },

    // Categories Service
    categories: {
        async getAll() {
            const res = await apiRequest("/categories");
            if (!res.ok) return [];
            return res.json();
        }
    },

    // Profiles Service
    profile: {
        async getMe() {
            const res = await apiRequest("/profile/me");
            if (!res.ok) throw new Error("Failed to load profile");
            return res.json();
        },

        async updateMe(profileData) {
            const res = await apiRequest("/profile/me", {
                method: "PUT",
                body: JSON.stringify(profileData)
            });
            if (!res.ok) throw new Error("Failed to update profile");
            return res.json();
        }
    },

    // Applications Service
    applications: {
        async apply(jobId) {
            const res = await apiRequest(`/applications/apply?jobId=${jobId}`, {
                method: "POST"
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.message || "Failed to apply");
            return data;
        },

        async getMyApplications(userId) {
            const res = await apiRequest(`/applications/user/${userId}`);
            if (!res.ok) throw new Error("Failed to load applications");
            return res.json();
        },

        async getRecruiterApplications(recruiterId) {
            const res = await apiRequest(`/applications/recruiter/${recruiterId}`);
            if (!res.ok) throw new Error("Failed to load applicants");
            return res.json();
        },

        async updateStatus(applicationId, status) {
            const res = await apiRequest(`/applications/${applicationId}/status?status=${status}`, {
                method: "PUT"
            });
            if (!res.ok) throw new Error("Failed to update status");
            return res.json();
        }
    },

    // Reports Service
    reports: {
        async getPublic() {
            const res = await apiRequest("/reports/public");
            if (!res.ok) return { totalUsers: 0, totalJobs: 0, selected: 0 };
            return res.json();
        },

        async getAdmin() {
            const res = await apiRequest("/reports/admin");
            if (!res.ok) throw new Error("Failed to load admin report");
            return res.json();
        }
    }
};

// Global logout helper for templates
function logout() {
    api.auth.logout();
}
