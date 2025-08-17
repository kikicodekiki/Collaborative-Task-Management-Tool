import axios, { AxiosInstance, AxiosResponse } from 'axios';
import { 
  User, 
  Task, 
  Team, 
  Workflow, 
  LoginRequest, 
  RegisterRequest, 
  AuthResponse,
  ApiResponse 
} from '../types';

class ApiService {
  private api: AxiosInstance;

  constructor() {
    this.api = axios.create({
      baseURL: '/api',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Add request interceptor to include auth token
    this.api.interceptors.request.use((config) => {
      const token = localStorage.getItem('authToken');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    });

    // Add response interceptor for error handling
    this.api.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response?.status === 401) {
          localStorage.removeItem('authToken');
          localStorage.removeItem('user');
          window.location.href = '/login';
        }
        return Promise.reject(error);
      }
    );
  }

  // Authentication
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response: AxiosResponse<AuthResponse> = await this.api.post('/auth/login', credentials);
    return response.data;
  }

  async register(userData: RegisterRequest): Promise<AuthResponse> {
    const response: AxiosResponse<AuthResponse> = await this.api.post('/auth/register', userData);
    return response.data;
  }

  async registerAdmin(userData: RegisterRequest): Promise<AuthResponse> {
    const response: AxiosResponse<AuthResponse> = await this.api.post('/auth/register/admin', userData);
    return response.data;
  }

  async getProfile(): Promise<User> {
    const response: AxiosResponse<User> = await this.api.get('/auth/profile');
    return response.data;
  }

  async getAuthStatus(): Promise<any> {
    const response: AxiosResponse<any> = await this.api.get('/auth/status');
    return response.data;
  }

  // Test endpoints
  async getHealth(): Promise<any> {
    const response: AxiosResponse<any> = await this.api.get('/test/health');
    return response.data;
  }

  async testEcho(message: string): Promise<any> {
    const response: AxiosResponse<any> = await this.api.get(`/test/echo/${message}`);
    return response.data;
  }

  async testPost(data: any): Promise<any> {
    const response: AxiosResponse<any> = await this.api.post('/test/data', data);
    return response.data;
  }

  // Protected endpoints
  async getProtectedInfo(): Promise<any> {
    const response: AxiosResponse<any> = await this.api.get('/protected/info');
    return response.data;
  }

  async getAdminInfo(): Promise<any> {
    const response: AxiosResponse<any> = await this.api.get('/protected/admin');
    return response.data;
  }

  async postProtectedData(data: any): Promise<any> {
    const response: AxiosResponse<any> = await this.api.post('/protected/data', data);
    return response.data;
  }

  // Health check
  async getSystemHealth(): Promise<any> {
    const response: AxiosResponse<any> = await this.api.get('/actuator/health');
    return response.data;
  }
}

export const apiService = new ApiService();
export default apiService;
