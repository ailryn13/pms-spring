import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { GraduationCap, Briefcase, Users, Shield, ArrowRight } from 'lucide-react';

export default function HomePage() {
  return (
    <div className="min-h-screen bg-gradient-to-b from-blue-50 to-white">
      {/* Header */}
      <header className="container mx-auto px-4 py-6">
        <nav className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <GraduationCap className="h-8 w-8 text-primary" />
            <span className="text-2xl font-bold text-primary">CampusConnect</span>
          </div>
          <div className="flex items-center gap-4">
            <Link href="/login">
              <Button variant="ghost">Login</Button>
            </Link>
            <Link href="/register">
              <Button>Get Started</Button>
            </Link>
          </div>
        </nav>
      </header>

      {/* Hero Section */}
      <main className="container mx-auto px-4 py-20">
        <div className="text-center max-w-4xl mx-auto">
          <h1 className="text-5xl font-bold text-gray-900 mb-6">
            Transform Your Campus Placements
          </h1>
          <p className="text-xl text-gray-600 mb-8">
            A comprehensive placement management system that connects students with their dream
            careers. Streamline applications, track progress, and achieve placement success.
          </p>
          <div className="flex justify-center gap-4">
            <Link href="/login">
              <Button size="lg" className="gap-2">
                Start Now <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
            <Link href="#features">
              <Button size="lg" variant="outline">
                Learn More
              </Button>
            </Link>
          </div>
        </div>

        {/* Features Grid */}
        <section id="features" className="mt-32">
          <h2 className="text-3xl font-bold text-center mb-12">Why CampusConnect?</h2>
          <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-8">
            <FeatureCard
              icon={<GraduationCap className="h-8 w-8" />}
              title="For Students"
              description="Create profiles, apply to jobs with one click, track applications, and get placed."
            />
            <FeatureCard
              icon={<Users className="h-8 w-8" />}
              title="For Moderators"
              description="Verify student profiles, manage applications, and coordinate placement drives."
            />
            <FeatureCard
              icon={<Briefcase className="h-8 w-8" />}
              title="For Admins"
              description="Post jobs, set eligibility criteria, manage drives, and view analytics."
            />
            <FeatureCard
              icon={<Shield className="h-8 w-8" />}
              title="Multi-Tenant"
              description="Secure data isolation between colleges with role-based access control."
            />
          </div>
        </section>

        {/* Stats Section */}
        <section className="mt-32 bg-primary/5 rounded-2xl p-12">
          <div className="grid md:grid-cols-4 gap-8 text-center">
            <StatCard number="10,000+" label="Students Placed" />
            <StatCard number="500+" label="Partner Companies" />
            <StatCard number="100+" label="Colleges" />
            <StatCard number="99.9%" label="Uptime" />
          </div>
        </section>
      </main>

      {/* Footer */}
      <footer className="container mx-auto px-4 py-12 mt-20 border-t">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <GraduationCap className="h-6 w-6 text-primary" />
            <span className="font-semibold text-primary">CampusConnect</span>
          </div>
          <p className="text-sm text-gray-500">
            © {new Date().getFullYear()} CampusConnect. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  );
}

function FeatureCard({
  icon,
  title,
  description,
}: {
  icon: React.ReactNode;
  title: string;
  description: string;
}) {
  return (
    <div className="bg-white p-6 rounded-xl shadow-sm border hover:shadow-md transition-shadow">
      <div className="text-primary mb-4">{icon}</div>
      <h3 className="text-lg font-semibold mb-2">{title}</h3>
      <p className="text-gray-600 text-sm">{description}</p>
    </div>
  );
}

function StatCard({ number, label }: { number: string; label: string }) {
  return (
    <div>
      <div className="text-4xl font-bold text-primary">{number}</div>
      <div className="text-gray-600 mt-1">{label}</div>
    </div>
  );
}
