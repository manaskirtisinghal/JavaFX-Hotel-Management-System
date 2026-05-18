package dao;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AmenityDAO
{
    public static List<String> getAllAmenities()
    {
        List<String> list = new ArrayList<>();

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT name FROM amenities";
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                list.add(rs.getString("name"));
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return list;
    }

    public static double getAmenityPrice(String name)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT price FROM amenities WHERE name = ?";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, name);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
                return rs.getDouble("price");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return 0;
    }
}

/**
 amenities
 bills
 bookings
 reviews
 room_amenities
rooms
 * **/