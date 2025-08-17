import React, { useState } from 'react';
import { useQuery, useMutation } from 'react-query';
import { CheckCircle, XCircle, Loader, Send, Activity } from 'lucide-react';
import apiService from '../services/api';
import toast from 'react-hot-toast';

const TestPage: React.FC = () => {
  const [testMessage, setTestMessage] = useState('Hello World');
  const [testData, setTestData] = useState('{"name":"Test","value":123}');

  // Health check query
  const { data: healthData, isLoading: healthLoading, error: healthError } = useQuery(
    'health',
    apiService.getHealth,
    { refetchInterval: 30000 } // Refetch every 30 seconds
  );

  // Echo test mutation
  const echoMutation = useMutation(
    (message: string) => apiService.testEcho(message),
    {
      onSuccess: (data) => {
        toast.success('Echo test successful!');
      },
      onError: (error: any) => {
        toast.error('Echo test failed: ' + (error.response?.data?.error || error.message));
      },
    }
  );

  // Post test mutation
  const postMutation = useMutation(
    (data: any) => apiService.testPost(data),
    {
      onSuccess: (data) => {
        toast.success('POST test successful!');
      },
      onError: (error: any) => {
        toast.error('POST test failed: ' + (error.response?.data?.error || error.message));
      },
    }
  );

  // Protected endpoints test
  const { data: protectedData, isLoading: protectedLoading, error: protectedError } = useQuery(
    'protected',
    apiService.getProtectedInfo,
    { 
      retry: false,
      enabled: false // Don't run automatically
    }
  );

  const handleEchoTest = () => {
    if (testMessage.trim()) {
      echoMutation.mutate(testMessage);
    }
  };

  const handlePostTest = () => {
    try {
      const parsedData = JSON.parse(testData);
      postMutation.mutate(parsedData);
    } catch (error) {
      toast.error('Invalid JSON data');
    }
  };

  const handleProtectedTest = () => {
    // This will fail without authentication, but we can test the error handling
    apiService.getProtectedInfo().catch(() => {
      toast.error('Protected endpoint requires authentication');
    });
  };

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h1 className="text-2xl font-bold text-gray-900 mb-2">API Test Dashboard</h1>
        <p className="text-gray-600">
          Test the connectivity and functionality of your backend API endpoints.
        </p>
      </div>

      {/* Health Check */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
          <Activity className="mr-2 h-5 w-5 text-blue-600" />
          System Health Check
        </h2>
        
        <div className="space-y-4">
          <div className="flex items-center space-x-3">
            <span className="text-sm font-medium text-gray-700">Status:</span>
            {healthLoading ? (
              <Loader className="h-4 w-4 animate-spin text-blue-600" />
            ) : healthError ? (
              <div className="flex items-center text-red-600">
                <XCircle className="h-4 w-4 mr-1" />
                <span>Failed</span>
              </div>
            ) : (
              <div className="flex items-center text-green-600">
                <CheckCircle className="h-4 w-4 mr-1" />
                <span>Healthy</span>
              </div>
            )}
          </div>

          {healthData && (
            <div className="bg-gray-50 rounded-lg p-4">
              <h3 className="text-sm font-medium text-gray-700 mb-2">Response:</h3>
              <pre className="text-xs text-gray-600 overflow-x-auto">
                {JSON.stringify(healthData, null, 2)}
              </pre>
            </div>
          )}

          {healthError && (
            <div className="bg-red-50 rounded-lg p-4">
              <h3 className="text-sm font-medium text-red-700 mb-2">Error:</h3>
              <pre className="text-xs text-red-600 overflow-x-auto">
                {JSON.stringify(healthError, null, 2)}
              </pre>
            </div>
          )}
        </div>
      </div>

      {/* Echo Test */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">Echo Test</h2>
        
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Message to Echo:
            </label>
            <div className="flex space-x-2">
              <input
                type="text"
                value={testMessage}
                onChange={(e) => setTestMessage(e.target.value)}
                className="input flex-1"
                placeholder="Enter a message to echo"
              />
              <button
                onClick={handleEchoTest}
                disabled={echoMutation.isLoading}
                className="btn-primary flex items-center"
              >
                {echoMutation.isLoading ? (
                  <Loader className="h-4 w-4 animate-spin mr-2" />
                ) : (
                  <Send className="h-4 w-4 mr-2" />
                )}
                Test Echo
              </button>
            </div>
          </div>

          {echoMutation.data && (
            <div className="bg-green-50 rounded-lg p-4">
              <h3 className="text-sm font-medium text-green-700 mb-2">Response:</h3>
              <pre className="text-xs text-green-600 overflow-x-auto">
                {JSON.stringify(echoMutation.data, null, 2)}
              </pre>
            </div>
          )}
        </div>
      </div>

      {/* POST Test */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">POST Test</h2>
        
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              JSON Data to Send:
            </label>
            <textarea
              value={testData}
              onChange={(e) => setTestData(e.target.value)}
              className="input h-24 font-mono text-sm"
              placeholder="Enter valid JSON data"
            />
          </div>

          <button
            onClick={handlePostTest}
            disabled={postMutation.isLoading}
            className="btn-primary flex items-center"
          >
            {postMutation.isLoading ? (
              <Loader className="h-4 w-4 animate-spin mr-2" />
            ) : (
              <Send className="h-4 w-4 mr-2" />
            )}
            Test POST
          </button>

          {postMutation.data && (
            <div className="bg-green-50 rounded-lg p-4">
              <h3 className="text-sm font-medium text-green-700 mb-2">Response:</h3>
              <pre className="text-xs text-green-600 overflow-x-auto">
                {JSON.stringify(postMutation.data, null, 2)}
              </pre>
            </div>
          )}
        </div>
      </div>

      {/* Protected Endpoints Test */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">Protected Endpoints Test</h2>
        
        <div className="space-y-4">
          <p className="text-sm text-gray-600">
            These endpoints require authentication. They will fail without proper credentials.
          </p>

          <button
            onClick={handleProtectedTest}
            className="btn-secondary"
          >
            Test Protected Endpoint
          </button>

          <div className="bg-yellow-50 rounded-lg p-4">
            <h3 className="text-sm font-medium text-yellow-700 mb-2">Note:</h3>
            <p className="text-xs text-yellow-600">
              The backend currently uses form-based authentication. To test protected endpoints,
              you need to implement JWT token authentication or use session-based auth.
            </p>
          </div>
        </div>
      </div>

      {/* API Status Summary */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">API Status Summary</h2>
        
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-sm text-gray-600">Health Check:</span>
              {healthLoading ? (
                <Loader className="h-4 w-4 animate-spin text-blue-600" />
              ) : healthError ? (
                <XCircle className="h-4 w-4 text-red-600" />
              ) : (
                <CheckCircle className="h-4 w-4 text-green-600" />
              )}
            </div>
            
            <div className="flex items-center justify-between">
              <span className="text-sm text-gray-600">Echo Test:</span>
              {echoMutation.isLoading ? (
                <Loader className="h-4 w-4 animate-spin text-blue-600" />
              ) : echoMutation.data ? (
                <CheckCircle className="h-4 w-4 text-green-600" />
              ) : (
                <XCircle className="h-4 w-4 text-gray-400" />
              )}
            </div>
          </div>

          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-sm text-gray-600">POST Test:</span>
              {postMutation.isLoading ? (
                <Loader className="h-4 w-4 animate-spin text-blue-600" />
              ) : postMutation.data ? (
                <CheckCircle className="h-4 w-4 text-green-600" />
              ) : (
                <XCircle className="h-4 w-4 text-gray-400" />
              )}
            </div>
            
            <div className="flex items-center justify-between">
              <span className="text-sm text-gray-600">Backend Status:</span>
              {healthError ? (
                <span className="text-red-600 text-sm font-medium">Offline</span>
              ) : healthData ? (
                <span className="text-green-600 text-sm font-medium">Online</span>
              ) : (
                <span className="text-gray-400 text-sm font-medium">Unknown</span>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TestPage;
