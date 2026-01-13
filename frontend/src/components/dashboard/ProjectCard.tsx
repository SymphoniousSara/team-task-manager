import { Card, CardContent, CardHeader } from "../ui/card";
import { Progress } from "../ui/progress";
import { Badge } from "../ui/badge";
import { Button } from "../ui/button";
import type { Project } from "../../types";
import { useNavigate } from "react-router-dom";
import { Eye, Edit, Trash2 } from "lucide-react";
import { useState } from "react";

interface ProjectCardProps {
  project: Project;
  onEdit?: (project: Project) => void;
  onDelete?: (projectId: number) => void;
}

export default function ProjectCard({ project, onEdit, onDelete }: ProjectCardProps) {
  const navigate = useNavigate();
  const [isHovered, setIsHovered] = useState(false);

  const stats = project.statistics;
  const totalTasks = stats ? stats.totalTasks : 0;
  const doneTasks = stats ? stats.doneTasks : 0;
  const progress = totalTasks > 0 ? Math.round((doneTasks / totalTasks) * 100) : 0;

  const statusColors = {
    ACTIVE: "bg-green-500/20 text-green-300 border-green-500/50",
    COMPLETED: "bg-blue-500/20 text-blue-300 border-blue-500/50",
    ARCHIVED: "bg-gray-500/20 text-gray-300 border-gray-500/50",
  };

  return (
    <Card
      className="glass-dark border-white/10 hover:border-blue-500/50 transition-all duration-300 group relative overflow-hidden"
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
    >
      {/* Hover glow effect */}
      <div className="absolute inset-0 bg-gradient-to-br from-blue-500/0 via-purple-500/0 to-blue-500/0 group-hover:from-blue-500/5 group-hover:via-purple-500/5 group-hover:to-blue-500/5 transition-all duration-300" />

      <CardHeader className="relative">
        <div className="flex justify-between items-start">
          <div className="flex-1">
            <h3 className="text-lg font-semibold text-white mb-2 group-hover:text-blue-300 transition-colors">
              {project.name}
            </h3>
            <Badge
              className={`${statusColors[project.status as keyof typeof statusColors]} border`}
            >
              {project.status}
            </Badge>
          </div>

          {/* Action buttons - show on hover */}
          <div
            className={`flex gap-1 transition-all duration-300 ${
              isHovered ? "opacity-100" : "opacity-0"
            }`}
          >
            <Button
              size="icon"
              variant="ghost"
              className="h-8 w-8 glass hover:bg-blue-500/20 hover:border-blue-500/50"
              onClick={(e) => {
                e.stopPropagation();
                navigate(`/projects/${project.id}`);
              }}
            >
              <Eye className="h-4 w-4 text-blue-300" />
            </Button>

            {onEdit && (
              <Button
                size="icon"
                variant="ghost"
                className="h-8 w-8 glass hover:bg-purple-500/20 hover:border-purple-500/50"
                onClick={(e) => {
                  e.stopPropagation();
                  onEdit(project);
                }}
              >
                <Edit className="h-4 w-4 text-purple-300" />
              </Button>
            )}

            {onDelete && (
              <Button
                size="icon"
                variant="ghost"
                className="h-8 w-8 glass hover:bg-red-500/20 hover:border-red-500/50"
                onClick={(e) => {
                  e.stopPropagation();
                  onDelete(project.id);
                }}
              >
                <Trash2 className="h-4 w-4 text-red-300" />
              </Button>
            )}
          </div>
        </div>
      </CardHeader>

      <CardContent className="relative cursor-pointer" onClick={() => navigate(`/projects/${project.id}`)}>
        <p className="text-sm text-gray-400 mb-4 line-clamp-2 min-h-[40px]">
          {project.description || "No description"}
        </p>

        {/* Progress bar with glow */}
        <div className="space-y-2">
          <Progress
            value={progress}
            className="h-2 bg-white/5 [&>div]:bg-gradient-to-r [&>div]:from-blue-500 [&>div]:to-purple-500"
          />
          <div className="flex justify-between items-center">
            <span className="text-xs text-gray-400">
              {doneTasks}/{totalTasks} tasks completed
            </span>
            <span className="text-sm font-semibold text-blue-300">{progress}%</span>
          </div>
        </div>

      </CardContent>
    </Card>
  );
}