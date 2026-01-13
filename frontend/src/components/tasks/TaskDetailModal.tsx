import { useTeamMembers } from "../../hooks/useTeamMembers";
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
} from "../ui/command";
import { Popover, PopoverContent, PopoverTrigger } from "../ui/popover";
import { Check, ChevronsUpDown, UserPlus, UserMinus } from "lucide-react";
import { cn } from "../../lib/utils";

import { useState, useEffect } from "react";
import { useMutation, useQueryClient, useQuery } from "@tanstack/react-query";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "../ui/dialog";
import { Button } from "../ui/button";
import { Input } from "../ui/input";
import { Label } from "../ui/label";
import { Textarea } from "../ui/textarea";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../ui/select";
import { Separator } from "../ui/separator";
import { Badge } from "../ui/badge";
import { ScrollArea } from "../ui/scroll-area";
import { Avatar, AvatarFallback } from "../ui/avatar";
import { tasksApi } from "../../api/tasks";
import { useToast } from "../../hooks/use-toast";
import { useAuth } from "../../contexts/AuthContext";
import {
  Edit2,
  Trash2,
  Calendar,
  User,
  AlertCircle,
  MessageSquare,
  Send,
  Clock,
} from "lucide-react";

interface TaskDetailModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  task: any;
  projectId: number;
}

