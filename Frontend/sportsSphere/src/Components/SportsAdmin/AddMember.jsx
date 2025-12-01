import React, { useState, useEffect, useCallback, useMemo } from 'react'; // Added useMemo
import { useParams, useLocation } from 'react-router-dom'; // Added useLocation
import axios from 'axios';
import Navbar from '../Navbar';
import Footer from '../Footer';

// Define the API base URL
const API_BASE_URL = 'http://localhost:8080/api';

// Initial state for the Health Profile form
const initialHealthProfile = {
    weightKg: null,
    heightCm: null,
    bloodGroup: '',
    staminaScore: null,
    injuryReports: '',
};

// --- Modal Component (No change needed) ---

const HealthProfileModal = ({ student, onClose, onSave }) => {
    const [hpData, setHpData] = useState(initialHealthProfile);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setHpData(prev => ({
            ...prev,
            [name]: (name === 'weightKg' || name === 'heightCm' || name === 'staminaScore') ? (value === '' ? null : Number(value)) : value
        }));
    };

    const handleCalculateBMI = () => {
        const { weightKg, heightCm } = hpData;
        if (weightKg && heightCm) {
            const heightM = heightCm / 100;
            const bmi = weightKg / (heightM * heightM);
            setHpData(prev => ({ ...prev, bmi: Math.round(bmi * 10) / 10 }));
        } else {
            alert("Please enter Weight (kg) and Height (cm) to calculate BMI.");
        }
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        onSave(student.id, hpData);
    };

    const inputClasses = "w-full p-2 border border-gray-300 rounded-lg";
    const labelClasses = "block text-sm font-medium text-gray-700";

    return (
        <div className="fixed inset-0 bg-gray-600 bg-opacity-75 flex items-center justify-center z-50">
            <div className="bg-white rounded-lg shadow-xl w-full max-w-lg p-6">
                <h2 className="text-xl font-bold border-b pb-2 mb-4 text-gray-800">
                    Health Profile for {student.name}
                </h2>
                <form onSubmit={handleSubmit}>
                    <div className="grid grid-cols-2 gap-4 mb-4">
                        <div>
                            <label htmlFor="weightKg" className={labelClasses}>Weight (kg)</label>
                            <input type="number" step="0.1" name="weightKg" value={hpData.weightKg || ''} onChange={handleChange} className={inputClasses} required />
                        </div>
                        <div>
                            <label htmlFor="heightCm" className={labelClasses}>Height (cm)</label>
                            <input type="number" step="0.1" name="heightCm" value={hpData.heightCm || ''} onChange={handleChange} className={inputClasses} required />
                        </div>
                        <div className="col-span-2 flex justify-between items-center">
                            <button
                                type="button"
                                onClick={handleCalculateBMI}
                                className="bg-blue-600 hover:bg-blue-700 text-white py-1 px-3 rounded-md text-sm transition duration-300"
                            >
                                Calculate BMI
                            </button>
                            <span className="text-md font-semibold text-gray-800">
                                BMI: {hpData.bmi !== null ? hpData.bmi : 'N/A'}
                            </span>
                        </div>
                    </div>

                    <div className="grid grid-cols-2 gap-4 mb-4">
                        <div>
                            <label htmlFor="bloodGroup" className={labelClasses}>Blood Group</label>
                            <input type="text" name="bloodGroup" value={hpData.bloodGroup} onChange={handleChange} className={inputClasses} />
                        </div>
                        <div>
                            <label htmlFor="staminaScore" className={labelClasses}>Stamina Score (0-100)</label>
                            <input type="number" name="staminaScore" value={hpData.staminaScore || ''} onChange={handleChange} className={inputClasses} min="0" max="100" />
                        </div>
                    </div>

                    <div className="mb-6">
                        <label htmlFor="injuryReports" className={labelClasses}>Injury Reports</label>
                        <textarea name="injuryReports" value={hpData.injuryReports} onChange={handleChange} className={`${inputClasses} h-20`} placeholder="E.g., Chronic knee pain, recent sprain details..."></textarea>
                    </div>

                    <div className="flex justify-end space-x-3">
                        <button
                            type="button"
                            onClick={onClose}
                            className="bg-gray-300 hover:bg-gray-400 text-gray-800 font-bold py-2 px-4 rounded-lg"
                        >
                            Cancel
                        </button>
                        <button
                            type="submit"
                            className="bg-blue-800 hover:bg-blue-900 text-white font-bold py-2 px-4 rounded-lg"
                        >
                            Save & Add Member
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};


// --- Main AddMember Component ---

