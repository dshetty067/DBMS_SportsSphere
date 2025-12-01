import React, { useEffect, useState } from "react";
import axios from "axios";
import Navbar from "./Navbar";
import Footer from "./Footer";
import { useAuth } from "../AuthContext";
import { useNavigate } from "react-router-dom";
import { getUserFromToken } from "../Utils/Auth";

// --- Facility Card Component for Inline Editing ---
const FacilityCard = ({ facility, isAdmin, navigate, handleDelete, handleUpdate }) => {
    const { isLoggedIn } = useAuth();
    const [isEditing, setIsEditing] = useState(false);
    
    // State to hold potential updates
    const [updatedData, setUpdatedData] = useState({
        sportsType: facility.sportsType,
        location: facility.location || "", // Assuming Location might be a field to update
        description: facility.description || "", // Assuming Description might be a field to update
        isActive: facility.isActive,
    });
    
    // Handler for input changes
    const handleChange = (e) => {
        const { name, value, type, checked } = e.target;
        setUpdatedData(prev => ({
            ...prev,
            [name]: type === 'checkbox' ? checked : value
        }));
    };

    // Handler for saving updates
    const onSave = () => {
        handleUpdate(facility.id, updatedData);
        setIsEditing(false); // Exit editing mode after saving
    };

    return (
        <div className="bg-white p-6 shadow-lg rounded-2xl border border-gray-200 hover:shadow-xl transition">
            {isEditing ? (
                <>
                    {/* Editable Sports Type */}
                    <input
                        type="text"
                        name="sportsType"
                        value={updatedData.sportsType}
                        onChange={handleChange}
                        className="text-2xl font-semibold text-gray-900 mb-3 w-full border-b-2 border-blue-500 focus:outline-none"
                    />
                    
                    {/* Editable Description */}
                    <textarea
                        name="description"
                        value={updatedData.description}
                        onChange={handleChange}
                        className="text-gray-600 mb-3 w-full border rounded p-2"
                        placeholder="Facility Description"
                    />

                    {/* Editable Location (Assuming Location exists) */}
                    <input
                        type="text"
                        name="location"
                        value={updatedData.location}
                        onChange={handleChange}
                        className="text-sm text-gray-500 mb-5 w-full border rounded p-2"
                        placeholder="Location"
                    />

                    {/* Active Checkbox (Assuming isActive exists) */}
                    <div className="flex items-center mb-5">
                        <input
                            type="checkbox"
                            name="isActive"
                            checked={updatedData.isActive}
                            onChange={handleChange}
                            id={`active-${facility.id}`}
                            className="mr-2"
                        />
                        <label htmlFor={`active-${facility.id}`} className="text-gray-700">Facility is Active</label>
                    </div>

                    <div className="flex space-x-3 mt-4">
                        <button
                            onClick={onSave}
                            className="flex-1 bg-green-600 text-white py-2 rounded-xl font-semibold hover:bg-green-700 transition"
                        >
                            Save
                        </button>
                        <button
                            onClick={() => setIsEditing(false)}
                            className="flex-1 bg-gray-500 text-white py-2 rounded-xl font-semibold hover:bg-gray-600 transition"
                        >
                            Cancel
                        </button>
                    </div>
                </>
            ) : (
                <>
                    {/* Display Mode */}
                    <h2 className="text-2xl font-semibold text-gray-900 mb-3">
                        {facility.sportsType}
                    </h2>
                    <p className="text-gray-600 mb-5">
                        {facility.description || `Explore facilities & book slots for ${facility.sportsType}.`}
                        <br />
                        <span className="text-sm text-gray-500 italic">{facility.location}</span>
                    </p>

                    {/* Regular User Button */}
                    {isLoggedIn ? (
                        <button
                            onClick={() => navigate(`/sports/${facility.id}`)}
                            className="w-full bg-blue-600 text-white py-2 rounded-xl font-semibold hover:bg-blue-700 transition"
                        >
                            View
                        </button>
                    ) : (
                        <button
                            onClick={() => navigate("/login")}
                            className="w-full bg-gray-800 text-white py-2 rounded-xl font-semibold hover:bg-gray-900 transition"
                        >
                            Login to View
                        </button>
                    )}
                    
                    {/* Admin Buttons */}
                    {isAdmin && (
                        <div className="flex space-x-3 mt-4">
                            <button
                                onClick={() => setIsEditing(true)}
                                className="flex-1 bg-yellow-600 text-white py-2 rounded-xl font-semibold hover:bg-yellow-700 transition"
                            >
                                Update
                            </button>
                            <button
                                onClick={() => handleDelete(facility.id, facility.sportsType)}
                                className="flex-1 bg-red-600 text-white py-2 rounded-xl font-semibold hover:bg-red-700 transition"
                            >
                                Delete
                            </button>
                        </div>
                    )}
                </>
            )}
        </div>
    );
};


