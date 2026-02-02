import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import Navbar from "../Navbar";
import Footer from "../Footer";

const ManageSlot = () => {
  const { facilityId } = useParams();
  const token = localStorage.getItem("token");

  const [slots, setSlots] = useState([]);
  const [editingSlotId, setEditingSlotId] = useState(null);
  const [editData, setEditData] = useState({
    date: "",
    startTime: "",
    endTime: "",
    amount: "",
    status: "",
  });

  // Fetch slots
  useEffect(() => {
    if (!facilityId) return;

    axios
      .get(`http://localhost:8080/api/courtslots/active/facility/${facilityId}`, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((res) => {
        setSlots(res.data);
      })
      .catch((err) => {
        console.error("❌ Error fetching slots:", err);
      });
  }, [facilityId, token]);

  // Delete Slot (Logic Guard added here)
  const handleDelete = async (slot) => {
    // Prevent deletion if status is booked
    if (slot.status?.toLowerCase() === "booked") {
      alert("This slot is booked and cannot be deleted.");
      return;
    }

    const confirmDelete = window.confirm("Are you sure you want to delete this slot?");
    if (!confirmDelete) return;

    try {
      await axios.delete(`http://localhost:8080/api/courtslots/delete/${slot.id}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setSlots(slots.filter((s) => s.id !== slot.id));
    } catch (err) {
      console.error("❌ Delete failed:", err);
    }
  };

  // Start Editing (Logic Guard)
  const startEdit = (slot) => {
    if (slot.status?.toLowerCase() === "booked") {
      alert("This slot is booked and cannot be edited.");
      return;
    }

    setEditingSlotId(slot.id);
    setEditData({
      date: slot.date?.slice(0, 10),
      startTime: slot.startTime,
      endTime: slot.endTime,
      amount: slot.amount,
      status: slot.status,
    });
  };

  // Update Slot
  const handleUpdate = async (slotId) => {
    try {
      const res = await axios.put(
        `http://localhost:8080/api/courtslots/update/${slotId}`,
        editData,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setSlots(slots.map((slot) => (slot.id === slotId ? res.data : slot)));
      setEditingSlotId(null);
    } catch (err) {
      console.error("❌ Update failed:", err);
    }
  };

  return (
    <div className="min-h-screen flex flex-col bg-gray-50 pt-24">
      <Navbar />

      <div className="container mx-auto px-4 py-8 flex-grow">
        <h1 className="text-3xl font-bold text-center mb-8 text-gray-800">
          Manage Court Slots
        </h1>

        {slots.length === 0 && (
          <p className="text-center text-gray-600">No slots available.</p>
        )}

        <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
          {slots.map((slot) => {
            const isBooked = slot.status?.toLowerCase() === "booked";

            return (
              <div
                key={slot.id}
                className={`bg-white p-6 shadow-lg rounded-2xl border transition-all ${
                  isBooked ? "border-red-200 bg-red-50 opacity-90" : "border-gray-200"
                }`}
              >
                {editingSlotId !== slot.id ? (
                  <>
                    <div className="flex justify-between items-start">
                      <h2 className="text-xl font-semibold text-gray-900">
                        Slot #{slot.id}
                      </h2>
                      {isBooked && (
                        <span className="bg-red-600 text-white text-[10px] font-bold px-2 py-1 rounded uppercase shadow-sm">
                          Booked
                        </span>
                      )}
                    </div>

                    <div className="mt-4 space-y-1">
                      <p className="text-gray-600">
                        <b>Date:</b> {slot.date?.slice(0, 10)}
                      </p>
                      <p className="text-gray-600">
                        <b>Time:</b> {slot.startTime} - {slot.endTime}
                      </p>
                      <p className="text-gray-600">
                        <b>Amount:</b> ₹{slot.amount}
                      </p>
                      <p className={`font-semibold ${isBooked ? "text-red-600" : "text-green-600"}`}>
                        <b>Status:</b> {slot.status}
                      </p>
                    </div>

                    <div className="mt-6 flex gap-3">
                      {/* Update Button Logic */}
                      <button
                        onClick={() => startEdit(slot)}
                        disabled={isBooked}
                        className={`flex-1 py-2 rounded-xl font-medium transition-colors ${
                          isBooked 
                          ? "bg-gray-300 text-gray-500 cursor-not-allowed" 
                          : "bg-blue-600 text-white hover:bg-blue-700"
                        }`}
                      >
                        Update
                      </button>

                      {/* Delete Button Logic */}
                      <button
                        onClick={() => handleDelete(slot)}
                        disabled={isBooked}
                        className={`flex-1 py-2 rounded-xl font-medium transition-colors ${
                          isBooked 
                          ? "bg-gray-300 text-gray-500 cursor-not-allowed" 
                          : "bg-red-600 text-white hover:bg-red-700"
                        }`}
                      >
                        Delete
                      </button>
                    </div>
                  </>
                ) : (
                  // ... Edit Mode JSX (remains same as previous)
                  <div className="space-y-3">
                    <h2 className="text-xl font-semibold text-gray-900 mb-4">Edit Slot #{slot.id}</h2>
                    <input
                      type="date"
                      value={editData.date}
                      onChange={(e) => setEditData({ ...editData, date: e.target.value })}
                      className="w-full border rounded-lg px-3 py-2"
                    />
                    <div className="grid grid-cols-2 gap-2">
                      <input
                        type="time"
                        value={editData.startTime}
                        onChange={(e) => setEditData({ ...editData, startTime: e.target.value })}
                        className="w-full border rounded-lg px-3 py-2"
                      />
                      <input
                        type="time"
                        value={editData.endTime}
                        onChange={(e) => setEditData({ ...editData, endTime: e.target.value })}
                        className="w-full border rounded-lg px-3 py-2"
                      />
                    </div>
                    <input
                      type="number"
                      value={editData.amount}
                      onChange={(e) => setEditData({ ...editData, amount: e.target.value })}
                      className="w-full border rounded-lg px-3 py-2"
                    />
                    <select
                      value={editData.status}
                      onChange={(e) => setEditData({ ...editData, status: e.target.value })}
                      className="w-full border rounded-lg px-3 py-2"
                    >
                      <option value="available">Available</option>
                      <option value="booked">Booked</option>
                    </select>
                    <div className="flex gap-3 mt-4">
                      <button onClick={() => handleUpdate(slot.id)} className="flex-1 bg-green-600 text-white py-2 rounded-xl hover:bg-green-700">Save</button>
                      <button onClick={() => setEditingSlotId(null)} className="flex-1 bg-gray-500 text-white py-2 rounded-xl hover:bg-gray-600">Cancel</button>
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>

      <Footer />
    </div>
  );
};

export default ManageSlot;