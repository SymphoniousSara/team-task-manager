import { useParams, useNavigate } from "react-router-dom";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import Layout from "../components/layout/Layout";
import { Button } from "../components/ui/button";
import { Skeleton } from "../components/ui/skeleton";
import { Badge } from "../components/ui/badge";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "../components/ui/dropdown-menu";
import {
  ArrowLeft,
  MoreVertical,
  Edit,
  Archive,
  CheckCircle,
  Plus,
  Calendar,
  GripVertical,
} from "lucide-react";
import { projectsApi } from "../api/projects";
import { tasksApi } from "../api/tasks";
import { useState } from "react";
import CreateTaskModal from "../components/tasks/CreateTaskModal";
import TaskDetailModal from "../components/tasks/TaskDetailModal";
import EditProjectModal from "../components/projects/EditProjectModal";
import { useToast } from "../hooks/use-toast";
import type { DragEndEvent, DragStartEvent } from "@dnd-kit/core";
import {
  DndContext,
  DragOverlay,
  PointerSensor,
  useSensor,
  useSensors,
  closestCorners,
} from "@dnd-kit/core";
import {
  SortableContext,
  verticalListSortingStrategy,
  useSortable,
} from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";

export default function ProjectDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const projectId = parseInt(id || "0");
  const queryClient = useQueryClient();
  const { toast } = useToast();

  // Modals state
  const [showCreateTask, setShowCreateTask] = useState(false);
  const [showEditProject, setShowEditProject] = useState(false);
  const [selectedTask, setSelectedTask] = useState<any>(null);

  // Drag state
  const [activeTask, setActiveTask] = useState<any>(null);

  // Fetch project details
  const { data: project, isLoading: projectLoading } = useQuery({
    queryKey: ["project", projectId],
    queryFn: () => projectsApi.getProject(projectId),
    enabled: !!projectId,
  });

  // Fetch project tasks
  const { data: tasks, isLoading: tasksLoading } = useQuery({
    queryKey: ["project-tasks", projectId],
    queryFn: () => tasksApi.getProjectTasks(projectId),
    enabled: !!projectId,
  });

  // Update task status mutation
  const updateTaskStatusMutation = useMutation({
    mutationFn: ({ taskId, status }: { taskId: number; status: string }) =>
      tasksApi.updateTaskStatus(taskId, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["project-tasks", projectId] });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["my-tasks"] });
      toast({
        title: "Success",
        description: "Task moved successfully",
      });
    },
    onError: () => {
      toast({
        title: "Error",
        description: "Failed to move task",
        variant: "destructive",
      });
    },
  });

  // Archive/Complete project mutation
  const updateProjectStatusMutation = useMutation({
    mutationFn: (status: "ACTIVE" | "COMPLETED" | "ARCHIVED") =>
      projectsApi.updateProject(projectId, { status }),
    onSuccess: () => {
      toast({
        title: "Success",
        description: "Project status updated",
      });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["projects"] });
    },
  });

  // Drag sensors
  const sensors = useSensors(
    useSensor(PointerSensor, {
      activationConstraint: {
        distance: 8, // 8px movement required to start drag
      },
    })
  );

  // Group tasks by status
  const tasksByStatus = {
    TODO: tasks?.filter((t) => t.status === "TODO") || [],
    IN_PROGRESS: tasks?.filter((t) => t.status === "IN_PROGRESS") || [],
    REVIEW: tasks?.filter((t) => t.status === "REVIEW") || [],
    DONE: tasks?.filter((t) => t.status === "DONE") || [],
  };

  const handleDragStart = (event: DragStartEvent) => {
    const { active } = event;
    const task = tasks?.find((t) => t.id === active.id);
    setActiveTask(task);
  };

  const handleDragEnd = (event: DragEndEvent) => {
    const { active, over } = event;

    if (!over) {
      setActiveTask(null);
      return;
    }

    const taskId = active.id as number;
    const newStatus = over.id as string;

    // Find the task
    const task = tasks?.find((t) => t.id === taskId);

    if (task && task.status !== newStatus) {
      // Optimistic update
      queryClient.setQueryData(["project-tasks", projectId], (old: any) => {
        if (!old) return old;
        return old.map((t: any) =>
          t.id === taskId ? { ...t, status: newStatus } : t
        );
      });

      // Update on server
      updateTaskStatusMutation.mutate({ taskId, status: newStatus });
    }

    setActiveTask(null);
  };

  const handleDragCancel = () => {
    setActiveTask(null);
  };

  if (projectLoading) {
    return (
      <Layout>
        <Skeleton className="h-32 mb-8 glass-dark" />
        <div className="grid grid-cols-4 gap-6">
          {Array(4)
            .fill(0)
            .map((_, i) => (
              <Skeleton key={i} className="h-96 glass-dark" />
            ))}
        </div>
      </Layout>
    );
  }

  if (!project) {
    return (
      <Layout>
        <div className="text-center py-12 glass-dark rounded-2xl">
          <p className="text-gray-400 mb-4">Project not found</p>
          <Button
            onClick={() => navigate("/dashboard")}
            className="glass border-blue-500/50 hover:bg-blue-500/20"
          >
            Back to Dashboard
          </Button>
        </div>
      </Layout>
    );
  }

  const statusColors = {
    ACTIVE: "bg-green-500/20 text-green-300 border-green-500/50",
    COMPLETED: "bg-blue-500/20 text-blue-300 border-blue-500/50",
    ARCHIVED: "bg-gray-500/20 text-gray-300 border-gray-500/50",
  };

  return (
    <Layout>
      {/* Back Button */}
      <Button
        variant="ghost"
        onClick={() => navigate("/dashboard")}
        className="mb-6 glass-dark border-white/10 hover:bg-white/10 text-white"
      >
        <ArrowLeft className="w-4 h-4 mr-2" />
        Back to Dashboard
      </Button>

      {/* Project Header */}
      <div className="glass-dark border-white/10 rounded-2xl p-8 mb-8 relative overflow-hidden">
        <div className="absolute inset-0 bg-gradient-to-br from-blue-500/5 via-purple-500/5 to-transparent" />

        <div className="relative">
          <div className="flex justify-between items-start mb-6">
            <div className="flex-1">
              <div className="flex items-center gap-3 mb-3">
                <h1 className="text-4xl font-bold text-white">
                  {project.name}
                </h1>
                <Badge
                  className={`${
                    statusColors[project.status as keyof typeof statusColors]
                  } border`}
                >
                  {project.status}
                </Badge>
              </div>

              {project.description && (
                <p className="text-gray-400 text-lg mb-4">
                  {project.description}
                </p>
              )}
            </div>

            <div className="flex gap-2">
              <Button
                onClick={() => setShowCreateTask(true)}
                className="glass border-blue-500/50 hover:bg-blue-500/20 hover:border-blue-500 text-white"
              >
                <Plus className="w-4 h-4 mr-2" />
                New Task
              </Button>

              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button
                    variant="outline"
                    size="icon"
                    className="glass-dark border-white/20 hover:bg-white/10"
                  >
                    <MoreVertical className="w-4 h-4 text-white" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent
                  align="end"
                  className="glass-dark border-white/20"
                >
                  <DropdownMenuItem
                    onClick={() => setShowEditProject(true)}
                    className="text-white hover:bg-purple-500/20"
                  >
                    <Edit className="w-4 h-4 mr-2" />
                    Edit Project
                  </DropdownMenuItem>

                  <DropdownMenuSeparator className="bg-white/10" />

                  {project.status === "ACTIVE" && (
                    <DropdownMenuItem
                      onClick={() =>
                        updateProjectStatusMutation.mutate("COMPLETED")
                      }
                      className="text-blue-300 hover:bg-blue-500/20"
                    >
                      <CheckCircle className="w-4 h-4 mr-2" />
                      Mark as Completed
                    </DropdownMenuItem>
                  )}

                  {project.status === "COMPLETED" && (
                    <DropdownMenuItem
                      onClick={() =>
                        updateProjectStatusMutation.mutate("ACTIVE")
                      }
                      className="text-green-300 hover:bg-green-500/20"
                    >
                      <CheckCircle className="w-4 h-4 mr-2" />
                      Reopen Project
                    </DropdownMenuItem>
                  )}

                  <DropdownMenuItem
                    onClick={() =>
                      updateProjectStatusMutation.mutate("ARCHIVED")
                    }
                    className="text-red-300 hover:bg-red-500/20"
                  >
                    <Archive className="w-4 h-4 mr-2" />
                    Archive Project
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </div>
          </div>

          {/* Stats Cards */}
          {project.statistics && (
            <div className="grid grid-cols-4 gap-4">
              <div className="glass border-gray-500/30 rounded-xl p-4 bg-gradient-to-br from-gray-500/10 to-transparent">
                <div className="text-3xl font-bold text-white mb-1">
                  {project.statistics.todoTasks}
                </div>
                <div className="text-sm text-gray-400">To Do</div>
              </div>

              <div className="glass border-blue-500/30 rounded-xl p-4 bg-gradient-to-br from-blue-500/10 to-transparent">
                <div className="text-3xl font-bold text-white mb-1">
                  {project.statistics.inProgressTasks}
                </div>
                <div className="text-sm text-gray-400">In Progress</div>
              </div>

              <div className="glass border-amber-500/30 rounded-xl p-4 bg-gradient-to-br from-amber-500/10 to-transparent">
                <div className="text-3xl font-bold text-white mb-1">
                  {project.statistics.reviewTasks}
                </div>
                <div className="text-sm text-gray-400">Review</div>
              </div>

              <div className="glass border-green-500/30 rounded-xl p-4 bg-gradient-to-br from-green-500/10 to-transparent">
                <div className="text-3xl font-bold text-white mb-1">
                  {project.statistics.doneTasks}
                </div>
                <div className="text-sm text-gray-400">Done</div>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Kanban Board with Drag & Drop */}
      <DndContext
        sensors={sensors}
        collisionDetection={closestCorners}
        onDragStart={handleDragStart}
        onDragEnd={handleDragEnd}
        onDragCancel={handleDragCancel}
      >
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
          <KanbanColumn
            id="TODO"
            title="To Do"
            tasks={tasksByStatus.TODO}
            isLoading={tasksLoading}
            color="gray"
            onTaskClick={(task) => setSelectedTask(task)}
          />

          <KanbanColumn
            id="IN_PROGRESS"
            title="In Progress"
            tasks={tasksByStatus.IN_PROGRESS}
            isLoading={tasksLoading}
            color="blue"
            onTaskClick={(task) => setSelectedTask(task)}
          />

          <KanbanColumn
            id="REVIEW"
            title="Review"
            tasks={tasksByStatus.REVIEW}
            isLoading={tasksLoading}
            color="amber"
            onTaskClick={(task) => setSelectedTask(task)}
          />

          <KanbanColumn
            id="DONE"
            title="Done"
            tasks={tasksByStatus.DONE}
            isLoading={tasksLoading}
            color="green"
            onTaskClick={(task) => setSelectedTask(task)}
          />
        </div>

        {/* Drag Overlay */}
        <DragOverlay>
          {activeTask ? <TaskCard task={activeTask} isDragging /> : null}
        </DragOverlay>
      </DndContext>

      {/* Modals */}
      <CreateTaskModal
        open={showCreateTask}
        onOpenChange={setShowCreateTask}
        projectId={projectId}
      />

      <EditProjectModal
        open={showEditProject}
        onOpenChange={setShowEditProject}
        project={project}
      />

      {selectedTask && (
        <TaskDetailModal
          open={!!selectedTask}
          onOpenChange={(open) => !open && setSelectedTask(null)}
          task={selectedTask}
          projectId={projectId}
        />
      )}
    </Layout>
  );
}

