import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import Navbar from '../Navbar'; // Assuming you have a Navbar component
import Footer from '../Footer'; // Assuming you have a Footer component

// Define the base URL for your backend API
const API_BASE_URL = 'http://localhost:8080/api'; // **UPDATE THIS TO YOUR ACTUAL BACKEND URL**

const CreateAnnouncement = () => {
    // Get facilityId from the URL path (e.g., /facilities/1/announcement/create)
    const { facilityId } = useParams();
    const navigate = useNavigate();

    // State to hold the form data
    const [formData, setFormData] = useState({
        title: '',
        message: '',
        // facilityId is set from URL params, senderId will be handled by the backend (or user context)
    });

    // State for loading and error messages
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);
    const [successMessage, setSuccessMessage] = useState(null);
    const [facilityName, setFacilityName] = useState('Loading...');

    // Function to fetch facility name (optional, but good for UX)
    useEffect(() => {
        const fetchFacilityDetails = async () => {
            if (!facilityId) return;

            try {
        
                 const token = localStorage.getItem('token');
            const config = {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            };
                // Assuming you have an endpoint like GET /api/facilities/{id}
                const response = await axios.get(`${API_BASE_URL}/facilities/get/${facilityId}`,config);
                setFacilityName(response.data.name || `Facility ${facilityId}`);
            } catch (err) {
                console.error("Could not fetch facility details:", err);
                setFacilityName(`Facility ${facilityId} (Details unavailable)`);
            }
        };

        fetchFacilityDetails();
    }, [facilityId]);

    // Handle input changes
    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value,
        });
        // Clear error/success when user starts typing
        setError(null);
        setSuccessMessage(null);
    };

    // Handle form submission
    const handleSubmit = async (e) => {
        e.preventDefault();
        
        // Basic Client-side Validation
        if (!formData.title.trim() || !formData.message.trim()) {
            setError('Title and message are required.');
            return;
        }

        setIsLoading(true);
        setError(null);
        setSuccessMessage(null);

        // **IMPORTANT:** // Your backend service is designed to find the senderId (coordinatorId) 
        // based on the facilityId. So, we only need to send:
        // 1. facilityId
        // 2. title
        // 3. message
        // We will send a placeholder senderId (e.g., 0 or 1) just to satisfy the DTO, 
        // but the backend will overwrite it, or you can remove senderId from the DTO 
        // if your backend DTO is flexible. Let's send a minimal payload.
        
        const payload = {
            facilityId: facilityId ? Number(facilityId) : null,
            title: formData.title.trim(),
            message: formData.message.trim(),
        };

        try {
           const token = localStorage.getItem('token');
            const config = {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            };
            const response = await axios.post(`${API_BASE_URL}/announcements`, payload,config);
            
            setSuccessMessage(`Announcement "${response.data.title}" created successfully and members have been notified!`);
            
            // Clear form after success
            setFormData({ title: '', message: '' });
            
            // Optionally redirect after a few seconds
            setTimeout(() => {
                navigate(`/sports/${facilityId}`); // Redirect to facility details page
            }, 3000);

        } catch (err) {
            console.error('Announcement creation failed:', err.response || err);
            if (err.response && err.response.data) {
                setError(`Failed to create announcement: ${err.response.data}`);
            } else {
                setError('An unexpected error occurred. Please check the network connection.');
            }
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <>
        <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
            <Navbar />
            <div className="container mx-auto p-4 max-w-2xl mt-10 mb-20">
                <h1 className="text-3xl font-bold text-gray-900 mb-6">
                    📣 Create Announcement for {facilityName}
                </h1>
                
                <form onSubmit={handleSubmit} className="bg-white shadow-lg rounded-lg p-6">
                    {/* Facility ID Display */}
                    <div className="mb-4">
                        <label className="block text-sm font-medium text-gray-700">
                            Facility ID
                        </label>
                        <input
                            type="text"
                            value={facilityId || 'N/A'}
                            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm bg-gray-100 cursor-not-allowed"
                            disabled
                        />
                    </div>

                    {/* Title Input */}
                    <div className="mb-4">
                        <label htmlFor="title" className="block text-sm font-medium text-gray-700">
                            Title
                        </label>
                        <input
                            type="text"
                            id="title"
                            name="title"
                            value={formData.title}
                            onChange={handleChange}
                            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
                            placeholder="e.g., Facility Closure Notice"
                            required
                        />
                    </div>

                    {/* Message Textarea */}
                    <div className="mb-6">
                        <label htmlFor="message" className="block text-sm font-medium text-gray-700">
                            Message
                        </label>
                        <textarea
                            id="message"
                            name="message"
                            rows="6"
                            value={formData.message}
                            onChange={handleChange}
                            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
                            placeholder="Enter the full details of the announcement here..."
                            required
                        ></textarea>
                    </div>

                    {/* Feedback Messages */}
                    {isLoading && (
                        <p className="text-indigo-600 text-center mb-4">
                            Sending announcement and notifying members...
                        </p>
                    )}
                    {error && (
                        <div className="p-3 mb-4 text-sm text-red-700 bg-red-100 rounded-lg">
                            ⚠️ {error}
                        </div>
                    )}
                    {successMessage && (
                        <div className="p-3 mb-4 text-sm text-green-700 bg-green-100 rounded-lg">
                            ✅ {successMessage}
                        </div>
                    )}

                    {/* Submit Button */}
                    <button
                        type="submit"
                        disabled={isLoading}
                        className={`w-full py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white ${
                            isLoading 
                            ? 'bg-gray-400 cursor-not-allowed' 
                            : 'bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500'
                        }`}
                    >
                        {isLoading ? 'Creating...' : 'Post Announcement'}
                    </button>
                </form>
            </div>
            <Footer />
            </div>
        </>
    );
};

export default CreateAnnouncement;