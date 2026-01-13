import { useQuery } from "@tanstack/react-query";
import apiClient from "../api/client";

interface TeamMember {
  id: number;
  name: string;
  email: string;
  profilePictureUrl?: string;
}

export function useTeamMembers(teamId: number) {
  return useQuery({
    queryKey: ["team-members", teamId],
    queryFn: async () => {
      const response = await apiClient.get(`/teams/${teamId}/members`);
      return response.data as TeamMember[];
    },
    enabled: !!teamId,
  });
}