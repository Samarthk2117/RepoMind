"use client";

import { FormEvent, useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";

import { BrandMark } from "@/components/layout/app-shell";
import { ModeToggle } from "@/components/ui/mode-toggle";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Spinner } from "@/components/ui/spinner";
import { api, ApiError } from "@/lib/api";
import { setAuthCookie, useCurrentUser } from "@/hooks/use-auth";
import { queryKeys } from "@/lib/query-keys";

export default function RegisterPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const { data: user, isLoading } = useCurrentUser();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!isLoading && user) router.replace("/dashboard");
  }, [user, isLoading, router]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSubmitting(true);
    setError("");
    try {
      const signedInUser = await api.register(username, password);
      setAuthCookie(true);
      queryClient.setQueryData(queryKeys.auth.me(), signedInUser);
      router.replace("/dashboard/settings");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create your account. Check that the backend is running.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="relative flex min-h-svh flex-col overflow-hidden bg-background">
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_at_top,oklch(from_var(--primary)_l_c_h/0.1),transparent_55%)]" />
      <header className="relative z-10 flex h-14 items-center justify-between px-4">
        <Link href="/"><BrandMark /></Link>
        <ModeToggle />
      </header>
      <main className="relative z-10 flex flex-1 items-center justify-center px-4 py-10">
        <Card className="w-full max-w-sm border-border/70 bg-card/90 shadow-lg shadow-foreground/5 backdrop-blur-xl">
          <CardHeader className="space-y-4 text-center">
            <div className="mx-auto flex size-12 items-center justify-center rounded-2xl bg-foreground text-background"><BrandMark /></div>
            <div className="space-y-1">
              <CardTitle className="text-xl">Create your account</CardTitle>
              <CardDescription>Choose a username and a strong password.</CardDescription>
            </div>
          </CardHeader>
          <CardContent>
            <form className="space-y-4" onSubmit={handleSubmit}>
              <label className="block space-y-2 text-left text-sm font-medium">
                Username
                <input autoComplete="username" minLength={3} maxLength={32} required value={username} onChange={(e) => setUsername(e.target.value)} className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm" />
                <span className="block text-xs font-normal text-muted-foreground">3–32 letters, numbers, dots, underscores, or hyphens.</span>
              </label>
              <label className="block space-y-2 text-left text-sm font-medium">
                Password
                <input type="password" autoComplete="new-password" minLength={12} maxLength={72} required value={password} onChange={(e) => setPassword(e.target.value)} className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm" />
                <span className="block text-xs font-normal text-muted-foreground">Use at least 12 characters.</span>
              </label>
              {error && <p role="alert" className="text-sm text-destructive">{error}</p>}
              <Button type="submit" size="lg" className="w-full" disabled={submitting}>
                {submitting && <Spinner className="mr-2 size-4" />}
                Create account
              </Button>
              <p className="text-center text-sm text-muted-foreground">
                Already registered?{" "}
                <Link href="/login" className="font-medium text-foreground underline-offset-4 hover:underline">Sign in</Link>
              </p>
            </form>
          </CardContent>
        </Card>
      </main>
    </div>
  );
}
