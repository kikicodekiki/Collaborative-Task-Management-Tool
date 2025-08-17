import React from 'react';
import { CheckSquare, Plus } from 'lucide-react';

const TasksPage: React.FC = () => {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Tasks</h1>
        <button className="btn-primary flex items-center">
          <Plus className="mr-2 h-4 w-4" />
          New Task
        </button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-12 text-center">
        <CheckSquare className="mx-auto h-12 w-12 text-gray-400" />
        <h3 className="mt-4 text-lg font-medium text-gray-900">Tasks Management</h3>
        <p className="mt-2 text-gray-500">
          This feature will be implemented in the next version. You'll be able to create,
          assign, and track tasks with real-time collaboration features.
        </p>
      </div>
    </div>
  );
};

export default TasksPage;
