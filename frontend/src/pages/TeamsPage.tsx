import React from 'react';
import { Users, Plus } from 'lucide-react';

const TeamsPage: React.FC = () => {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Teams</h1>
        <button className="btn-primary flex items-center">
          <Plus className="mr-2 h-4 w-4" />
          New Team
        </button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-12 text-center">
        <Users className="mx-auto h-12 w-12 text-gray-400" />
        <h3 className="mt-4 text-lg font-medium text-gray-900">Team Management</h3>
        <p className="mt-2 text-gray-500">
          This feature will be implemented in the next version. You'll be able to create teams,
          assign members, and manage team workflows.
        </p>
      </div>
    </div>
  );
};

export default TeamsPage;
