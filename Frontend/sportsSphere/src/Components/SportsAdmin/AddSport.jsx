import React, { useEffect, useState } from 'react';
import axios from 'axios';
import Navbar from '../Navbar';
import Footer from '../Footer';
import { useNavigate } from 'react-router-dom';
import { getUserFromToken } from '../../Utils/Auth';

const AddSport = () => {
    const navigate = useNavigate();
    const user = getUserFromToken();
    const isAdmin = user?.role === 'Admin';

    const [newFacility, setNewFacility] = useState({
        name: '',
        sportsType: '',
        location: '',
        description: '',
        isActive: true,
    });
    const [coordinatorId, setCoordinatorId] = useState('');
    const [coordinators, setCoordinators] = useState([]);
    const [searchTerm, setSearchTerm] = useState('');
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    // Headers for authenticated requests
    const getAuthHeaders = () => ({
        headers: {
            Authorization: `Bearer ${localStorage.getItem('token')}`,
        },
    });

    // --- 1. Fetching Coordinators ---
    useEffect(() => {
        if (!isAdmin) {
            setError('Access Denied. Only Admins can add a sport.');
            setLoading(false);
            return;
        }

        // NOTE: Adjust this URL and filtering if your backend endpoint is different.
        // We will fetch all users and filter for 'admin'/'coordinator' roles on the client side.
        axios
            .get('http://localhost:8080/api/auth/user/admins') // Assuming this endpoint exists and returns all users
            .then((res) => {
                const potentialCoordinators = res.data;
                setCoordinators(potentialCoordinators);
                setLoading(false);
            })
            .catch((err) => {
                console.error('Error fetching coordinators:', err);
                setError('Failed to load coordinator list. Check console.');
                setLoading(false);
            });
    }, [isAdmin]);

    // --- 2. Input Handlers ---
    const handleFacilityChange = (e) => {
        const { name, value, type, checked } = e.target;
        setNewFacility(prev => ({
            ...prev,
            [name]: type === 'checkbox' ? checked : value,
        }));
    };

    const handleCoordinatorChange = (e) => {
        setCoordinatorId(e.target.value);
    };

    // --- 3. Filtering Logic ---
    const filteredCoordinators = coordinators.filter(c =>
        c.name.toLowerCase().includes(searchTerm.toLowerCase()) || 
        c.email.toLowerCase().includes(searchTerm.toLowerCase())
    );

    // --- 4. Form Submission ---
    const handleSubmit = (e) => {
        e.preventDefault();
        setError('');

        if (!coordinatorId) {
            setError('Please select a coordinator.');
            return;
        }

        // Construct the payload for the facility creation
        const payload = {
            ...newFacility
        };

        axios
            .post(
                `http://localhost:8080/api/facilities/add?coordinatorId=${coordinatorId}`,
                payload,
                getAuthHeaders()
            )
            .then((res) => {
                alert(`New Facility: "${res.data.sportsType}" added successfully!`);
                navigate('/facilities'); // Navigate back to the sports list
            })
            .catch((err) => {
                console.error('Facility creation failed:', err);
                setError('Facility creation failed. Check console for details.');
            });
    };

    if (loading) {
        return (
            <div className="min-h-screen flex flex-col pt-24">
                <Navbar />
                <div className="flex-grow container mx-auto px-4 py-8 text-center text-xl">
                    Loading facility setup data...
                </div>
                <Footer />
            </div>
        );
    }
    
    if (!isAdmin) {
        return (
            <div className="min-h-screen flex flex-col pt-24">
                <Navbar />
                <div className="flex-grow container mx-auto px-4 py-8 text-center text-red-600 font-bold">
                    {error}
                </div>
                <Footer />
            </div>
        );
    }

    return (
        <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
            <Navbar />

            <div className="flex-grow container mx-auto px-4 py-8 max-w-2xl">
                <h1 className="text-3xl font-bold text-center text-indigo-700 mb-8">
                    ➕ Add New Sports Facility
                </h1>

                <form onSubmit={handleSubmit} className="bg-white p-8 shadow-2xl rounded-xl">
                    {/* Facility Details */}
                    <h2 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
                        Facility Details
                    </h2>
                    
                    <div className="space-y-4">
                        <input
                            type="text"
                            name="name"
                            value={newFacility.name}
                            onChange={handleFacilityChange}
                            placeholder="Facility Name (e.g., Main Football Field)"
                            required
                            className="w-full p-3 border border-gray-300 rounded-lg focus:ring-blue-500 focus:border-blue-500"
                        />
                        <input
                            type="text"
                            name="sportsType"
                            value={newFacility.sportsType}
                            onChange={handleFacilityChange}
                            placeholder="Sports Type (e.g., Football, Cricket, Badminton)"
                            required
                            className="w-full p-3 border border-gray-300 rounded-lg focus:ring-blue-500 focus:border-blue-500"
                        />
                        <input
                            type="text"
                            name="location"
                            value={newFacility.location}
                            onChange={handleFacilityChange}
                            placeholder="Location (e.g., Block A, Near Gate 2)"
                            required
                            className="w-full p-3 border border-gray-300 rounded-lg focus:ring-blue-500 focus:border-blue-500"
                        />
                        <textarea
                            name="description"
                            value={newFacility.description}
                            onChange={handleFacilityChange}
                            placeholder="Detailed Description of the facility..."
                            rows="3"
                            className="w-full p-3 border border-gray-300 rounded-lg focus:ring-blue-500 focus:border-blue-500"
                        />
                        
                        <div className="flex items-center">
                            <input
                                type="checkbox"
                                name="isActive"
                                id="isActive"
                                checked={newFacility.isActive}
                                onChange={handleFacilityChange}
                                className="h-4 w-4 text-blue-600 border-gray-300 rounded"
                            />
                            <label htmlFor="isActive" className="ml-2 text-gray-700">Facility is Active</label>
                        </div>
                    </div>

                    {/* Coordinator Selection */}
                    <h2 className="text-xl font-semibold text-gray-800 mb-4 mt-8 border-b pb-2">
                        Assign Coordinator
                    </h2>

                    <div className="mb-4">
                        <input
                            type="text"
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            placeholder="Search Coordinator by Name or Email"
                            className="w-full p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500"
                        />
                    </div>

                    <select
                        value={coordinatorId}
                        onChange={handleCoordinatorChange}
                        required
                        className="w-full p-3 border border-gray-300 rounded-lg bg-white focus:ring-indigo-500 focus:border-indigo-500"
                    >
                        <option value="">-- Select a Coordinator (Admin/Coordinator Role) --</option>
                        {filteredCoordinators.map(c => (
                            <option key={c.id} value={c.id}>
                                {c.name} ({c.email}) - ID: {c.id}
                            </option>
                        ))}
                    </select>
                    
                    {/* Error Display */}
                    {error && (
                        <p className="text-red-500 mt-4 text-center font-medium">{error}</p>
                    )}

                    {/* Submit Button */}
                    <button
                        type="submit"
                        className="w-full mt-8 bg-indigo-600 text-white py-3 rounded-lg font-semibold text-lg hover:bg-indigo-700 transition duration-200 shadow-md"
                    >
                        Create Sport Facility
                    </button>
                </form>
            </div>

            <Footer />
        </div>
    );
};

export default AddSport;