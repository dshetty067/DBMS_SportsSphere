import React from "react";
import { useParams, useNavigate } from "react-router-dom";
import Navbar from "../Navbar";
import Footer from "../Footer";
import { useAuth } from "../../AuthContext";
import { getUserFromToken } from "../../Utils/Auth";
import { useState,useEffect } from "react";
import axios from "axios";
const API_BASE_URL = "http://localhost:8080/api";

const FacilityPage = () => {
  const { facilityId } = useParams();
  const navigate = useNavigate();
  const [facility, setFacility] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const { isLoggedIn } = useAuth(); 

  const user = getUserFromToken();
  const fetchFacilityData = async () => {
        setLoading(true);
        setError(null);
        try {
            const token = localStorage.getItem('token');
            if (!token) {
                setError("Authentication token not found.");
                setLoading(false);
                return;
            }

            const response = await axios.get(`${API_BASE_URL}/facilities/get/${facilityId}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            setFacility(response.data);
        } catch (err) {
            console.error("Error fetching facility data:", err);
            setError("Failed to fetch facility details. Please try again.");
        } finally {
            setLoading(false);
        }
    };
    useEffect(() => {
      console.log("Fetching facility data for ID:", facilityId);
            
        fetchFacilityData();
            
        }, []);


  const isAdmin = user?.role.toLowerCase() === "admin";
  const isCoordinator = user?.id === facility?.coordinator?.id;


  return (
    <>
    <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
      <Navbar />

      <div className="container mx-auto px-4 py-8 flex-grow">
        <h1 className="text-3xl font-bold text-center mb-8 text-gray-800">
          Bookings & Management for {facility ? facility.name : "Facility"}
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
                onClick={() => navigate(`/facility/${facilityId}/book`)}
                className="w-full bg-blue-600 text-white py-2 rounded-xl font-semibold hover:bg-blue-700 transition"
              >
                Book Slots
              </button>

              <button
                onClick={() => navigate(`/facility/${facilityId}/cancel-booking`)}
                className="w-full bg-yellow-600 text-white py-2 rounded-xl font-semibold hover:bg-yellow-700 transition"
              >
                Manage Bookings
              </button>

              {/* ADMIN ONLY BUTTONS */}
              {isAdmin && (
                <>
                  <button
                    onClick={() => navigate(`/facility/${facilityId}/add-slot`)}
                    className="w-full bg-green-600 text-white py-2 rounded-xl font-semibold hover:bg-green-700 transition"
                  >
                    Add Court Slot
                  </button>

                  <button
                    onClick={() => navigate(`/facility/${facilityId}/manage-slots`)}
                    className="w-full bg-purple-600 text-white py-2 rounded-xl font-semibold hover:bg-purple-700 transition"
                  >
                    Manage Court Slots
                  </button>
                  <button
                    onClick={() => navigate(`/facility/${facilityId}/report`)}
                    className="w-full bg-gray-700 text-white py-2 rounded-xl font-semibold hover:bg-gray-800 transition"
                  >
                    Report
                  </button>
                </>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
    <Footer />
    </>
  );
};

export default FacilityPage;
