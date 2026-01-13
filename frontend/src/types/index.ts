export interface User {
    id: number;
    name: string;
    email: string;
    pictureUrl?: string;
}

export interface Project {
    id: number;
    name: string;
    description?: string;
    teamId: number;
    status: 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
    createdBy: User;
    createdAt: Date;
    updatedAt: Date;
    statistics?: ProjectStatistics;
}

export interface ProjectStatistics {
    totalTasks: number;
    todoTasks: number;
    inProgressTasks: number;
    reviewTasks: number;
    doneTasks: number;
    overdueTasks: number;
}

export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'REVIEW' | 'DONE';
export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface Task {
    id: number;
    title: string;
    description: string;
    status: TaskStatus;
    priority: TaskPriority;
    projectId: number;
    assignee?: User;
    createdBy: User;
    dueDate?: Date;
    createdAt: Date;
    updatedAt: Date;
}

export interface Comment {
    id: number;
    content: string;
    taskId: number;
    createdBy: User;
    createdAt: Date;
    updatedAt: Date;
}

// Create/Update DTOs - Figure these will be used in API requests

export interface CreateProjectRequest {
    name: string;
    description?: string;
    teamId: number;
}

export interface UpdateProjectRequest {
    id: number;
    name?: string;
    description?: string;
    status?: 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
}

export interface CreateTaskRequest {
    projectId: number;
    title: string;
    description: string;
    priority: TaskPriority;
    assigneeId?: number;
    dueDate?: Date;
}

export interface CreateCommentRequest {
    content: string;
}