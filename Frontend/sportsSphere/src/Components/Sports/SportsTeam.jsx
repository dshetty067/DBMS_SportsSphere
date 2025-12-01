import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom'; // Import useNavigate
import { getUserFromToken } from "../../Utils/Auth";
import axios from 'axios';
import Navbar from '../Navbar';
import Footer from '../Footer';

// Define the API base URL
const API_BASE_URL = 'http://localhost:8080/api';


const SportsTeam = () => {
    // 1. Get facility ID from URL and user role from token
    const { facilityId } = useParams();
    const user = getUserFromToken();
    const isAdmin = user?.role.toLowerCase() === "admin";
    const navigate = useNavigate();

    // 2. State for data and loading
    const [facility, setFacility] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [isDeleting, setIsDeleting] = useState(false);

    // 3. Data Fetching Logic
    const fetchFacilityData = useCallback(async () => {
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
    }, [facilityId]);

    useEffect(() => {
        if (facilityId) {
            fetchFacilityData();
        }
    }, [facilityId, fetchFacilityData]);


    /**
     * Handles the deletion of a member from the facility.
     * @param {number} userId The ID of the user to remove.
     */
    const handleDeleteMember = async (userId) => {
        if (!window.confirm("Are you sure you want to remove this member from the team?")) {
            return;
        }

        setIsDeleting(true);
        try {
            const token = localStorage.getItem('token');
            // API call to delete the member using the provided endpoint
            await axios.delete(`${API_BASE_URL}/facilities/${facilityId}/remove-member/${userId}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            // 1. Refresh the member list by re-fetching the facility data
            await fetchFacilityData();
            alert(`Member (ID: ${userId}) removed successfully.`);

        } catch (err) {
            console.error("Error deleting member:", err);
            alert("Error removing member. Check console for details.");
        } finally {
            setIsDeleting(false);
        }
    };


    // Handlers for Admin actions (placeholder functions)
    const handleViewStudent = (studentId) => {
        navigate(`/sports/${facilityId}/student/${studentId}`);
    };

    const handleViewCoordinator = (coordinatorId) => {
        alert(`Admin View: Coordinator ID ${coordinatorId}`);
    };

    // --- NEW HANDLER TO PASS MEMBER IDs ---
    const handleNavigateToAddMember = () => {
        if (facility && facility.members) {
            // Extract the IDs of the current members
            const memberIds = facility.members.map(member => member.id);
            
            // Navigate and pass the member IDs in the state object
            navigate(`/sports/${facilityId}/add-member`, { 
                state: { 
                    existingMemberIds: memberIds 
                } 
            });
        }
    };

    // 4. Loading/Error States
    if (loading) {
        return (
            <div className="min-h-screen bg-white flex items-center justify-center">
                <p>Loading Facility Team...</p>
            </div>
        );
    }

    if (error) {
        return (
            <div className="min-h-screen bg-white p-6">
                <Navbar />
                <div className="text-red-600 text-center mt-20">
                    Error: {error}
                </div>
                <Footer />
            </div>
        );
    }

    if (!facility) {
        return (
            <div className="min-h-screen bg-white p-6">
                <Navbar />
                <div className="text-gray-600 text-center mt-20">
                    No facility data found.
                </div>
                <Footer />
            </div>
        );
    }

    // --- Render Content ---
    const members = facility.members || [];
    const coordinator = facility.coordinator;

    return (
        <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
            <Navbar />

            <main className="container mx-auto p-6 md:p-10 flex-grow">
                <h1 className="text-3xl font-bold text-gray-800 mb-8">
                    {facility.sportsType} - Team Roster
                </h1>

                <div className="flex flex-col md:flex-row gap-8">

                    {/* First Half: Team Members (Students) */}
                    <div className="md:w-1/2 p-4 border rounded-lg shadow-lg bg-white">
                        <div className='flex justify-between items-center border-b pb-2 mb-4'>
                            <h2 className="text-xl font-semibold text-gray-700">
                                Team Members ({members.length} Students)
                            </h2>
                            {/* ADD MEMBER BUTTON (ADMIN ONLY) */}
                            {isAdmin && (
                                <button
                                    onClick={handleNavigateToAddMember} // Use the new handler
                                    className="bg-green-600 hover:bg-green-700 text-white font-bold py-1 px-3 rounded-full text-sm transition duration-300"
                                >
                                    + Add Member
                                </button>
                            )}
                        </div>

                        <div className="space-y-4">
                            {members.length > 0 ? (
                                members.map((member) => (
                                    <div key={member.id} className="flex justify-between items-center p-3 bg-gray-50 rounded-md">
                                        <div>
                                            <p className="font-medium text-lg text-gray-900">{member.name}</p>
                                            <p className="text-sm text-gray-500">
                                                USN: {member.usn || 'N/A'} | Dept: {member.department || 'N/A'}
                                            </p>
                                        </div>

                                        {/* ADMIN ACTION BUTTONS */}
                                        {isAdmin && (
                                            <div className="flex space-x-2">
                                                {/* VIEW BUTTON */}
                                                <button
                                                    onClick={() => handleViewStudent(member.id)}
                                                    className="bg-blue-800 hover:bg-blue-900 text-white font-bold py-1 px-3 rounded-full text-sm transition duration-300"
                                                >
                                                    View
                                                </button>
                                                {/* DELETE BUTTON */}
                                                <button
                                                    onClick={() => handleDeleteMember(member.id)}
                                                    className="bg-red-600 hover:bg-red-700 text-white font-bold py-1 px-3 rounded-full text-sm transition duration-300 disabled:opacity-50"
                                                    disabled={isDeleting}
                                                >
                                                    {isDeleting ? '...' : 'Delete'}
                                                </button>
                                            </div>
                                        )}
                                    </div>
                                ))
                            ) : (
                                <p className="text-gray-500">No members currently in this facility's team.</p>
                            )}
                        </div>
                    </div>

                    {/* Second Half: Coordinating Staff */}
                    <div className="md:w-1/2 p-4 border rounded-lg shadow-lg bg-blue-50">
                        <h2 className="text-xl font-semibold text-gray-700 border-b pb-2 mb-4">
                            Coordinating Staff
                        </h2>

                        {coordinator ? (
                            <div className="flex justify-between items-center p-3 bg-white rounded-md shadow-sm">
                                <div>
                                    <p className="font-medium text-lg text-gray-900">{coordinator.name}</p>
                                    <p className="text-sm text-gray-500">
                                        Contact: {coordinator.email}
                                    </p>
                                </div>

                            </div>
                        ) : (
                            <p className="text-gray-500">No staff coordinator assigned for this facility.</p>
                        )}
                    </div>
                </div>
            </main>

            <Footer />
        </div>
    );
};

export default SportsTeam;