'use client';

import { useEffect, useState } from 'react';
import { jobsApi, Job } from '@/lib/api';
import Link from 'next/link';

export default function JobsPage() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filter, setFilter] = useState<'all' | 'eligible'>('eligible');
  const [search, setSearch] = useState('');

  useEffect(() => {
    loadJobs();
  }, [page, filter]);

  const loadJobs = async () => {
    setIsLoading(true);
    try {
      const response = filter === 'eligible'
        ? await jobsApi.getEligibleJobs(page, 12)
        : await jobsApi.getActiveJobs(page, 12);
      setJobs(response.data.data.content);
      setTotalPages(response.data.data.totalPages);
    } catch (error) {
      console.error('Failed to load jobs:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const filteredJobs = jobs.filter(job =>
    search === '' ||
    job.companyName.toLowerCase().includes(search.toLowerCase()) ||
    job.title.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Available Jobs</h1>
          <p className="text-gray-600">Browse and apply for placement opportunities</p>
        </div>

        <div className="flex items-center gap-2">
          <button
            onClick={() => setFilter('eligible')}
            className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors ${
              filter === 'eligible'
                ? 'bg-blue-600 text-white'
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
            }`}
          >
            Eligible Jobs
          </button>
          <button
            onClick={() => setFilter('all')}
            className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors ${
              filter === 'all'
                ? 'bg-blue-600 text-white'
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
            }`}
          >
            All Jobs
          </button>
        </div>
      </div>

      {/* Search */}
      <div className="relative">
        <svg className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
        </svg>
        <input
          type="text"
          placeholder="Search by company or job title..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        />
      </div>

      {/* Jobs Grid */}
      {isLoading ? (
        <div className="flex items-center justify-center min-h-[400px]">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
        </div>
      ) : filteredJobs.length === 0 ? (
        <div className="text-center py-12">
          <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <h3 className="mt-2 text-sm font-medium text-gray-900">No jobs found</h3>
          <p className="mt-1 text-sm text-gray-500">
            {filter === 'eligible' ? 'No eligible jobs available at the moment' : 'Try adjusting your search'}
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredJobs.map((job) => (
            <JobCard key={job.id} job={job} />
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-2">
          <button
            onClick={() => setPage(p => Math.max(0, p - 1))}
            disabled={page === 0}
            className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            Previous
          </button>
          <span className="text-sm text-gray-600">
            Page {page + 1} of {totalPages}
          </span>
          <button
            onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
            disabled={page >= totalPages - 1}
            className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
}

function JobCard({ job }: { job: Job }) {
  const daysUntilDeadline = job.applicationDeadline
    ? Math.ceil((new Date(job.applicationDeadline).getTime() - Date.now()) / (1000 * 60 * 60 * 24))
    : null;

  return (
    <Link
      href={`/dashboard/jobs/${job.id}`}
      className="block bg-white rounded-xl shadow-sm border border-gray-200 hover:shadow-md hover:border-blue-300 transition-all"
    >
      <div className="p-6">
        <div className="flex items-start justify-between">
          <div className="flex items-center">
            {job.companyLogo ? (
              <img
                src={job.companyLogo}
                alt={job.companyName}
                className="w-12 h-12 rounded-lg object-cover"
              />
            ) : (
              <div className="w-12 h-12 rounded-lg bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center text-white font-bold text-lg">
                {job.companyName.charAt(0)}
              </div>
            )}
            <div className="ml-3">
              <h3 className="font-semibold text-gray-900">{job.title}</h3>
              <p className="text-sm text-gray-600">{job.companyName}</p>
            </div>
          </div>
          {job.hasApplied && (
            <span className="px-2 py-1 text-xs font-medium bg-green-100 text-green-800 rounded">
              Applied
            </span>
          )}
        </div>

        <div className="mt-4 flex flex-wrap gap-2">
          <span className="px-2 py-1 text-xs font-medium bg-blue-100 text-blue-800 rounded">
            {job.jobType}
          </span>
          <span className="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-800 rounded">
            {job.workMode}
          </span>
          {job.location && (
            <span className="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-800 rounded">
              {job.location}
            </span>
          )}
        </div>

        <div className="mt-4 pt-4 border-t border-gray-100">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-gray-500">Package</p>
              <p className="font-semibold text-gray-900">
                ₹{(job.ctcMin / 100000).toFixed(1)}L - ₹{(job.ctcMax / 100000).toFixed(1)}L
              </p>
            </div>
            {daysUntilDeadline !== null && (
              <div className="text-right">
                <p className="text-sm text-gray-500">Deadline</p>
                <p className={`font-semibold ${daysUntilDeadline <= 3 ? 'text-red-600' : 'text-gray-900'}`}>
                  {daysUntilDeadline > 0 ? `${daysUntilDeadline} days` : 'Today'}
                </p>
              </div>
            )}
          </div>
        </div>

        {!job.isEligible && (
          <div className="mt-4 p-2 bg-red-50 rounded-lg">
            <p className="text-xs text-red-600 text-center">Not eligible for this job</p>
          </div>
        )}
      </div>
    </Link>
  );
}
