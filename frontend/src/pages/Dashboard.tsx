import { useState } from "react";
import { useAuth } from "../contexts/AuthContext";
import { useProjects } from "../hooks/useProjects";
import { useMyTasks } from "../hooks/useMyTasks";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import Layout from "../components/layout/Layout";
import StatCard from "../components/dashboard/StatCard";
import ProjectCard from "../components/dashboard/ProjectCard";
import CreateProjectModal from "../components/projects/CreateProjectModal";
import EditProjectModal from "../components/projects/EditProjectModal";
import { Button } from "../components/ui/button";
import { Skeleton } from "../components/ui/skeleton";
import { Plus } from "lucide-react";
import { projectsApi } from "../api/projects";
import { useToast } from "../hooks/use-toast";
import type { Project } from "../types";

export default function Dashboard() {
  const { user } = useAuth();
  const { data: projects, isLoading: projectsLoading } = useProjects();
  const { data: myTasks, isLoading: tasksLoading } = useMyTasks();
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [editingProject, setEditingProject] = useState<Project | null>(null);
  
  const { toast } = useToast();
  const queryClient = useQueryClient();

  // Calculate real-time task stats
  const taskStats = myTasks?.reduce(
    (acc, task) => {
      const status = task.status.toLowerCase();
      if (status in acc) {
        acc[status as keyof typeof acc]++;
      }
      return acc;
    },
    { todo: 0, in_progress: 0, review: 0, done: 0 }
  ) || { todo: 0, in_progress: 0, review: 0, done: 0 };

  // Delete project mutation
  const deleteProjectMutation = useMutation({
    mutationFn: projectsApi.deleteProject,
    onSuccess: () => {
      toast({
        title: "Success",
        description: "Project deleted successfully",
      });
      queryClient.invalidateQueries({ queryKey: ["projects"] });
    },
    onError: () => {
      toast({
        title: "Error",
        description: "Failed to delete project",
        variant: "destructive",
      });
    },
  });

  const handleEdit = (project: Project) => {
    setEditingProject(project);
    setShowEditModal(true);
  };

  const handleDelete = (projectId: number) => {
    if (confirm("Are you sure you want to delete this project?")) {
      deleteProjectMutation.mutate(projectId);
    }
  };

  return (
    <Layout>
      {/* Welcome Section */}
      <div className="mb-8">
        <h1 className="text-4xl font-bold text-white mb-2">
          Welcome back, {user?.name?.split(" ")[0]}! 
        </h1>
        <p className="text-gray-400">
          Here's what's happening with your projects today.
        </p>
      </div>

      {/* Stats Cards - Real-time */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        {tasksLoading ? (
          Array(4)
            .fill(0)
            .map((_, i) => <Skeleton key={i} className="h-32 glass-dark" />)
        ) : (
          <>
            <StatCard label="To Do" value={taskStats.todo} color="gray" />
            <StatCard label="In Progress" value={taskStats.in_progress} color="blue" />
            <StatCard label="Review" value={taskStats.review} color="amber" />
            <StatCard label="Done" value={taskStats.done} color="green" />
          </>
        )}
      </div>

      {/* Projects Section */}
      <div className="mb-6 flex justify-between items-center">
        <h2 className="text-2xl font-bold text-white">Your Projects</h2>
        <Button
          onClick={() => setShowCreateModal(true)}
          className="glass-dark border-blue-500/50 hover:bg-blue-500/20 hover:border-blue-500 text-white"
        >
          <Plus className="w-4 h-4 mr-2" />
          New Project
        </Button>
      </div>

      {/* Projects Grid */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {projectsLoading ? (
          Array(3)
            .fill(0)
            .map((_, i) => <Skeleton key={i} className="h-64 glass-dark" />)
        ) : projects && projects.length > 0 ? (
          projects.map((project) => (
            <ProjectCard
              key={project.id}
              project={project}
              onEdit={handleEdit}
              onDelete={handleDelete}
            />
          ))
        ) : (
          <div className="col-span-3 text-center py-16 glass-dark rounded-2xl border border-dashed border-white/20">
            <p className="text-gray-400 mb-4">No projects yet</p>
            <Button
              onClick={() => setShowCreateModal(true)}
              className="glass border-blue-500/50 hover:bg-blue-500/20"
            >
              <Plus className="w-4 h-4 mr-2" />
              Create your first project
            </Button>
          </div>
        )}
      </div>

      {/* Modals */}
      <CreateProjectModal open={showCreateModal} onOpenChange={setShowCreateModal} />

      {editingProject && (
        <EditProjectModal
          open={showEditModal}
          onOpenChange={setShowEditModal}
          project={editingProject}
        />
      )}
    </Layout>
  );
}