// Kanban Column Component with Drop Zone
interface KanbanColumnProps {
  id: string;
  title: string;
  tasks: any[];
  isLoading: boolean;
  color: "gray" | "blue" | "amber" | "green";
  onTaskClick: (task: any) => void;
}

function KanbanColumn({
  id,
  title,
  tasks,
  isLoading,
  color,
  onTaskClick,
}: KanbanColumnProps) {
  const colorClasses = {
    gray: "from-gray-500/10 to-gray-600/5 border-gray-500/30",
    blue: "from-blue-500/10 to-blue-600/5 border-blue-500/30",
    amber: "from-amber-500/10 to-amber-600/5 border-amber-500/30",
    green: "from-green-500/10 to-green-600/5 border-green-500/30",
  };

  const headerColor = {
    gray: "text-gray-300",
    blue: "text-blue-300",
    amber: "text-amber-300",
    green: "text-green-300",
  };

  const { setNodeRef, isOver } = useSortable({
    id: id,
    data: {
      type: "column",
    },
  });

  if (isLoading) {
    return (
      <div className="glass-dark rounded-2xl p-4">
        <Skeleton className="h-8 mb-4 glass" />
        {Array(3)
          .fill(0)
          .map((_, i) => (
            <Skeleton key={i} className="h-32 mb-3 glass" />
          ))}
      </div>
    );
  }

  return (
    <div
      ref={setNodeRef}
      className={`glass-dark rounded-2xl p-4 border bg-gradient-to-br ${
        colorClasses[color]
      } transition-all ${
        isOver
          ? "border-blue-500/70 shadow-[0_0_30px_rgba(59,130,246,0.4)] scale-[1.02]"
          : ""
      }`}
    >
      {/* Column Header */}
      <div className="flex justify-between items-center mb-4">
        <h3 className={`font-semibold ${headerColor[color]}`}>{title}</h3>
        <span className="text-xs glass px-2 py-1 rounded-full text-gray-400 border border-white/10">
          {tasks.length}
        </span>
      </div>

      {/* Tasks */}
      <SortableContext
        items={tasks.map((t) => t.id)}
        strategy={verticalListSortingStrategy}
      >
        <div className="space-y-3 min-h-[500px]">
          {tasks.length === 0 ? (
            <div className="flex items-center justify-center h-32 text-gray-500 text-sm border-2 border-dashed border-white/10 rounded-lg">
              Drop tasks here
            </div>
          ) : (
            tasks.map((task) => (
              <DraggableTaskCard
                key={task.id}
                task={task}
                onClick={() => onTaskClick(task)}
              />
            ))
          )}
        </div>
      </SortableContext>
    </div>
  );
}

