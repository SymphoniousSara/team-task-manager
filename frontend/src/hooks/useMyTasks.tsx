import { useQuery } from '@tanstack/react-query';
import { tasksApi } from '../api/tasks';

export function useMyTasks() {
  return useQuery({
    queryKey: ['my-tasks'],
    queryFn: () => tasksApi.getMyTasks(),
  });
}