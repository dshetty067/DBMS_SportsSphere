import React from "react";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import Home from "./Components/Home";
import Notifications from "./Components/Notifications";
import Profile from "./Components/Profile";
import Facilities from "./Components/Facilities";
import Login from "./Components/Login";
import SignUp from "./Components/SignUp";
import EventsPage from "./Components/EventsPage";
import Book from "./Components/Booking/Book";
import WithdrawWalletPage from "./Components/Wallet/Withdraw";
import AddWalletPage from "./Components/Wallet/AddWallet";
import SlotsBooked from "./Components/Booking/SlotsBooked";
import AddEvent from "./Components/EventAdmin/AddEvent";
import LLMModel from "./Components/LLMModel";
import Equipments from "./Components/Equipments";
import SportsPage from "./Components/Sports/SportsPage";
import AddSlot from "./Components/CourtSlotAdmin/AddSlot";
import ManageSlot from "./Components/CourtSlotAdmin/ManageSlot";
import AddEquipment from "./Components/EquipmentAdmin/AddEquipment";
import Rent from "./Components/Rental/Rent";
import ManageRent from "./Components/Rental/ManageRent";
import MyRent from "./Components/Rental/MyRent";
import SportsTeam from "./Components/Sports/SportsTeam";
import AddMember from "./Components/SportsAdmin/AddMember";
import StudentTrack from "./Components/SportsAdmin/StudentTrack";
import AddSport from "./Components/SportsAdmin/AddSport";
import GetAnnouncement from "./Components/Announcement/GetAnnouncement";
import CreateAnnouncement from "./Components/Announcement/CreateAnnouncement";

function App() {
  return (
   <>
   <BrowserRouter>
   <Routes>
    <Route path="/" element={<Home />} />
    <Route path="/notifications" element={<Notifications/>}/>
    <Route path="/profile" element={<Profile/>}/>
    <Route path="/events" element={<EventsPage/>}/>
    <Route path="/facilities" element={<Facilities/>}/>
    <Route path="/equipments" element={<Equipments/>}/>
    <Route path="/login" element={<Login/>}/>
    <Route path="/signup" element={<SignUp/>}/>
    <Route path="/facility/:facilityId/book" element={<Book/>}/>
    <Route path="/wallet/topup" element={<AddWalletPage/>}/>
    <Route path="/wallet/withdraw" element={<WithdrawWalletPage/>}/>
    <Route path="/facility/:facilityId/cancel-booking" element={<SlotsBooked/>}/>
    <Route path="/add-event" element={<AddEvent/>}/>
    <Route path="/llm-model" element={<LLMModel/>}/>
    <Route path="/sports/:sportId" element={<SportsPage/>}/>
    <Route path="/facility/:facilityId/add-slot" element={<AddSlot/>}/>
    <Route path="/facility/:facilityId/manage-slots" element={<ManageSlot/>}/>
    <Route path="/add-equipment" element={<AddEquipment/>}/> 
    <Route path="/rent-equipment/:equipmentId" element={<Rent/>}/>
    <Route path="/manage-rentals/:equipmentId" element={<ManageRent/>}/>
    <Route path="/my-rentals/:equipmentId" element={<MyRent/>}/>
    <Route path="/sports/:facilityId/team" element={<SportsTeam/>}/>
    <Route path="/sports/:facilityId/add-member" element={<AddMember/>}/>
    <Route path="/sports/:facilityId/student/:studentId" element={<StudentTrack/>}/>
    <Route path="/sports/create" element={<AddSport/>}/> 
    <Route path="/announcements/:facilityId" element={<GetAnnouncement/>}/>
    <Route path="/announcements/:facilityId/create" element={<CreateAnnouncement/>}/>
   </Routes>
   </BrowserRouter>
   </>
  );
}

export default App;
