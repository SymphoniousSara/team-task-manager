import { useQuery } from '@tanstack/react-query';
import { projectsApi } from '../api/projects';

export function useProjects(teamId?: number) {
  return useQuery({
    queryKey: ['projects', teamId],
    queryFn: () => projectsApi.getProjects(teamId),
  });
}