// Draggable Task Card
function DraggableTaskCard({
  task,
  onClick,
}: {
  task: any;
  onClick: () => void;
}) {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({
    id: task.id,
    data: {
      type: "task",
      task,
    },
  });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.5 : 1,
  };

  return (
    <div ref={setNodeRef} style={style}>
      <TaskCard
        task={task}
        onClick={onClick}
        dragHandleProps={{ ...attributes, ...listeners }}
      />
    </div>
  );
}

// Task Card Component
interface TaskCardProps {
  task: any;
  onClick?: () => void;
  isDragging?: boolean;
  dragHandleProps?: any;
}

function TaskCard({
  task,
  onClick,
  isDragging,
  dragHandleProps,
}: TaskCardProps) {
  const priorityConfig = {
    HIGH: {
      bg: "bg-red-500/10",
      border: "border-red-500/50",
      text: "text-red-300",
      dot: "bg-red-500",
    },
    MEDIUM: {
      bg: "bg-yellow-500/10",
      border: "border-yellow-500/50",
      text: "text-yellow-300",
      dot: "bg-yellow-500",
    },
    LOW: {
      bg: "bg-green-500/10",
      border: "border-green-500/50",
      text: "text-green-300",
      dot: "bg-green-500",
    },
  };

  const config = priorityConfig[task.priority as keyof typeof priorityConfig];

  return (
    <div
      className={`glass-dark border-white/10 rounded-xl p-4 cursor-pointer hover:border-blue-500/50 transition-all duration-300 group relative overflow-hidden ${
        isDragging
          ? "shadow-[0_0_30px_rgba(59,130,246,0.6)] scale-105 rotate-2"
          : "hover:scale-[1.02]"
      }`}
    >
      {/* Hover gradient */}
      <div className="absolute inset-0 bg-gradient-to-br from-blue-500/0 to-purple-500/0 group-hover:from-blue-500/5 group-hover:to-purple-500/5 transition-all duration-300" />

      <div className="relative">
        {/* Drag Handle */}
        <div className="flex items-start gap-2">
          <div
            {...dragHandleProps}
            className="cursor-grab active:cursor-grabbing text-gray-600 hover:text-blue-400 transition-colors pt-1"
          >
            <GripVertical className="w-5 h-5" />
          </div>

          <div className="flex-1" onClick={onClick}>
            {/* Title */}
            <h4 className="font-medium text-white mb-2 line-clamp-2 group-hover:text-blue-300 transition-colors">
              {task.title}
            </h4>

            {/* Description */}
            {task.description && (
              <p className="text-sm text-gray-400 mb-3 line-clamp-2">
                {task.description}
              </p>
            )}

            {/* Footer */}
            <div className="flex justify-between items-center">
              {/* Priority badge */}
              <div
                className={`flex items-center gap-2 px-2 py-1 rounded-lg border ${config.bg} ${config.border}`}
              >
                <div className={`w-2 h-2 rounded-full ${config.dot}`} />
                <span className={`text-xs font-medium ${config.text}`}>
                  {task.priority}
                </span>
              </div>

              {/* Assignee */}
              {task.assigneeId && (
                <div className="w-8 h-8 rounded-full bg-gradient-to-br from-blue-500 to-purple-500 flex items-center justify-center text-white text-xs font-medium border-2 border-white/20">
                  {task.assigneeId}
                </div>
              )}
            </div>

            {/* Due date */}
            {task.dueDate && (
              <div className="mt-3 pt-3 border-t border-white/5">
                <p className="text-xs text-gray-500 flex items-center gap-1">
                  <Calendar className="w-3 h-3" />
                  {new Date(task.dueDate).toLocaleDateString()}
                </p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
