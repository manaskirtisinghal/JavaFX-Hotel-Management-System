package service;

import dao.RoomDAO;
import db.DBConnection;
import model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class DashboardService
{
    public static int getTotalRooms()
    {
        return RoomDAO.getAllRooms().size();
    }

    public static int getAvailableRooms()
    {
        int count = 0;

        for(Room r : RoomDAO.getAllRooms())
        {
            if(r.getStatus().equalsIgnoreCase("Available"))
            {
                count++;
            }
        }

        return count;
    }

    public static int getOccupiedRooms()
    {
        int count = 0;

        for(Room r : RoomDAO.getAllRooms())
        {
            if(r.getStatus().equalsIgnoreCase("Booked"))
            {
                count++;
            }
        }

        return count;
    }

    public static double getTotalRevenue()
    {
        double total = 0;

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT SUM(total_amount + amenity_amount) AS revenue FROM bookings";
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                total = rs.getDouble("revenue");
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return total;
    }

    public static javafx.scene.chart.XYChart.Series<String, Number> getRevenueSeries()
    {
        javafx.scene.chart.XYChart.Series<String, Number> series =
                new javafx.scene.chart.XYChart.Series<>();

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT id, total_amount + amenity_amount AS total " +
                    "FROM bookings ORDER BY id DESC LIMIT 5";

            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                String label = "B" + rs.getInt("id");
                double value = rs.getDouble("total");

                series.getData().add(new javafx.scene.chart.XYChart.Data<>(label, value));
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return series;
    }
}