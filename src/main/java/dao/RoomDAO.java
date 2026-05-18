package dao;

import db.DBConnection;
import model.Room;
import util.SerializationUtil;
import util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO
{
    public static synchronized String addRoom(Room room)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String check = "SELECT * FROM rooms WHERE room_number = ?";
            PreparedStatement checkPs = conn.prepareStatement(check);
            checkPs.setInt(1, room.getRoomNumber());

            ResultSet rs = checkPs.executeQuery();

            if(rs.next())
            {
                return "Room number already exists";
            }

            String query = "INSERT INTO rooms (room_number, type, price, status) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, room.getRoomNumber());
            ps.setString(2, room.getType());
            ps.setDouble(3, room.getPrice());
            ps.setString(4, room.getStatus());

            ps.executeUpdate();

            SerializationUtil.saveRooms(getAllRooms());
            LogUtil.logAsync("Room added: " + room.getRoomNumber());

            return "Room added successfully";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error while adding room";
        }
    }

    public static ArrayList<Room> getAllRooms()
    {
        ArrayList<Room> list = new ArrayList<>();

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM rooms ORDER BY room_number";
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                int roomNumber = rs.getInt("room_number");
                String type = rs.getString("type");
                double price = rs.getDouble("price");
                String status = rs.getString("status");

                list.add(new Room(roomNumber, type, price, status));
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return list;
    }

    public static ArrayList<Room> getRecommendedRooms(double budget)
    {
        ArrayList<Room> list = new ArrayList<>();

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM rooms WHERE price <= ? AND status='Available'";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setDouble(1, budget);

            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                list.add(new Room(
                    rs.getInt("room_number"),
                    rs.getString("type"),
                    rs.getDouble("price"),
                    rs.getString("status")
                ));
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return list;
    }

    public static List<Room> getRecommendedRoomsAdvanced(double budget, String type)
    {
        List<Room> result = new ArrayList<>();

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM rooms WHERE status = 'Available' AND price <= ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setDouble(1, budget);

            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                Room r = new Room(
                        rs.getInt("room_number"),
                        rs.getString("type"),
                        rs.getDouble("price"),
                        rs.getString("status")
                );

                if(!type.equals("Any") && !r.getType().equalsIgnoreCase(type))
                {
                    continue;
                }

                result.add(r);
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return result;
    }

    public static synchronized String markRoomUnavailable(int roomNo)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String check = "SELECT status FROM rooms WHERE room_number = ?";
            PreparedStatement ps = conn.prepareStatement(check);
            ps.setInt(1, roomNo);

            ResultSet rs = ps.executeQuery();

            if(!rs.next())
            {
                return "Room does not exist";
            }

            String status = rs.getString("status");

            if(status.equalsIgnoreCase("Booked"))
            {
                return "Booked room cannot be marked unavailable";
            }

            if(status.equalsIgnoreCase("Unavailable"))
            {
                return "Room is already unavailable";
            }

            String update = "UPDATE rooms SET status = 'Unavailable' WHERE room_number = ?";
            PreparedStatement ps2 = conn.prepareStatement(update);
            ps2.setInt(1, roomNo);
            ps2.executeUpdate();

            SerializationUtil.saveRooms(getAllRooms());
            LogUtil.logAsync("Room marked unavailable: " + roomNo);

            return "Room marked as unavailable";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error updating room status";
        }
    }

    public static synchronized String markRoomAvailable(int roomNo)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String check = "SELECT status FROM rooms WHERE room_number = ?";
            PreparedStatement ps = conn.prepareStatement(check);
            ps.setInt(1, roomNo);

            ResultSet rs = ps.executeQuery();

            if(!rs.next())
            {
                return "Room does not exist";
            }

            String status = rs.getString("status");

            if(status.equalsIgnoreCase("Booked"))
            {
                return "Booked room cannot be directly marked available";
            }

            if(status.equalsIgnoreCase("Available"))
            {
                return "Room is already available";
            }

            String update = "UPDATE rooms SET status = 'Available' WHERE room_number = ?";
            PreparedStatement ps2 = conn.prepareStatement(update);
            ps2.setInt(1, roomNo);
            ps2.executeUpdate();

            SerializationUtil.saveRooms(getAllRooms());
            LogUtil.logAsync("Room marked available: " + roomNo);

            return "Room marked as available";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error updating room status";
        }
    }

    public static String deleteRoom(int roomNo)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String checkQuery = "SELECT status FROM rooms WHERE room_number=?";
            PreparedStatement ps1 = conn.prepareStatement(checkQuery);
            ps1.setInt(1, roomNo);

            ResultSet rs = ps1.executeQuery();

            if(rs.next())
            {
                String status = rs.getString("status");

                if(!status.trim().equalsIgnoreCase("Available"))
                {
                    return "Only available rooms can be deleted";
                }
            }
            else
            {
                return "Room does not exist";
            }

            String deleteQuery = "DELETE FROM rooms WHERE room_number=?";
            PreparedStatement ps2 = conn.prepareStatement(deleteQuery);
            ps2.setInt(1, roomNo);
            ps2.executeUpdate();

            SerializationUtil.saveRooms(getAllRooms());
            LogUtil.logAsync("Room deleted: " + roomNo);

            return "Room deleted successfully";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error deleting room";
        }
    }
}

/**RoomDAO Flow (Short Explanation)**

 **1. addRoom(Room room)**

 * Check if room already exists (by room_number)
 * If exists → reject
 * Insert new room (number, type, price, status)
 * Save rooms using Serialization
 * “Serialization is used to convert the list of Room objects into a byte stream and store it in a file. In this project,
 * after every modification like add, delete, or update, the latest room data is fetched from the database and
 * saved into a serialized file for backup and quick access.”
 * Log action
 * Return success

 ---

 **2. getAllRooms()**

 * Fetch all rooms from DB (ORDER BY room_number)
 * Loop through ResultSet
 * Create Room objects and add to list
 * Return list

 ---

 **3. getRecommendedRooms(budget)**

 * Fetch rooms with price ≤ budget AND status = Available
 * Convert to Room objects
 * Return list

 ---

 **4. getRecommendedRoomsAdvanced(budget, type)**

 * Fetch available rooms within budget
 * Apply type filter in Java (skip if not matching)
 * Return filtered list

 ---

 **5. markRoomUnavailable(roomNo)**

 * Check room exists
 * If Booked → reject
 * If already Unavailable → reject
 * Update status → Unavailable
 * Save + log
 * Return success

 ---

 **6. markRoomAvailable(roomNo)**

 * Check room exists
 * If Booked → reject
 * If already Available → reject
 * Update status → Available
 * Save + log
 * Return success

 ---

 **7. deleteRoom(roomNo)**

 * Check room exists
 * Only allow deletion if status = Available
 * Delete from DB
 * Save + log
 * Return success

 ---

 **Overall Logic**

 * Manages room lifecycle (add, view, update, delete)
 * Maintains status integrity (Available / Booked / Unavailable)
 * Uses validation + constraints before operations
 * Syncs DB with serialization + logging
**/