export default function TaskDetailModal({
  open,
  onOpenChange,
  task: initialTask,
  projectId,
}: TaskDetailModalProps) {
  const [isEditing, setIsEditing] = useState(false);
  const [title, setTitle] = useState(initialTask.title);
  const [description, setDescription] = useState(initialTask.description || "");
  const [status, setStatus] = useState(initialTask.status);
  const [priority, setPriority] = useState(initialTask.priority);
  const [dueDate, setDueDate] = useState(
    initialTask.dueDate ? initialTask.dueDate.split("T")[0] : ""
  );
  const [commentText, setCommentText] = useState("");
  const [assigneePopoverOpen, setAssigneePopoverOpen] = useState(false);

  const { toast } = useToast();
  const { user } = useAuth();
  const queryClient = useQueryClient();

  // Fetch full task details with comments
  const { data: task } = useQuery({
    queryKey: ["task", initialTask.id],
    queryFn: () => tasksApi.getTaskWithComments(initialTask.id),
    initialData: initialTask,
  });

  // Fetch team members (assuming teamId = 1 for now, you can get this from project)
  const { data: teamMembers } = useTeamMembers(1);

  // Reset form when task changes
  useEffect(() => {
    if (task) {
      setTitle(task.title);
      setDescription(task.description || "");
      setStatus(task.status);
      setPriority(task.priority);
      setDueDate(task.dueDate ? task.dueDate.split("T")[0] : "");
    }
  }, [task]);

  // Update task mutation
  const updateTaskMutation = useMutation({
    mutationFn: (data: any) => tasksApi.updateTask(task.id, data),
    onSuccess: () => {
      toast({
        title: "Success",
        description: "Task updated successfully",
      });
      queryClient.invalidateQueries({ queryKey: ["project-tasks", projectId] });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["task", task.id] });
      queryClient.invalidateQueries({ queryKey: ["my-tasks"] });
      setIsEditing(false);
    },
    onError: (error) => {
      console.error("Failed to update task:", error);
      toast({
        title: "Error",
        description: "Failed to update task",
        variant: "destructive",
      });
    },
  });

  // Delete task mutation
  const deleteTaskMutation = useMutation({
    mutationFn: () => tasksApi.deleteTask(task.id),
    onSuccess: () => {
      toast({
        title: "Success",
        description: "Task deleted successfully",
      });
      queryClient.invalidateQueries({ queryKey: ["project-tasks", projectId] });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["my-tasks"] });
      onOpenChange(false);
    },
  });

  // Quick status change
  const changeStatusMutation = useMutation({
    mutationFn: (newStatus: string) =>
      tasksApi.updateTaskStatus(task.id, newStatus),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["project-tasks", projectId] });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["task", task.id] });
      queryClient.invalidateQueries({ queryKey: ["my-tasks"] });
    },
  });

  // Assign task mutation
  const assignTaskMutation = useMutation({
    mutationFn: (assigneeId: number) =>
      tasksApi.assignTask(task.id, assigneeId),
    onSuccess: () => {
      toast({
        title: "Success",
        description: "Task assigned successfully",
      });
      queryClient.invalidateQueries({ queryKey: ["project-tasks", projectId] });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["task", task.id] });
      queryClient.invalidateQueries({ queryKey: ["my-tasks"] });
      setAssigneePopoverOpen(false);
    },
    onError: (error: any) => {
      toast({
        title: "Error",
        description: error.response?.data?.message || "Failed to assign task",
        variant: "destructive",
      });
    },
  });

  // Unassign task mutation
  const unassignTaskMutation = useMutation({
    mutationFn: () => tasksApi.unassignTask(task.id),
    onSuccess: () => {
      toast({
        title: "Success",
        description: "Task unassigned successfully",
      });
      queryClient.invalidateQueries({ queryKey: ["project-tasks", projectId] });
      queryClient.invalidateQueries({ queryKey: ["project", projectId] });
      queryClient.invalidateQueries({ queryKey: ["task", task.id] });
      queryClient.invalidateQueries({ queryKey: ["my-tasks"] });
    },
    onError: (error: any) => {
      toast({
        title: "Error",
        description: error.response?.data?.message || "Failed to unassign task",
        variant: "destructive",
      });
    },
  });

  const handleSave = () => {
    if (!title.trim()) {
      toast({
        title: "Error",
        description: "Task title is required",
        variant: "destructive",
      });
      return;
    }

    updateTaskMutation.mutate({
      title: title.trim(),
      description: description.trim(),
      status,
      priority,
      dueDate: dueDate || undefined,
    });
  };

  const handleDelete = () => {
    if (confirm("Are you sure you want to delete this task?")) {
      deleteTaskMutation.mutate();
    }
  };

  const handleAddComment = () => {
    if (!commentText.trim()) return;

    toast({
      title: "Coming soon",
      description: "Comments feature will be implemented next",
    });

    setCommentText("");
  };

  const handleAssign = (memberId: number) => {
    assignTaskMutation.mutate(memberId);
  };

  const handleUnassign = () => {
    if (task.status === "IN_PROGRESS") {
      toast({
        title: "Cannot unassign",
        description: "Change task status before unassigning",
        variant: "destructive",
      });
      return;
    }
    unassignTaskMutation.mutate();
  };

  const priorityConfig = {
    HIGH: {
      badge: "bg-red-500/20 text-red-200 border-red-500/50 hover:bg-red-500/30",
      icon: "bg-red-500",
      glow: "shadow-[0_0_20px_rgba(239,68,68,0.3)]",
    },
    MEDIUM: {
      badge:
        "bg-yellow-500/20 text-yellow-200 border-yellow-500/50 hover:bg-yellow-500/30",
      icon: "bg-yellow-500",
      glow: "shadow-[0_0_20px_rgba(234,179,8,0.3)]",
    },
    LOW: {
      badge:
        "bg-green-500/20 text-green-200 border-green-500/50 hover:bg-green-500/30",
      icon: "bg-green-500",
      glow: "shadow-[0_0_20px_rgba(34,197,94,0.3)]",
    },
  };

  const statusConfig = {
    TODO: {
      badge: "bg-gray-500/20 text-gray-200 border-gray-500/50",
      glow: "shadow-[0_0_15px_rgba(107,114,128,0.3)]",
    },
    IN_PROGRESS: {
      badge: "bg-blue-500/20 text-blue-200 border-blue-500/50",
      glow: "shadow-[0_0_15px_rgba(59,130,246,0.3)]",
    },
    REVIEW: {
      badge: "bg-purple-500/20 text-purple-200 border-purple-500/50",
      glow: "shadow-[0_0_15px_rgba(168,85,247,0.3)]",
    },
    DONE: {
      badge: "bg-green-500/20 text-green-200 border-green-500/50",
      glow: "shadow-[0_0_15px_rgba(34,197,94,0.3)]",
    },
  };

  const config = priorityConfig[task.priority as keyof typeof priorityConfig];
  const statusStyle = statusConfig[task.status as keyof typeof statusConfig];

  // Find assigned member
  const assignedMember = teamMembers?.find((m) => m.id === task.assigneeId);

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="glass-dark border-white/30 max-w-4xl max-h-[90vh] overflow-hidden flex flex-col bg-gradient-to-br from-gray-900/95 to-black/95">
        {/* Colored glow at top */}
        <div
          className={`absolute top-0 left-0 right-0 h-1 ${config.icon} ${config.glow}`}
        />

        {/* Header */}
        <DialogHeader className="flex-shrink-0 border-b border-white/10 pb-4">
          <div className="flex justify-between items-start">
            <div className="flex-1">
              {isEditing ? (
                <Input
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  className="text-xl font-semibold bg-white/10 border-white/30 text-white focus:border-blue-500/50"
                />
              ) : (
                <DialogTitle className="text-3xl text-white font-bold">
                  {task.title}
                </DialogTitle>
              )}
            </div>

            <div className="flex gap-2 ml-4">
              {isEditing ? (
                <>
                  <Button
                    size="sm"
                    onClick={handleSave}
                    className="glass border-blue-500/50 hover:bg-blue-500/30 text-blue-200 shadow-[0_0_15px_rgba(59,130,246,0.3)]"
                  >
                    Save Changes
                  </Button>
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => {
                      setIsEditing(false);
                      setTitle(task.title);
                      setDescription(task.description || "");
                      setStatus(task.status);
                      setPriority(task.priority);
                      setDueDate(
                        task.dueDate ? task.dueDate.split("T")[0] : ""
                      );
                    }}
                    className="glass-dark border-white/30 hover:bg-white/10 text-gray-300"
                  >
                    Cancel
                  </Button>
                </>
              ) : (
                <>
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => setIsEditing(true)}
                    className="glass-dark border-blue-500/30 hover:bg-blue-500/20 text-blue-300"
                  >
                    <Edit2 className="w-4 h-4 mr-1" />
                    Edit
                  </Button>
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={handleDelete}
                    className="glass-dark border-red-500/30 hover:bg-red-500/20 text-red-300"
                  >
                    <Trash2 className="w-4 h-4 mr-1" />
                    Delete
                  </Button>
                </>
              )}
            </div>
          </div>

          {/* Status and Priority Badges */}
          <div className="flex gap-3 mt-4">
            <Badge
              className={`${statusStyle.badge} border ${statusStyle.glow} px-3 py-1`}
            >
              {task.status.replace("_", " ")}
            </Badge>
            <Badge
              className={`${config.badge} border ${config.glow} px-3 py-1`}
            >
              <div className={`w-2 h-2 rounded-full ${config.icon} mr-2`} />
              {task.priority} Priority
            </Badge>
          </div>
        </DialogHeader>

        {/* Content - Scrollable */}
        <ScrollArea className="flex-1 pr-4">
          <div className="space-y-6 py-6">
            {/* Quick Actions */}
            <div className="grid grid-cols-2 gap-4">
              {/* Quick Status Change */}
              {!isEditing && (
                <div className="glass-dark rounded-xl p-4 border border-white/20">
                  <Label className="text-gray-300 mb-3 block font-medium">
                    Change Status
                  </Label>
                  <Select
                    value={status}
                    onValueChange={(value) => {
                      setStatus(value);
                      changeStatusMutation.mutate(value);
                    }}
                  >
                    <SelectTrigger className="w-full glass-dark border-white/30 text-white hover:bg-white/10">
                      <SelectValue placeholder="Change status" />
                    </SelectTrigger>
                    <SelectContent className="glass-dark border-white/30">
                      <SelectItem value="TODO">📋 To Do</SelectItem>
                      <SelectItem value="IN_PROGRESS">
                        ⚡ In Progress
                      </SelectItem>
                      <SelectItem value="REVIEW">👀 Review</SelectItem>
                      <SelectItem value="DONE">✅ Done</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              )}

              {/* Assign Task */}
              <div className="glass-dark rounded-xl p-4 border border-white/20">
                <Label className="text-gray-300 mb-3 block font-medium">
                  Assign To
                </Label>
                {task.assigneeId ? (
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <Avatar className="h-8 w-8 border-2 border-blue-500/50">
                        <AvatarFallback className="bg-gradient-to-br from-blue-500 to-purple-500 text-white text-sm">
                          {assignedMember?.name.slice(0, 2).toUpperCase() ||
                            task.assigneeId}
                        </AvatarFallback>
                      </Avatar>
                      <span className="text-white font-medium">
                        {assignedMember?.name || `User #${task.assigneeId}`}
                      </span>
                    </div>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={handleUnassign}
                      className="glass-dark border-red-500/30 hover:bg-red-500/20 text-red-300"
                    >
                      <UserMinus className="w-4 h-4" />
                    </Button>
                  </div>
                ) : (
                  <Popover
                    open={assigneePopoverOpen}
                    onOpenChange={setAssigneePopoverOpen}
                  >
                    <PopoverTrigger asChild>
                      <Button
                        variant="outline"
                        role="combobox"
                        className="w-full glass-dark border-white/30 text-white hover:bg-white/10 justify-between"
                      >
                        <span className="flex items-center gap-2">
                          <UserPlus className="w-4 h-4" />
                          Select member...
                        </span>
                        <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                      </Button>
                    </PopoverTrigger>
                    <PopoverContent className="w-[300px] p-0 glass-dark border-white/30">
                      <Command className="bg-transparent">
                        <CommandInput
                          placeholder="Search members..."
                          className="text-white"
                        />
                        <CommandEmpty>No member found.</CommandEmpty>
                        <CommandGroup>
                          {teamMembers?.map((member) => (
                            <CommandItem
                              key={member.id}
                              value={member.name}
                              onSelect={() => handleAssign(member.id)}
                              className="text-white hover:bg-white/10"
                            >
                              <div className="flex items-center gap-2">
                                <Avatar className="h-6 w-6 border border-blue-500/50">
                                  <AvatarFallback className="bg-gradient-to-br from-blue-500 to-purple-500 text-white text-xs">
                                    {member.name.slice(0, 2).toUpperCase()}
                                  </AvatarFallback>
                                </Avatar>
                                <div>
                                  <div className="font-medium">
                                    {member.name}
                                  </div>
                                  <div className="text-xs text-gray-400">
                                    {member.email}
                                  </div>
                                </div>
                              </div>
                            </CommandItem>
                          ))}
                        </CommandGroup>
                      </Command>
                    </PopoverContent>
                  </Popover>
                )}
              </div>
            </div>

            {/* Description */}
            <div className="glass-dark rounded-xl p-5 border border-white/20">
              <Label className="text-gray-300 mb-3 block font-medium text-base">
                Description
              </Label>
              {isEditing ? (
                <Textarea
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  rows={6}
                  placeholder="Add a detailed description..."
                  className="bg-white/10 border-white/30 text-white placeholder:text-gray-500 resize-none focus:border-blue-500/50"
                />
              ) : (
                <p className="text-gray-200 whitespace-pre-wrap leading-relaxed">
                  {task.description || (
                    <span className="text-gray-500 italic">
                      No description provided
                    </span>
                  )}
                </p>
              )}
            </div>

            {/* Details Grid */}
            <div className="grid grid-cols-2 gap-4">
              {/* Priority */}
              <div className="glass-dark rounded-xl p-5 border border-white/20">
                <Label className="flex items-center gap-2 text-gray-300 mb-3 font-medium">
                  <AlertCircle className="w-5 h-5 text-blue-400" />
                  Priority
                </Label>
                {isEditing ? (
                  <Select value={priority} onValueChange={setPriority}>
                    <SelectTrigger className="glass-dark border-white/30 text-white">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent className="glass-dark border-white/30">
                      <SelectItem value="LOW">🟢 Low</SelectItem>
                      <SelectItem value="MEDIUM">🟡 Medium</SelectItem>
                      <SelectItem value="HIGH">🔴 High</SelectItem>
                    </SelectContent>
                  </Select>
                ) : (
                  <div className="flex items-center gap-2">
                    <div className={`w-3 h-3 rounded-full ${config.icon}`} />
                    <span className="text-lg text-white font-medium">
                      {task.priority}
                    </span>
                  </div>
                )}
              </div>

              {/* Due Date */}
              <div className="glass-dark rounded-xl p-5 border border-white/20">
                <Label className="flex items-center gap-2 text-gray-300 mb-3 font-medium">
                  <Calendar className="w-5 h-5 text-blue-400" />
                  Due Date
                </Label>
                {isEditing ? (
                  <Input
                    type="date"
                    value={dueDate}
                    onChange={(e) => setDueDate(e.target.value)}
                    className="glass-dark border-white/30 text-white"
                  />
                ) : (
                  <p className="text-lg text-white font-medium">
                    {task.dueDate
                      ? new Date(task.dueDate).toLocaleDateString("en-US", {
                          month: "short",
                          day: "numeric",
                          year: "numeric",
                        })
                      : "Not set"}
                  </p>
                )}
              </div>

              {/* Status (when editing) */}
              {isEditing && (
                <div className="glass-dark rounded-xl p-5 border border-white/20">
                  <Label className="text-gray-300 mb-3 block font-medium">
                    Status
                  </Label>
                  <Select value={status} onValueChange={setStatus}>
                    <SelectTrigger className="glass-dark border-white/30 text-white">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent className="glass-dark border-white/30">
                      <SelectItem value="TODO">To Do</SelectItem>
                      <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                      <SelectItem value="REVIEW">Review</SelectItem>
                      <SelectItem value="DONE">Done</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              )}
            </div>

            {/* Comments Section */}
            <div className="glass-dark rounded-xl p-5 border border-white/20">
              <div className="flex items-center gap-2 mb-4">
                <MessageSquare className="w-6 h-6 text-blue-400" />
                <Label className="text-gray-200 text-lg font-semibold">
                  Comments
                </Label>
              </div>

              {/* Add Comment */}
              <div className="flex gap-3 mb-6">
                <Avatar className="h-10 w-10 border-2 border-blue-500/50 flex-shrink-0">
                  <AvatarFallback className="bg-gradient-to-br from-blue-500 to-purple-500 text-white text-sm">
                    {user?.name?.slice(0, 2).toUpperCase()}
                  </AvatarFallback>
                </Avatar>
                <div className="flex-1 flex gap-2">
                  <Input
                    value={commentText}
                    onChange={(e) => setCommentText(e.target.value)}
                    placeholder="Write a comment..."
                    className="glass-dark border-white/30 text-white placeholder:text-gray-500 focus:border-blue-500/50"
                    onKeyPress={(e) => {
                      if (e.key === "Enter" && !e.shiftKey) {
                        e.preventDefault();
                        handleAddComment();
                      }
                    }}
                  />
                  <Button
                    onClick={handleAddComment}
                    size="icon"
                    className="glass border-blue-500/50 hover:bg-blue-500/30 text-blue-300 shadow-[0_0_15px_rgba(59,130,246,0.3)]"
                  >
                    <Send className="w-4 h-4" />
                  </Button>
                </div>
              </div>

              {/* Comments List */}
              <div className="space-y-4">
                {task.comments && task.comments.length > 0 ? (
                  task.comments.map((comment: any) => (
                    <div
                      key={comment.id}
                      className="glass-dark rounded-lg p-4 border border-white/20 hover:border-blue-500/30 transition-colors"
                    >
                      <div className="flex items-start gap-3">
                        <Avatar className="h-9 w-9 border-2 border-purple-500/50 flex-shrink-0">
                          <AvatarFallback className="bg-gradient-to-br from-purple-500 to-pink-500 text-white text-sm">
                            {comment.createdBy}
                          </AvatarFallback>
                        </Avatar>
                        <div className="flex-1">
                          <div className="flex items-center gap-2 mb-2">
                            <span className="text-sm font-semibold text-white">
                              User #{comment.createdBy}
                            </span>
                            <span className="text-xs text-gray-500 flex items-center gap-1">
                              <Clock className="w-3 h-3" />
                              {new Date(comment.createdAt).toLocaleString()}
                            </span>
                          </div>
                          <p className="text-gray-200 leading-relaxed">
                            {comment.text}
                          </p>
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="text-center py-12 border-2 border-dashed border-white/10 rounded-lg">
                    <MessageSquare className="w-12 h-12 text-gray-600 mx-auto mb-3" />
                    <p className="text-gray-400">No comments yet</p>
                    <p className="text-gray-500 text-sm">
                      Be the first to comment!
                    </p>
                  </div>
                )}
              </div>
            </div>

            {/* Metadata */}
            <div className="glass-dark rounded-lg p-4 border border-white/10">
              <div className="text-sm text-gray-400 space-y-1">
                <p>
                  <span className="text-gray-500">Created:</span>{" "}
                  {new Date(task.createdAt).toLocaleString()}
                </p>
                {task.updatedAt && task.updatedAt !== task.createdAt && (
                  <p>
                    <span className="text-gray-500">Last updated:</span>{" "}
                    {new Date(task.updatedAt).toLocaleString()}
                  </p>
                )}
              </div>
            </div>
          </div>
        </ScrollArea>
      </DialogContent>
    </Dialog>
  );
}
