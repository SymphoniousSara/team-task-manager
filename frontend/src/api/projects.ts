import apiTask from "./tasks";
import type {
  Project,
  CreateProjectRequest,
  UpdateProjectRequest,
} from "../types";

export const projectsApi = {
  getProjects: async (teamId?: number): Promise<Project[]> => {
    const params = teamId ? { teamId } : {};
    const response = await apiTask.get("/projects", { params });
    return response.data;
  },

  getProject: async (id: number): Promise<Project> => {
    const response = await apiTask.get(`/projects/${id}`);
    return response.data;
  },

  createProject: async (data: CreateProjectRequest): Promise<Project> => {
    const response = await apiTask.post("/projects", data);
    return response.data;
  },

  updateProject: async (
    id: number,
    data: Partial<UpdateProjectRequest>
  ): Promise<Project> => {
    const response = await apiTask.put(`/projects/${id}`, data);
    return response.data;
  },

  deleteProject: async (id: number): Promise<void> => {
    await apiTask.delete(`/projects/${id}`);
  },
};