const AddMember = () => {
    // 1. Get facility ID from URL and member IDs from navigation state
    const { facilityId } = useParams();
    const location = useLocation();
    
    // Extract member IDs from the state passed by SportsTeam
    const existingMemberIds = location.state?.existingMemberIds || [];

    // Use a Set for fast lookup of existing member IDs
    const memberIdSet = useMemo(() => new Set(existingMemberIds), [existingMemberIds]);

    // 2. State Management
    const [students, setStudents] = useState([]);
    const [filteredStudents, setFilteredStudents] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [isAdding, setIsAdding] = useState(false);
    
    // State for the modal: null or the student object to add
    const [studentToAdd, setStudentToAdd] = useState(null); 

    // 3. Data Fetching: Get all students (No JWT Token required)
    const fetchStudents = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            // NOTE: Assuming your endpoint is correct: /auth/user/students
            const response = await axios.get(`${API_BASE_URL}/auth/user/students`); 
            const studentList = response.data || [];
            
            setStudents(studentList);
            setFilteredStudents(studentList);

        } catch (err) {
            console.error("Error fetching students:", err);
            setError("Failed to fetch student list. Check API.");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        fetchStudents();
    }, [fetchStudents]);

    // 4. Search Functionality
    useEffect(() => {
        const lowerCaseSearch = searchTerm.toLowerCase();
        const results = students.filter(student =>
            student.name && student.name.toLowerCase().includes(lowerCaseSearch)
        );
        setFilteredStudents(results);
    }, [searchTerm, students]);


    // 5. Add Member Logic (Triggered by modal)
    const handleAddMember = async (userId, hpData) => {
        setStudentToAdd(null); // Close the modal
        setIsAdding(true);
        
        try {
            const token = localStorage.getItem('token');
            if (!token) {
                alert("Authentication required. Please log in again.");
                setIsAdding(false);
                return;
            }

            // API call sending the Health Profile data
            await axios.post(
                `${API_BASE_URL}/facilities/${facilityId}/add-member/${userId}`,
                hpData, // Send the collected HealthProfile data
                {
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    }
                }
            );

            alert(`Student (ID: ${userId}) added successfully to Facility ${facilityId}!`);
            
            // OPTIONAL: Update the local list to show this user as 'Added' immediately
            // Instead of removing the student, we update the local Set to reflect the change
            memberIdSet.add(userId);
            setStudents([...students]); // Trigger a re-render of students/filteredStudents

        } catch (err) {
            console.error("Error adding member:", err);
            const msg = err.response?.data || err.message || "Failed to add member.";
            alert(`Error: ${msg}`);
        } finally {
            setIsAdding(false);
        }
    };

    // 6. Render Logic
    
    if (loading) {
        return (
            <div className="min-h-screen bg-white flex items-center justify-center">
                <p>Loading Students...</p>
            </div>
        );
    }

    return (
        <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
            <Navbar />
            
            <main className="container mx-auto p-6 flex-grow">
                <h1 className="text-3xl font-bold text-gray-800 mb-6">
                    Add Members to this Sport Team
                </h1>
                
                {/* Search Bar */}
                <div className="mb-6">
                    <input
                        type="text"
                        placeholder="Search students by name..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        className="w-full p-3 border border-gray-300 rounded-lg shadow-sm focus:ring-blue-500 focus:border-blue-500"
                    />
                </div>

                {error && <p className="text-red-600 mb-4">{error}</p>}

                {/* Students Table */}
                <div className="overflow-x-auto bg-gray-50 rounded-lg shadow-md">
                    <table className="min-w-full divide-y divide-gray-200">
                        <thead className="bg-gray-200">
                            <tr>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Name</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">USN</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Department</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Year</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Gender</th>
                                <th className="px-6 py-3 text-right text-xs font-medium text-gray-600 uppercase tracking-wider">Action</th>
                            </tr>
                        </thead>
                        <tbody className="bg-white divide-y divide-gray-200">
                            {filteredStudents.length > 0 ? (
                                filteredStudents.map((student) => {
                                    const isAlreadyMember = memberIdSet.has(student.id);
                                    
                                    return (
                                        <tr key={student.id}>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{student.name}</td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{student.usn || 'N/A'}</td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{student.department || 'N/A'}</td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{student.academicYear || 'N/A'}</td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{student.gender || 'N/A'}</td>
                                            <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                                {isAlreadyMember ? (
                                                    <span className="text-green-700 bg-green-100 font-bold py-1 px-3 rounded text-xs">
                                                        Already Added
                                                    </span>
                                                ) : (
                                                    <button
                                                        onClick={() => setStudentToAdd(student)}
                                                        className="bg-blue-800 hover:bg-blue-900 text-white font-bold py-1 px-3 rounded text-xs transition duration-300 disabled:opacity-50"
                                                        disabled={isAdding}
                                                    >
                                                        {isAdding ? 'Adding...' : 'Add Member'}
                                                    </button>
                                                )}
                                            </td>
                                        </tr>
                                    );
                                })
                            ) : (
                                <tr>
                                    <td colSpan="6" className="px-6 py-4 text-center text-gray-500">
                                        {loading ? 'Loading...' : searchTerm ? 'No students found matching your search.' : 'No students available to add.'}
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </main>
            
            <Footer />

            {/* Health Profile Modal Display */}
            {studentToAdd && (
                <HealthProfileModal 
                    student={studentToAdd}
                    onClose={() => setStudentToAdd(null)}
                    onSave={handleAddMember} // Pass the API submission function
                />
            )}
        </div>
    );
};

export default AddMember;