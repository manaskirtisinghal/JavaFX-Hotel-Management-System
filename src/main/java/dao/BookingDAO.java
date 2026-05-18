package dao;

import db.DBConnection;
import util.SerializationUtil;
import util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookingDAO
{
    public static synchronized String bookRoom(int roomNumber, String customerName)
    {
        try
        {
            if(customerName == null || customerName.trim().isEmpty())
            {
                return "Customer name cannot be empty";
            }

            Connection conn = DBConnection.getConnection();

            String check = "SELECT status FROM rooms WHERE room_number=?";
            PreparedStatement ps = conn.prepareStatement(check);
            ps.setInt(1, roomNumber);

            ResultSet rs = ps.executeQuery();

            if(!rs.next())
            {
                return "Room does not exist";
            }

            String status = rs.getString("status");

            if(!status.equalsIgnoreCase("Available"))
            {
                return "Room is not available for booking";
            }

            String insert = "INSERT INTO bookings (room_number, customer_name, status, amenity_amount, selected_amenities) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps2 = conn.prepareStatement(insert);
            ps2.setInt(1, roomNumber);
            ps2.setString(2, customerName);
            ps2.setString(3, "Booked");
            ps2.setDouble(4, 0);
            ps2.setString(5, "");
            ps2.executeUpdate();

            String update = "UPDATE rooms SET status='Booked' WHERE room_number=?";
            PreparedStatement ps3 = conn.prepareStatement(update);
            ps3.setInt(1, roomNumber);
            ps3.executeUpdate();

            LogUtil.logAsync("Room booked (basic): " + roomNumber + " by " + customerName);

            return "Booking successful";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error occurred";
        }
    }

    public static synchronized String bookRoomAdvanced(
            int roomNumber,
            String name,
            String email,
            String phone,
            LocalDate checkIn,
            LocalDate checkOut,
            int guests,
            double amenityAmount,
            String selectedAmenities)
    {
        try
        {
            if(name == null || name.trim().isEmpty())
            {
                return "Name required";
            }

            if(email == null || email.trim().isEmpty())
            {
                return "Email required";
            }

            if(phone == null || phone.trim().isEmpty())
            {
                return "Phone required";
            }

            if(checkIn == null || checkOut == null)
            {
                return "Select check-in and check-out dates";
            }

            if(checkOut.isBefore(checkIn) || checkOut.equals(checkIn))
            {
                return "Stay must be at least 1 night";
            }

            if(guests <= 0)
            {
                return "Guests must be at least 1";
            }

            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

            Connection conn = DBConnection.getConnection();

            String checkRoom = "SELECT status, price FROM rooms WHERE room_number=?";
            PreparedStatement ps = conn.prepareStatement(checkRoom);
            ps.setInt(1, roomNumber);

            ResultSet rs = ps.executeQuery();

            if(!rs.next())
            {
                return "Room does not exist";
            }

            String roomStatus = rs.getString("status");

            if(!roomStatus.equalsIgnoreCase("Available"))
            {
                return "Room is not available for booking";
            }

            double roomPrice = rs.getDouble("price");

            String limitCheck = "SELECT COUNT(*) FROM bookings WHERE email=? AND status='Booked'";
            PreparedStatement psLimit = conn.prepareStatement(limitCheck);
            psLimit.setString(1, email);

            ResultSet rsLimit = psLimit.executeQuery();
            rsLimit.next();

            if(rsLimit.getInt(1) >= 2)
            {
                return "Booking limit exceeded (max 2 active bookings)";
            }

            String duplicateCheck = "SELECT COUNT(*) FROM bookings WHERE email=? AND phone=? AND check_in=?";
            PreparedStatement psDup = conn.prepareStatement(duplicateCheck);
            psDup.setString(1, email);
            psDup.setString(2, phone);
            psDup.setDate(3, java.sql.Date.valueOf(checkIn));

            ResultSet rsDup = psDup.executeQuery();
            rsDup.next();

            if(rsDup.getInt(1) > 0)
            {
                return "Duplicate booking detected";
            }

            double totalAmount = roomPrice * nights;

            String insert = "INSERT INTO bookings " +
                    "(room_number, customer_name, email, phone, check_in, check_out, nights, guests, total_amount, status, amenity_amount, selected_amenities) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps2 = conn.prepareStatement(insert);
            ps2.setInt(1, roomNumber);
            ps2.setString(2, name);
            ps2.setString(3, email);
            ps2.setString(4, phone);
            ps2.setDate(5, java.sql.Date.valueOf(checkIn));
            ps2.setDate(6, java.sql.Date.valueOf(checkOut));
            ps2.setInt(7, (int) nights);
            ps2.setInt(8, guests);
            ps2.setDouble(9, totalAmount);
            ps2.setString(10, "Booked");
            ps2.setDouble(11, amenityAmount);
            ps2.setString(12, selectedAmenities);

            ps2.executeUpdate();

            String update = "UPDATE rooms SET status='Booked' WHERE room_number=?";
            PreparedStatement ps3 = conn.prepareStatement(update);
            ps3.setInt(1, roomNumber);
            ps3.executeUpdate();

            LogUtil.logAsync("Advanced booking: Room " + roomNumber + " by " + name);

            return "Booking successful | Room Cost = " + totalAmount + " | Amenities = " + amenityAmount;
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error in advanced booking";
        }
    }

    public static synchronized String checkoutRoom(int roomNumber)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String check = "SELECT status FROM rooms WHERE room_number = ?";
            PreparedStatement checkPs = conn.prepareStatement(check);
            checkPs.setInt(1, roomNumber);

            ResultSet rs = checkPs.executeQuery();

            if(!rs.next())
            {
                return "Room does not exist";
            }

            String currentStatus = rs.getString("status");

            if(currentStatus.equalsIgnoreCase("Available"))
            {
                return "Room is already available";
            }

            if(currentStatus.equalsIgnoreCase("Unavailable"))
            {
                return "Unavailable room cannot be checked out";
            }

            if(!BillDAO.isBillPaid(roomNumber))
            {
                return "Bill not paid. Please pay before checkout";
            }

            String updateRoom = "UPDATE rooms SET status = 'Available' WHERE room_number = ?";
            PreparedStatement roomPs = conn.prepareStatement(updateRoom);
            roomPs.setInt(1, roomNumber);
            roomPs.executeUpdate();

            String updateBooking = "UPDATE bookings SET status = 'Checked Out' WHERE room_number = ? AND status = 'Booked'";
            PreparedStatement bookingPs = conn.prepareStatement(updateBooking);
            bookingPs.setInt(1, roomNumber);
            bookingPs.executeUpdate();

            SerializationUtil.saveRooms(RoomDAO.getAllRooms());
            LogUtil.logAsync("Room checked out: " + roomNumber);

            return "Checkout successful";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error while checking out";
        }
    }
}

/**BookingDAO Flow (Short Explanation)**

        **1. bookRoom(roomNumber, customerName)**

        * Validate customer name
* Check room exists → fetch status
* If not available → reject
* Insert booking (basic details, status = Booked)
* Update room status → Booked
* Log action
* Return success

---

        **2. bookRoomAdvanced(...)**

        * Validate all inputs (name, email, phone, dates, guests)
* Ensure stay ≥ 1 night
* Calculate nights using ChronoUnit
* Check room exists + availability
* Fetch room price
* Apply constraints:

        * Max 2 active bookings per email
  * Prevent duplicate booking (same email + phone + date)
* Calculate total = price × nights
* Insert full booking (customer + dates + cost + amenities)
* Update room status → Booked
* Log action
* Return booking summary

---

        **3. checkoutRoom(roomNumber)**

        * Check room exists
* If already available → reject
* If unavailable → reject
* Check if bill is paid (BillDAO)
* If not paid → reject
* Update room status → Available
* Update booking status → Checked Out
* Save rooms (Serialization)
* Log action
* Return success

---

        **Overall Logic**

        * Ensures validation + constraints before booking
* Maintains room ↔ booking consistency
* Enforces payment before checkout
* Uses synchronized for thread safety
**/