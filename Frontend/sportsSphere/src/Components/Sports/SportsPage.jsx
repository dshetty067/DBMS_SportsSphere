import React from "react";
import { useParams, useNavigate } from "react-router-dom";
import Navbar from "../Navbar";
import Footer from "../Footer";
import { useAuth } from "../../AuthContext";
import { getUserFromToken } from "../../Utils/Auth";

const SportsPage = () => {
  const { sportId } = useParams();
  const navigate = useNavigate();

  const { isLoggedIn } = useAuth(); 

  const user = getUserFromToken();

  const isAdmin = user?.role.toLowerCase() === "admin";

  return (
    <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
      <Navbar />

      <div className="container mx-auto px-4 py-8 flex-grow">
        <h1 className="text-3xl font-bold text-center mb-8 text-gray-800">
          Overview
        </h1>

        {/* Two Horizontal Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">

          {/* CARD 1 - Court Facilities */}
          <div className="bg-white shadow-lg rounded-2xl p-6 border border-gray-200">
            <h2 className="text-2xl font-semibold text-gray-900 mb-4">
              Court Facilities
            </h2>

            <p className="text-gray-600 mb-6">
              Manage court slot bookings and cancellations
            </p>

            <div className="space-y-4">
              <button
                onClick={() => navigate(`/facility/${sportId}/book`)}
                className="w-full bg-blue-600 text-white py-2 rounded-xl font-semibold hover:bg-blue-700 transition"
              >
                Book Slots
              </button>

              <button
                onClick={() => navigate(`/facility/${sportId}/cancel-booking`)}
                className="w-full bg-yellow-600 text-white py-2 rounded-xl font-semibold hover:bg-yellow-700 transition"
              >
                Manage Bookings
              </button>

              {/* ADMIN ONLY BUTTONS */}
              {isAdmin && (
                <>
                  <button
                    onClick={() => navigate(`/facility/${sportId}/add-slot`)}
                    className="w-full bg-green-600 text-white py-2 rounded-xl font-semibold hover:bg-green-700 transition"
                  >
                    Add Court Slot
                  </button>

                  <button
                    onClick={() => navigate(`/facility/${sportId}/manage-slots`)}
                    className="w-full bg-purple-600 text-white py-2 rounded-xl font-semibold hover:bg-purple-700 transition"
                  >
                    Manage Court Slots
                  </button>
                </>
              )}
            </div>
          </div>

         {/* CARD 2 - College Team & Staff */}
<div className="bg-white shadow-lg rounded-2xl p-6 border border-gray-200">
    <h2 className="text-2xl font-semibold text-gray-900 mb-4">
        College Team & Staff
    </h2>

    <p className="text-gray-600 mb-6">
        View the team, coordinators, and staff
    </p>

    {/* Button Wrapper for Spacing */}
    <div className="space-y-3"> 
        <button
            onClick={() => navigate(`/sports/${sportId}/team`)}
            className="w-full bg-gray-800 text-white py-2 rounded-xl font-semibold hover:bg-gray-900 transition"
        >
            View
        </button>

        {/* Announcements Button (Now Purple) */}
        <button
            onClick={() => navigate(`/announcements/${sportId}`)}
            className="w-full bg-purple-600 text-white py-2 rounded-xl font-semibold hover:bg-purple-700 transition"
        >
            Announcements
        </button>

        {isAdmin && (
            // Make an Announcement Button (Now Blue)
            <button
                onClick={() => navigate(`/announcements/${sportId}/create`)}
                className="w-full bg-blue-600 text-white py-2 rounded-xl font-semibold hover:bg-blue-700 transition"
            >
                Make an Announcement
            </button>
        )}
    </div>
</div>

        </div>
      </div>

      <Footer />
    </div>
  );
};

export default SportsPage;
