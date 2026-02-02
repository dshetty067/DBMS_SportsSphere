import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend 
} from "recharts";
import { Calendar, TrendingUp, Users, CheckSquare, Layers } from "lucide-react";
import Navbar from "../Navbar";
import Footer from "../Footer";

const FacilityReport = () => {
  const { facilityId } = useParams();
  const token = localStorage.getItem("token");
  
  const [weekly, setWeekly] = useState(null);
  const [monthly, setMonthly] = useState(null);
  const [yearly, setYearly] = useState(null);

  useEffect(() => {
    const headers = { Authorization: `Bearer ${token}` };
    const apiBase = `http://localhost:8080/api/reports/facility/${facilityId}`;

    axios.get(`${apiBase}/weekly`, { headers }).then(res => setWeekly(res.data));
    axios.get(`${apiBase}/monthly`, { headers }).then(res => setMonthly(res.data));
    axios.get(`${apiBase}/yearly`, { headers }).then(res => setYearly(res.data));
  }, [facilityId, token]);

  if (!weekly || !monthly || !yearly) return <div className="p-20 text-center">Loading Analytics...</div>;

  // Data for Utilization Chart
  const chartData = [
    { name: "Weekly", booked: weekly.bookedSlots, total: weekly.totalSlots, available: weekly.availableSlots },
    { name: "Monthly", booked: monthly.bookedSlots, total: monthly.totalSlots, available: monthly.availableSlots },
    { name: "Yearly", booked: yearly.bookedSlots, total: yearly.totalSlots, available: yearly.availableSlots }
  ];

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <div className="container mx-auto px-4 pt-28 pb-12">
        
        <div className="flex justify-between items-end mb-8">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 flex items-center gap-2">
              <TrendingUp className="text-blue-600" /> Facility Analytics
            </h1>
            <p className="text-gray-500">Comprehensive capacity and revenue breakdown</p>
          </div>
            <div className="text-right">

             <span className="bg-blue-600 text-white px-4 py-2 rounded-full text-sm font-semibold shadow-lg">

                Year 2026

             </span>

          </div>
        </div>
        

        {/* Enhanced KPI Cards */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
          <StatCard 
            period="Weekly" 
            data={weekly} 
            icon={<Calendar className="text-blue-600" />} 
          />
          <StatCard 
            period="Monthly" 
            data={monthly} 
            icon={<CheckSquare className="text-indigo-600" />} 
          />
          <StatCard 
            period="Yearly" 
            data={yearly} 
            icon={<Layers className="text-green-600" />} 
            isPrimary 
          />
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Utilization Bar Chart */}
          <div className="lg:col-span-2 bg-white p-8 rounded-2xl shadow-sm border border-gray-100">
            <h3 className="font-bold text-gray-800 mb-6 italic">Slot Utilization: Booked vs. Total Capacity</h3>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f0f0f0" />
                  <XAxis dataKey="name" />
                  <YAxis />
                  <Tooltip cursor={{fill: '#f8fafc'}} />
                  <Legend />
                  <Bar dataKey="total" name="Total Slots" fill="#e2e8f0" radius={[4, 4, 0, 0]} />
                  <Bar dataKey="booked" name="Booked Slots" fill="#3b82f6" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Detailed Timeline Summary */}
          <div className="bg-white p-8 rounded-2xl shadow-sm border border-gray-100">
            <h3 className="font-bold text-gray-800 mb-6">Efficiency Timeline</h3>
            <div className="space-y-6">
              <TimelineItem label="Weekly Availability" data={weekly} color="bg-blue-500" />
              <TimelineItem label="Monthly Availability" data={monthly} color="bg-indigo-500" />
              <TimelineItem label="Annual Performance" data={yearly} color="bg-green-500" />
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </div>
  );
};

// Enhanced StatCard showing all metrics
const StatCard = ({ period, data, icon, isPrimary }) => (
  <div className={`bg-white p-6 rounded-2xl shadow-sm border ${isPrimary ? 'border-blue-200 ring-1 ring-blue-50' : 'border-gray-100'}`}>
    <div className="flex justify-between items-start mb-4">
      <div className="p-2 bg-gray-50 rounded-lg">{icon}</div>
      <span className="text-xs font-bold px-2 py-1 bg-green-50 text-green-700 rounded uppercase tracking-wider">
        {data.bookingRate.toFixed(1)}% Rate
      </span>
    </div>
    <p className="text-sm text-gray-500 font-medium">{period} Revenue</p>
    <h2 className="text-3xl font-extrabold text-gray-900 mb-4">₹{data.totalRevenue.toLocaleString()}</h2>
    
    <div className="grid grid-cols-2 gap-4 pt-4 border-t border-gray-50">
      <div>
        <p className="text-[10px] uppercase text-gray-400 font-bold">Booked</p>
        <p className="font-bold text-gray-700">{data.bookedSlots} / {data.totalSlots}</p>
      </div>
      <div>
        <p className="text-[10px] uppercase text-gray-400 font-bold">Unbooked</p>
        <p className="font-bold text-blue-600">{data.availableSlots}</p>
      </div>
    </div>
  </div>
);

// Detailed Timeline Item
const TimelineItem = ({ label, data, color }) => (
  <div className="relative pl-6 pb-2 border-l-2 border-gray-100">
    <div className={`absolute -left-[7px] top-1 w-3 h-3 rounded-full ${color}`} />
    <h4 className="text-sm font-bold text-gray-800">{label}</h4>
    <p className="text-xs text-gray-500 mt-1">
      Utilized <span className="font-semibold text-gray-700">{data.bookedSlots}</span> out of 
      <span className="font-semibold text-gray-700"> {data.totalSlots}</span> slots.
    </p>
    <div className="mt-2 w-full bg-gray-100 rounded-full h-1.5">
      <div 
        className={`${color} h-1.5 rounded-full`} 
        style={{ width: `${data.bookingRate}%` }}
      />
    </div>
  </div>
);

export default FacilityReport;