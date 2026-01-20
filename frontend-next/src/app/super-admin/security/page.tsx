"use client";

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Shield, Key, Lock, AlertTriangle } from "lucide-react";

export default function SecurityPage() {
  return (
    <div className="container mx-auto p-6 space-y-6">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Security Settings</h1>
        <p className="text-muted-foreground">
          Manage security policies and audit logs
        </p>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Key className="h-5 w-5" />
              Password Policies
            </CardTitle>
            <CardDescription>Configure password requirements</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex justify-between items-center">
              <span>Minimum password length</span>
              <span className="font-medium">8 characters</span>
            </div>
            <div className="flex justify-between items-center">
              <span>Require special characters</span>
              <span className="font-medium">Yes</span>
            </div>
            <div className="flex justify-between items-center">
              <span>Password expiry</span>
              <span className="font-medium">90 days</span>
            </div>
            <Button variant="outline" className="w-full mt-4">
              Edit Policies
            </Button>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Lock className="h-5 w-5" />
              Session Management
            </CardTitle>
            <CardDescription>Configure session settings</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex justify-between items-center">
              <span>Session timeout</span>
              <span className="font-medium">30 minutes</span>
            </div>
            <div className="flex justify-between items-center">
              <span>Max concurrent sessions</span>
              <span className="font-medium">3</span>
            </div>
            <div className="flex justify-between items-center">
              <span>Remember me duration</span>
              <span className="font-medium">7 days</span>
            </div>
            <Button variant="outline" className="w-full mt-4">
              Edit Settings
            </Button>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Shield className="h-5 w-5" />
              Two-Factor Authentication
            </CardTitle>
            <CardDescription>2FA settings for users</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex justify-between items-center">
              <span>2FA Enabled</span>
              <span className="font-medium">Optional</span>
            </div>
            <div className="flex justify-between items-center">
              <span>Required for Admins</span>
              <span className="font-medium">No</span>
            </div>
            <Button variant="outline" className="w-full mt-4">
              Configure 2FA
            </Button>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <AlertTriangle className="h-5 w-5" />
              Security Alerts
            </CardTitle>
            <CardDescription>Recent security events</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="text-center py-8 text-muted-foreground">
              <p>No security alerts</p>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
