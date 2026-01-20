'use client';

import { useEffect, useState } from 'react';
import { adminApi, PlacementAnalytics } from '@/lib/api';

export default function AdminAnalyticsPage() {
  const [analytics, setAnalytics] = useState<PlacementAnalytics | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [selectedBatchYear, setSelectedBatchYear] = useState<number | undefined>();

  useEffect(() => {
    loadAnalytics();
  }, [selectedBatchYear]);

  const loadAnalytics = async () => {
    setIsLoading(true);
    try {
      const response = await adminApi.getAnalytics(selectedBatchYear);
      setAnalytics(response.data.data);
    } catch (error) {
      console.error('Failed to load analytics:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const currentYear = new Date().getFullYear();
  const batchYears = [currentYear, currentYear + 1, currentYear + 2, currentYear + 3];

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-[400px]">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Placement Analytics</h1>
          <p className="text-gray-600">Overview of placement statistics and trends</p>
        </div>

        <select
          value={selectedBatchYear || ''}
          onChange={(e) => setSelectedBatchYear(e.target.value ? Number(e.target.value) : undefined)}
          className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">All Batches</option>
          {batchYears.map((year) => (
            <option key={year} value={year}>Batch {year}</option>
          ))}
        </select>
      </div>

      {analytics && (
        <>
          {/* Overview Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard
              title="Total Students"
              value={analytics.overview.totalStudents.toString()}
              icon="👥"
              color="blue"
            />
            <StatCard
              title="Placed Students"
              value={analytics.overview.placedStudents.toString()}
              subtitle={`${analytics.overview.placementPercentage.toFixed(1)}% placement rate`}
              icon="🎯"
              color="green"
            />
            <StatCard
              title="Average CTC"
              value={`₹${(analytics.overview.averageCtc / 100000).toFixed(2)}L`}
              icon="💰"
              color="yellow"
            />
            <StatCard
              title="Highest CTC"
              value={`₹${(analytics.overview.highestCtc / 100000).toFixed(2)}L`}
              icon="🏆"
              color="purple"
            />
          </div>

          {/* Department-wise Statistics */}
          <div className="bg-white rounded-xl shadow-sm p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Department-wise Placements</h2>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Department</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Total</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Placed</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Rate</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Avg CTC</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {analytics.departmentStats.map((dept) => (
                    <tr key={dept.department}>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {dept.department}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {dept.totalStudents}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {dept.placedStudents}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex items-center">
                          <div className="w-16 bg-gray-200 rounded-full h-2 mr-2">
                            <div
                              className="bg-blue-600 h-2 rounded-full"
                              style={{ width: `${dept.placementPercentage}%` }}
                            />
                          </div>
                          <span className="text-sm text-gray-500">{dept.placementPercentage.toFixed(1)}%</span>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        ₹{(dept.averageCtc / 100000).toFixed(2)}L
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          {/* Top Companies */}
          <div className="bg-white rounded-xl shadow-sm p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Top Recruiting Companies</h2>
            <div className="space-y-4">
              {analytics.topCompanies.map((company, index) => (
                <div key={company.companyName} className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                  <div className="flex items-center">
                    <span className="w-8 h-8 flex items-center justify-center bg-blue-100 text-blue-600 rounded-full font-semibold text-sm">
                      {index + 1}
                    </span>
                    <div className="ml-4">
                      <h3 className="font-medium text-gray-900">{company.companyName}</h3>
                      <p className="text-sm text-gray-500">{company.totalOffers} offers</p>
                    </div>
                  </div>
                  <div className="text-right">
                    <p className="font-medium text-gray-900">
                      ₹{(company.minCtc / 100000).toFixed(1)}L - ₹{(company.maxCtc / 100000).toFixed(1)}L
                    </p>
                    <p className="text-sm text-gray-500">CTC Range</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </>
      )}
    </div>
  );
}

function StatCard({ title, value, subtitle, icon, color }: {
  title: string;
  value: string;
  subtitle?: string;
  icon: string;
  color: string;
}) {
  const colorClasses = {
    blue: 'bg-blue-50 text-blue-600',
    green: 'bg-green-50 text-green-600',
    yellow: 'bg-yellow-50 text-yellow-600',
    purple: 'bg-purple-50 text-purple-600',
  };

  return (
    <div className="bg-white rounded-xl shadow-sm p-6">
      <div className="flex items-center">
        <div className={`w-12 h-12 rounded-lg flex items-center justify-center text-2xl ${colorClasses[color as keyof typeof colorClasses]}`}>
          {icon}
        </div>
        <div className="ml-4">
          <p className="text-sm font-medium text-gray-500">{title}</p>
          <p className="text-2xl font-semibold text-gray-900">{value}</p>
          {subtitle && <p className="text-xs text-gray-500 mt-1">{subtitle}</p>}
        </div>
      </div>
    </div>
  );
}
