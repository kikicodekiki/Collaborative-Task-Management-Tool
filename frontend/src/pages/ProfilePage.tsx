import React from 'react';
import { User, Settings } from 'lucide-react';
import { useAuthStore } from '../services/authStore';

const ProfilePage: React.FC = () => {
  const { user } = useAuthStore();

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Profile</h1>
        <button className="btn-secondary flex items-center">
          <Settings className="mr-2 h-4 w-4" />
          Edit Profile
        </button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <div className="flex items-center space-x-4">
          <div className="w-16 h-16 bg-primary-600 rounded-full flex items-center justify-center text-white text-xl font-bold">
            {user?.firstName?.charAt(0)}{user?.lastName?.charAt(0)}
          </div>
          <div>
            <h2 className="text-xl font-semibold text-gray-900">
              {user?.firstName} {user?.lastName}
            </h2>
            <p className="text-gray-600">@{user?.username}</p>
            <p className="text-gray-500">{user?.email}</p>
          </div>
        </div>

        <div className="mt-6 grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <h3 className="text-lg font-medium text-gray-900 mb-3">Account Information</h3>
            <div className="space-y-3">
              <div>
                <span className="text-sm font-medium text-gray-500">Status:</span>
                <span className="ml-2 inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  {user?.status}
                </span>
              </div>
              <div>
                <span className="text-sm font-medium text-gray-500">Roles:</span>
                <div className="mt-1 flex flex-wrap gap-2">
                  {user?.roles?.map((role) => (
                    <span key={role} className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                      {role}
                    </span>
                  ))}
                </div>
              </div>
              <div>
                <span className="text-sm font-medium text-gray-500">Member since:</span>
                <span className="ml-2 text-sm text-gray-900">
                  {user?.createdAt ? new Date(user.createdAt).toLocaleDateString() : 'N/A'}
                </span>
              </div>
            </div>
          </div>

          <div>
            <h3 className="text-lg font-medium text-gray-900 mb-3">Workload</h3>
            <div className="space-y-3">
              <div>
                <span className="text-sm font-medium text-gray-500">Current workload:</span>
                <span className="ml-2 text-sm text-gray-900">{user?.currentWorkload || 0}</span>
              </div>
              <div>
                <span className="text-sm font-medium text-gray-500">Max workload:</span>
                <span className="ml-2 text-sm text-gray-900">{user?.maxWorkload || 10}</span>
              </div>
              <div>
                <span className="text-sm font-medium text-gray-500">Utilization:</span>
                <div className="mt-1 w-full bg-gray-200 rounded-full h-2">
                  <div 
                    className="bg-primary-600 h-2 rounded-full transition-all duration-300"
                    style={{ width: `${((user?.currentWorkload || 0) / (user?.maxWorkload || 10)) * 100}%` }}
                  ></div>
                </div>
                <span className="text-xs text-gray-500">
                  {Math.round(((user?.currentWorkload || 0) / (user?.maxWorkload || 10)) * 100)}%
                </span>
              </div>
            </div>
          </div>
        </div>

        <div className="mt-6">
          <h3 className="text-lg font-medium text-gray-900 mb-3">Skills</h3>
          {user?.skills && user.skills.length > 0 ? (
            <div className="flex flex-wrap gap-2">
              {user.skills.map((skill) => (
                <span key={skill} className="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-gray-100 text-gray-800">
                  {skill}
                </span>
              ))}
            </div>
          ) : (
            <p className="text-gray-500 text-sm">No skills added yet.</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default ProfilePage;
