"use client";

import { KeyRound, LogOut, Moon, Sun } from "lucide-react";
import { FormEvent, useState } from "react";
import { useTheme } from "next-themes";
import { useQueryClient } from "@tanstack/react-query";

import { ModeToggle } from "@/components/ui/mode-toggle";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { Switch } from "@/components/ui/switch";
import { useCurrentUser, useLogout } from "@/hooks/use-auth";
import { api, ApiError } from "@/lib/api";
import { queryKeys } from "@/lib/query-keys";

export function SettingsDashboard() {
  const { data: user } = useCurrentUser();
  const logout = useLogout();
  const queryClient = useQueryClient();
  const { theme, setTheme, resolvedTheme } = useTheme();
  const isDark = resolvedTheme === "dark";
  const [githubToken, setGithubToken] = useState("");
  const [tokenMessage, setTokenMessage] = useState("");
  const [tokenError, setTokenError] = useState("");
  const [savingToken, setSavingToken] = useState(false);

  async function saveToken(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSavingToken(true);
    setTokenMessage("");
    setTokenError("");
    try {
      const updatedUser = await api.saveGithubToken(githubToken);
      queryClient.setQueryData(queryKeys.auth.me(), updatedUser);
      setGithubToken("");
      setTokenMessage("GitHub token saved securely.");
    } catch (error) {
      setTokenError(error instanceof ApiError ? error.message : "Could not save the token.");
    } finally {
      setSavingToken(false);
    }
  }

  return (
    <div className="mx-auto flex w-full max-w-3xl flex-1 flex-col gap-6 p-4 md:p-6">
      <Card>
        <CardHeader>
          <CardTitle>Profile</CardTitle>
          <CardDescription>Your local DevPilot account and repository connection.</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex items-center gap-4">
            <Avatar className="size-14 rounded-xl">
              <AvatarImage
                src={user?.avatarUrl ?? undefined}
                alt={user?.displayName}
              />
              <AvatarFallback className="rounded-xl">
                {(user?.displayName ?? "DP").slice(0, 2).toUpperCase()}
              </AvatarFallback>
            </Avatar>
            <div className="min-w-0">
              <p className="truncate font-medium">{user?.displayName}</p>
              <p className="truncate text-sm text-muted-foreground">@{user?.username}</p>
            </div>
          </div>

          <Separator />

          <div className="grid gap-3 text-sm">
            <div className="flex items-center justify-between gap-3">
              <span className="text-muted-foreground">Display name</span>
              <span className="font-medium">{user?.displayName ?? "—"}</span>
            </div>
            <div className="flex items-center justify-between gap-3">
              <span className="text-muted-foreground">Username</span>
              <span className="font-medium">@{user?.username ?? "—"}</span>
            </div>
            <div className="flex items-center justify-between gap-3">
              <span className="text-muted-foreground">Sign-in method</span>
              <span className="inline-flex items-center gap-1.5 font-medium">
                <KeyRound className="size-4" />
                Local password
              </span>
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>GitHub connection</CardTitle>
          <CardDescription>
            {user?.githubConnected
              ? "A GitHub token is connected to this account. Saving another token replaces it."
              : "Connect a fine-grained GitHub token to browse and index your repositories."}
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form className="space-y-3" onSubmit={saveToken}>
            <Label htmlFor="github-token">Personal access token</Label>
            <input
              id="github-token"
              type="password"
              autoComplete="new-password"
              required
              value={githubToken}
              onChange={(event) => setGithubToken(event.target.value)}
              placeholder="github_pat_…"
              className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm"
            />
            <p className="text-xs text-muted-foreground">
              Grant repository metadata and contents read access. The token is encrypted before it is stored.
            </p>
            {tokenMessage && <p role="status" className="text-sm text-green-600">{tokenMessage}</p>}
            {tokenError && <p role="alert" className="text-sm text-destructive">{tokenError}</p>}
            <Button type="submit" disabled={savingToken || !githubToken.trim()}>
              {savingToken ? "Saving…" : "Save GitHub token"}
            </Button>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Appearance</CardTitle>
          <CardDescription>
            Customize how DevPilot looks on your device.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex items-center justify-between gap-4">
            <div className="space-y-1">
              <Label htmlFor="dark-mode">Dark mode</Label>
              <p className="text-sm text-muted-foreground">
                Switch between light and dark themes.
              </p>
            </div>
            <div className="flex items-center gap-3">
              <Sun className="size-4 text-muted-foreground" />
              <Switch
                id="dark-mode"
                checked={isDark}
                onCheckedChange={(checked) =>
                  setTheme(checked ? "dark" : "light")
                }
              />
              <Moon className="size-4 text-muted-foreground" />
            </div>
          </div>

          <Separator />

          <div className="flex items-center justify-between gap-4">
            <div className="space-y-1">
              <Label>Theme selector</Label>
              <p className="text-sm text-muted-foreground">
                Current theme: {theme ?? "system"}
              </p>
            </div>
            <ModeToggle />
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Account actions</CardTitle>
          <CardDescription>
            Manage your session and connected workspace.
          </CardDescription>
        </CardHeader>
        <CardContent className="flex flex-col gap-3 sm:flex-row">
          <p className="self-center text-sm text-muted-foreground">Your repositories and token belong to this account.</p>
          <Button
            variant="destructive"
            className="justify-start"
            onClick={() => logout.mutate()}
            disabled={logout.isPending}
          >
            <LogOut data-icon="inline-start" />
            Log out
          </Button>
        </CardContent>
      </Card>
    </div>
  );
}
