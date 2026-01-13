import { Card, CardContent } from "../ui/card";
import type { LucideIcon } from "lucide-react";

interface StatCardProps {
  label: string;
  value: number;
  color: string;
  icon?: LucideIcon;
}

export default function StatCard({ label, value, color }: StatCardProps) {
  const colorClasses = {
    gray: "from-gray-500/20 to-gray-600/20 border-gray-500/30",
    blue: "from-blue-500/20 to-blue-600/20 border-blue-500/30",
    amber: "from-amber-500/20 to-amber-600/20 border-amber-500/30",
    green: "from-green-500/20 to-green-600/20 border-green-500/30",
  }[color];

  const textColor = {
    gray: "text-gray-300",
    blue: "text-blue-300",
    amber: "text-amber-300",
    green: "text-green-300",
  }[color];

  return (
    <Card className={`glass-dark border ${colorClasses} hover:scale-105 transition-all duration-300`}>
      <CardContent className="pt-6">
        <div className="flex flex-col items-center">
          <div className="text-5xl font-bold text-white mb-2">{value}</div>
          <p className={`text-sm font-medium ${textColor}`}>{label}</p>
        </div>
      </CardContent>
    </Card>
  );
}