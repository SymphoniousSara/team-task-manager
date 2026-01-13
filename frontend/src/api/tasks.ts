import axios from "axios";
import type { Task } from "../types";
import type { CreateTaskRequest } from "../types";

const apiTask = axios.create({
  baseURL: "http://localhost:8082/api",
  headers: {
    "Content-Type": "application/json",
  },
  withCredentials: true,
});

export default apiTask;

export const tasksApi = {
  getMyTasks: async (): Promise<Task[]> => {
    const response = await apiTask.get("/tasks/my-tasks");
    return response.data;
  },

  getProjectTasks: async (projectId: number): Promise<Task[]> => {
    const response = await apiTask.get("/tasks", {
      params: { projectId },
    });
    return response.data;
  },
  // Get single task with comments
  getTaskWithComments: async (id: number): Promise<Task> => {
    const response = await apiTask.get(`/tasks/${id}/with-comments`);
    return response.data;
  },

  // Create task
  createTask: async (data: CreateTaskRequest): Promise<Task> => {
    const response = await apiTask.post('/tasks', data);
    return response.data;
  },

  // Update task
  updateTask: async (id: number, data: Partial<CreateTaskRequest>): Promise<Task> => {
    const response = await apiTask.put(`/tasks/${id}`, data);
    return response.data;
  },

  // Update task status
  updateTaskStatus: async (id: number, status: string): Promise<Task> => {
    const response = await apiTask.patch(`/tasks/${id}/status`, null, {
      params: { status }
    });
    return response.data;
  },

  // Assign task
  assignTask: async (id: number, assigneeId: number): Promise<Task> => {
    const response = await apiTask.patch(`/tasks/${id}/assign`, null, {
      params: { assigneeId }
    });
    return response.data;
  },

  // Unassign task
  unassignTask: async (id: number): Promise<Task> => {
    const response = await apiTask.patch(`/tasks/${id}/unassign`);
    return response.data;
  },


  // Delete task
  deleteTask: async (id: number): Promise<void> => {
    await apiTask.delete(`/tasks/${id}`);
  },
};
