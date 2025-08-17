export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  status: UserStatus;
  roles: UserRole[];
  skills: string[];
  maxWorkload: number;
  currentWorkload: number;
  createdAt: string;
  updatedAt: string;
}

export enum UserStatus {
  ACTIVE = 'ACTIVE',
  LOCKED = 'LOCKED',
  EXPIRED = 'EXPIRED'
}

export enum UserRole {
  USER = 'USER',
  TEAM_LEAD = 'TEAM_LEAD',
  ADMIN = 'ADMIN'
}

export interface Task {
  id: number;
  title: string;
  description: string;
  status: TaskStatus;
  priority: TaskPriority;
  assignee?: User;
  creator: User;
  dueDate?: string;
  estimatedHours?: number;
  actualHours?: number;
  tags: string[];
  collaborationVersion: number;
  lastEditTimestamp: string;
  createdAt: string;
  updatedAt: string;
}

export enum TaskStatus {
  TODO = 'TODO',
  IN_PROGRESS = 'IN_PROGRESS',
  REVIEW = 'REVIEW',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

export enum TaskPriority {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

export interface Team {
  id: number;
  name: string;
  description: string;
  leader: User;
  members: User[];
  status: TeamStatus;
  requiredSkills: string[];
  createdAt: string;
  updatedAt: string;
}

export enum TeamStatus {
  ACTIVE = 'ACTIVE',
  DISBANDED = 'DISBANDED'
}

export interface Workflow {
  id: number;
  name: string;
  description: string;
  creator: User;
  status: WorkflowStatus;
  type: WorkflowType;
  workflowVersion: string;
  nodes: WorkflowNode[];
  createdAt: string;
  updatedAt: string;
}

export enum WorkflowStatus {
  DRAFT = 'DRAFT',
  PUBLISHED = 'PUBLISHED',
  ARCHIVED = 'ARCHIVED'
}

export enum WorkflowType {
  SEQUENTIAL = 'SEQUENTIAL',
  PARALLEL = 'PARALLEL'
}

export interface WorkflowNode {
  id: number;
  name: string;
  type: NodeType;
  position: { x: number; y: number };
  conditions?: string;
  actions?: string;
  incomingTransitions: WorkflowTransition[];
  outgoingTransitions: WorkflowTransition[];
}

export enum NodeType {
  START = 'START',
  ACTION = 'ACTION',
  DECISION = 'DECISION',
  END = 'END'
}

export interface WorkflowTransition {
  id: number;
  fromNode: WorkflowNode;
  toNode: WorkflowNode;
  condition?: string;
  priority: number;
  automated: boolean;
}

export interface TaskComment {
  id: number;
  content: string;
  author: User;
  task: Task;
  collaborationVersion: number;
  createdAt: string;
  updatedAt: string;
}

export interface CollaborationSession {
  id: string;
  user: User;
  task: Task;
  sessionId: string;
  lastActivity: string;
  cursorPosition?: { x: number; y: number };
  selectionRange?: { start: number; end: number };
  operations: CollaborationOperation[];
}

export interface CollaborationOperation {
  id: number;
  type: OperationType;
  position: number;
  text?: string;
  sequenceNumber: number;
  timestamp: string;
}

export enum OperationType {
  INSERT = 'INSERT',
  DELETE = 'DELETE',
  RETAIN = 'RETAIN'
}

export interface ApiResponse<T> {
  data?: T;
  message?: string;
  error?: string;
  timestamp: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
}

export interface AuthResponse {
  user: User;
  token?: string;
  message: string;
}
