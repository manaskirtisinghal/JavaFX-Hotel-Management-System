package dao;

import db.DBConnection;
import util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReviewDAO
{
    public static String addReview(int roomNumber, String name, int rating, String comment)
    {
        try
        {
            if(rating < 1 || rating > 5)
            {
                return "Rating must be between 1 and 5";
            }

            Connection conn = DBConnection.getConnection();

            String query = "INSERT INTO reviews (room_number, customer_name, rating, comment) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, roomNumber);
            ps.setString(2, name);
            ps.setInt(3, rating);
            ps.setString(4, comment);

            ps.executeUpdate();

            LogUtil.logAsync("Review added for room: " + roomNumber);

            return "Review submitted";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error adding review";
        }
    }

    public static String getReviewsByRoom(int roomNo)
    {
        StringBuilder sb = new StringBuilder();

        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM reviews WHERE room_number=? ORDER BY review_id DESC";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, roomNo);

            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                sb.append("User: ")
                  .append(rs.getString("customer_name"))
                  .append(" | Rating: ")
                  .append(rs.getInt("rating"))
                  .append("\n")
                  .append(rs.getString("comment"))
                  .append("\n-------------------------\n");
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return sb.toString();
    }

    public static double getAverageRating(int roomNumber)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT AVG(rating) AS avg_rating FROM reviews WHERE room_number=?";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, roomNumber);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                double avg = rs.getDouble("avg_rating");

                // If no reviews → SQL returns NULL → getDouble gives 0
                return avg;
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return 0; // No rating fallback
    }
}

/****ReviewDAO Flow (Short Explanation)**

 **1. addReview(roomNumber, name, rating, comment)**

 * Validate rating (must be 1–5)
 * Get DB connection
 * Insert review into reviews table (room, name, rating, comment)
 * Log action
 * Return success message

 ---

 **2. getReviewsByRoom(roomNo)**

 * Create StringBuilder
 * Fetch all reviews for given room (ORDER BY latest first)
 * Loop through ResultSet
 * Append: name + rating + comment in formatted string
 * Return combined review text

 ---

 **3. getAverageRating(roomNumber)**

 * Run query: AVG(rating) for that room
 * If result exists → return average
 * If no reviews → returns 0 (NULL handled)

 ---

 **Overall Logic**

 * Stores customer feedback
 * Retrieves reviews in readable format
 * Calculates average rating using SQL aggregation
**/