// --- Sports List Main Component ---
const SportsList = () => {
    const [facilities, setFacilities] = useState([]);
    const { isLoggedIn } = useAuth();
    const navigate = useNavigate();
    const user = getUserFromToken();
    const isAdmin = user?.role === "Admin";

    // Headers for authenticated requests (needed for Delete/Update)
    const getAuthHeaders = () => ({
        headers: {
            Authorization: `Bearer ${localStorage.getItem('token')}`, // Adjust based on your token storage
        },
    });

    // 1. Fetch Facilities
    const fetchFacilities = () => {
      console.log("Admin Status:", isAdmin);
        axios
            .get("http://localhost:8080/api/facilities/all")
            .then((res) => {
                setFacilities(res.data);
            })
            .catch((err) => console.error("Error fetching facilities:", err));
    };

    useEffect(() => {
        fetchFacilities();
    }, []);

    // 2. Delete Facility Handler
    const handleDelete = (id, sportsType) => {
        if (window.confirm(`Are you sure you want to delete the ${sportsType} facility (ID: ${id})?`)) {
            axios
                .delete(`http://localhost:8080/api/facilities/delete/${id}`, getAuthHeaders())
                .then((res) => {
                    alert(`${res.data} Facility deleted successfully!`);
                    // Update state to remove the deleted facility
                    setFacilities(prev => prev.filter(f => f.id !== id));
                })
                .catch((err) => {
                    console.error("Error deleting facility:", err);
                    alert("Error deleting facility. Check console for details.");
                });
        }
    };
    
    // 3. Update Facility Handler
    const handleUpdate = (id, updatedFacility) => {
        axios
            .put(`http://localhost:8080/api/facilities/update/${id}`, updatedFacility, getAuthHeaders())
            .then((res) => {
                alert(`Facility ${res.data.sportsType} updated successfully!`);
                // Update state with the returned updated facility object
                setFacilities(prev => 
                    prev.map(f => (f.id === id ? res.data : f))
                );
            })
            .catch((err) => {
                console.error("Error updating facility:", err);
                alert("Error updating facility. Check console for details.");
            });
    };


    return (
        <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
            <Navbar />

            <div className="flex-grow container mx-auto px-4 py-8">
                <div className="flex justify-between items-center mb-6">
                    <h1 className="text-3xl font-bold text-gray-800">
                        Available Sports
                    </h1>
                    
                    {/* Admin: Add Sport Button */}
                    {isAdmin && (
                        <button
                            onClick={() => navigate("/sports/create")}
                            className="bg-green-600 text-white py-2 px-4 rounded-xl font-semibold hover:bg-green-700 transition shadow-md"
                        >
                            + Add New Sport
                        </button>
                    )}
                </div>

                <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {facilities.map((facility) => (
                        <FacilityCard
                            key={facility.id}
                            facility={facility}
                            isAdmin={isAdmin}
                            isLoggedIn={isLoggedIn}
                            navigate={navigate}
                            handleDelete={handleDelete}
                            handleUpdate={handleUpdate}
                        />
                    ))}
                </div>
            </div>

            <Footer />
        </div>
    );
};

export default SportsList;