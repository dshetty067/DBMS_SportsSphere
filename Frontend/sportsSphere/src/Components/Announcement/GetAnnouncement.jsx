import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import axios from 'axios';
import Navbar from '../Navbar'; // Assuming you have a Navbar component
import Footer from '../Footer'; // Assuming you have a Footer component

// Define the base URL for your backend API
const API_BASE_URL = 'http://localhost:8080/api'; // **UPDATE THIS TO YOUR ACTUAL BACKEND URL**

// Helper function to format the timestamp
const formatTimestamp = (timestamp) => {
    if (!timestamp) return 'N/A';
    const date = new Date(timestamp);
    return date.toLocaleString(); // Use the local string format for readability
};



const GetAnnouncement = () => {
    // Get facilityId from the URL path (e.g., /facilities/1/announcements)
    const { facilityId } = useParams();
    
    // State to hold the fetched announcements
    const [announcements, setAnnouncements] = useState([]);
    
    // State for loading and error messages
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);
    const [facilityName, setFacilityName] = useState(`Facility ${facilityId}`);

    // Function to fetch facility name (optional)
    const fetchFacilityName = async (id) => {
        const token = localStorage.getItem('token');
        const config = { headers: { 'Authorization': `Bearer ${token}` } };
        try {
            const response = await axios.get(`${API_BASE_URL}/facilities/get/${id}`, config);
            setFacilityName(response.data.sportsType || `Facility ${id}`);
        } catch (err) {
            console.error("Could not fetch facility name:", err);
            setFacilityName(`Facility ${id} (Name Unavailable)`);
        }
    };


    // Function to fetch announcements
    useEffect(() => {
        if (!facilityId) {
            setError('Missing Facility ID in URL.');
            setIsLoading(false);
            return;
        }

        // Fetch facility name concurrently
        fetchFacilityName(facilityId);

        const fetchAnnouncements = async () => {
            const token = localStorage.getItem('token');
            // Ensure facilityId is treated as a number in the path variable
            const url = `${API_BASE_URL}/announcements/facility/${facilityId}`;
            
            const config = {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            };

            try {
                const response = await axios.get(url, config);
                setAnnouncements(response.data);
                setError(null);
            } catch (err) {
                console.error('Error fetching announcements:', err.response || err);
                if (err.response && err.response.status === 404) {
                    setError('Facility not found or announcements endpoint is unavailable.');
                } else if (err.response && (err.response.status === 401 || err.response.status === 403)) {
                    setError('Authentication failed. Please check your credentials.');
                } else {
                    setError('An unexpected error occurred while connecting to the server.');
                }
            } finally {
                setIsLoading(false);
            }
        };

        fetchAnnouncements();
    }, [facilityId]); // Re-run effect if facilityId changes


    // Render content based on state
    const renderContent = () => {
        if (isLoading) {
            return (
                <div className="text-indigo-600 text-center py-10 flex items-center justify-center">
                    <svg className="animate-spin -ml-1 mr-3 h-5 w-5 text-indigo-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                        <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                        <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                    </svg>
                    Loading announcements...
                </div>
            );
        }

        if (error) {
            return (
                <div className="p-4 bg-red-100 border border-red-400 text-red-700 rounded-lg text-center mt-6">
                    🚨 {error}
                </div>
            );
        }

        if (announcements.length === 0) {
            return (
                <div className="p-6 bg-yellow-50 border border-yellow-200 text-yellow-800 rounded-lg text-center mt-6 shadow-md">
                    No announcements found for {facilityName}.
                </div>
            );
        }

        return (
            <div className="space-y-6">
                {announcements.map((announcement) => (
                    <div 
                        key={announcement.id} 
                        className="bg-white p-6 rounded-xl shadow-lg border-l-4 border-indigo-500 hover:shadow-xl transition duration-300"
                    >
                        <h2 className="text-2xl font-semibold text-gray-900 mb-2">{announcement.title}</h2>
                        
                        {/* Sender Info */}
                        <p className="text-sm text-indigo-600 mb-4">
                            Posted by: {announcement.sender?.name || 'Unknown Coordinator'} on {formatTimestamp(announcement.createdAt)}
                        </p>

                        {/* Announcement Message */}
                        <div className="text-gray-700 whitespace-pre-wrap leading-relaxed border-t border-gray-200 pt-4 mt-4">
                           {announcement.message}
                        </div>

                    </div>
                ))}
            </div>
        );
    };

    return (
        <>
        <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
            <Navbar />
            <div className="container mx-auto p-4 max-w-4xl mt-10 mb-20">
                <h1 className="text-4xl font-extrabold text-gray-900 mb-8 text-center border-b pb-3">
                    📢 All Announcements for {facilityName}
                </h1>
                
                {renderContent()}

            </div>
            <Footer />
            </div>
        </>
    );
};

export default GetAnnouncement;