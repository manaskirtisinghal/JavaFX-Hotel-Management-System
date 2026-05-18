package service;

import db.DBConnection;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ComplaintService
{
    private static final String FILE = "data/complaints.txt";

    public static String addComplaint(int roomNo, String name, String issue)
    {
        System.out.println("Writing to: " + new File(FILE).getAbsolutePath());
        try
        {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM bookings WHERE room_number=? AND LOWER(TRIM(customer_name)) = LOWER(TRIM(?)) AND status='Booked'";
            //String query = "SELECT * FROM bookings WHERE room_number=? AND customer_name=? AND status='Booked'";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, roomNo);
            ps.setString(2, name);

            ResultSet rs = ps.executeQuery();

            if(!rs.next())
            {
                return "Invalid: Room not booked or name mismatch";
            }

            File file = new File(FILE);
            file.getParentFile().mkdirs();
            file.createNewFile();

            FileWriter fw = new FileWriter(file, true);

            fw.write(java.time.LocalDateTime.now() +
                    " | Room " + roomNo +
                    " | " + name +
                    " | " + issue +
                    " | OPEN\n");

            fw.close();

            return "Complaint submitted";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error submitting complaint";
        }
    }

    public static List<String> getComplaints()
    {
        List<String> list = new ArrayList<>();

        try
        {
            File file = new File(FILE);

            if(!file.exists())
            {
                return list; // return empty list safely
            }

            BufferedReader br = new BufferedReader(new FileReader(file));

            String line;

            while((line = br.readLine()) != null)
            {
                list.add( line);
            }

            br.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return list;
    }

    public static void resolveComplaint(int index)
    {
        try
        {
            File file = new File(FILE);
            BufferedReader br = new BufferedReader(new FileReader(file));

            List<String> lines = new ArrayList<>();
            String line;

            while((line = br.readLine()) != null)
            {
                lines.add(line);
            }

            br.close();

            if(index >= 0 && index < lines.size())
            {
                String updated = lines.get(index).replace("OPEN", "RESOLVED");
                lines.set(index, updated);
            }

            FileWriter fw = new FileWriter(file);

            for(String l : lines)
            {
                fw.write(l + "\n");
            }

            fw.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}