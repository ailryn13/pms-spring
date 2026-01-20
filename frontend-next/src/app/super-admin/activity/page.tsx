"use client";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Activity, User, LogIn, Settings, Building2 } from "lucide-react";

interface ActivityLog {
  id: number;
  action: string;
  user: string;
  details: string;
  timestamp: string;
  type: "login" | "settings" | "user" | "college";
}

const activityLogs: ActivityLog[] = [
  {
    id: 1,
    action: "User Login",
    user: "superadmin@campusconnect.com",
    details: "Super Admin logged in",
    timestamp: "Just now",
    type: "login",
  },
  {
    id: 2,
    action: "College Created",
    user: "System",
    details: "Test University was registered",
    timestamp: "Today",
    type: "college",
  },
  {
    id: 3,
    action: "User Created",
    user: "System",
    details: "Super Admin account created",
    timestamp: "Today",
    type: "user",
  },
];

const getIcon = (type: ActivityLog["type"]) => {
  switch (type) {
    case "login":
      return <LogIn className="h-4 w-4" />;
    case "settings":
      return <Settings className="h-4 w-4" />;
    case "user":
      return <User className="h-4 w-4" />;
    case "college":
      return <Building2 className="h-4 w-4" />;
    default:
      return <Activity className="h-4 w-4" />;
  }
};

export default function ActivityPage() {
  return (
    <div className="container mx-auto p-6 space-y-6">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Activity Logs</h1>
        <p className="text-muted-foreground">
          Monitor platform activity and user actions
        </p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Activity className="h-5 w-5" />
            Recent Activity
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            {activityLogs.map((log) => (
              <div
                key={log.id}
                className="flex items-start gap-4 p-4 rounded-lg border"
              >
                <div className="h-10 w-10 rounded-full bg-primary/10 flex items-center justify-center">
                  {getIcon(log.type)}
                </div>
                <div className="flex-1">
                  <div className="flex items-center gap-2">
                    <span className="font-medium">{log.action}</span>
                    <Badge variant="outline" className="text-xs">
                      {log.type}
                    </Badge>
                  </div>
                  <p className="text-sm text-muted-foreground">{log.details}</p>
                  <p className="text-xs text-muted-foreground mt-1">
                    by {log.user}
                  </p>
                </div>
                <span className="text-xs text-muted-foreground">
                  {log.timestamp}
                </span>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
