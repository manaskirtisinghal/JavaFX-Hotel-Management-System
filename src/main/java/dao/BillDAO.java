package dao;

import db.DBConnection;
import util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BillDAO
{
    public static String generateBill(int roomNumber)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String bookingQuery = "SELECT * FROM bookings WHERE room_number=? AND status='Booked' ORDER BY id DESC LIMIT 1";
            PreparedStatement bookingPs = conn.prepareStatement(bookingQuery);
            bookingPs.setInt(1, roomNumber);

            ResultSet bookingRs = bookingPs.executeQuery();

            if(!bookingRs.next())
            {
                return "No active booking found";
            }

            int bookingId = bookingRs.getInt("id");
            String name = bookingRs.getString("customer_name");
            String email = bookingRs.getString("email");
            String phone = bookingRs.getString("phone");
            double roomAmount = bookingRs.getDouble("total_amount");
            double amenityAmount = bookingRs.getDouble("amenity_amount");

            double baseAmount = roomAmount + amenityAmount;
            double tax = baseAmount * 0.10;
            double total = baseAmount + tax;

            String existingBillQuery = "SELECT * FROM bills WHERE booking_id=? ORDER BY bill_id DESC LIMIT 1";
            PreparedStatement existingPs = conn.prepareStatement(existingBillQuery);
            existingPs.setInt(1, bookingId);

            ResultSet existingRs = existingPs.executeQuery();

            if(existingRs.next())
            {
                return "Bill Already Exists\n\nCustomer: " + existingRs.getString("customer_name")
                        + "\nBase: " + existingRs.getDouble("base_amount")
                        + "\nTax: " + existingRs.getDouble("tax")
                        + "\nTotal: " + existingRs.getDouble("total")
                        + "\nStatus: " + existingRs.getString("payment_status");
            }

            String insert = "INSERT INTO bills (booking_id, room_number, customer_name, email, phone, base_amount, tax, total, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps2 = conn.prepareStatement(insert);

            ps2.setInt(1, bookingId);
            ps2.setInt(2, roomNumber);
            ps2.setString(3, name);
            ps2.setString(4, email);
            ps2.setString(5, phone);
            ps2.setDouble(6, baseAmount);
            ps2.setDouble(7, tax);
            ps2.setDouble(8, total);
            ps2.setString(9, "Unpaid");

            ps2.executeUpdate();

            LogUtil.logAsync("Bill generated for room: " + roomNumber);

            return "Bill Generated\n\nCustomer: " + name +
                    "\nRoom Charges: " + roomAmount +
                    "\nAmenity Charges: " + amenityAmount +
                    "\nBase: " + baseAmount +
                    "\nTax: " + tax +
                    "\nTotal: " + total +
                    "\nStatus: Unpaid";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error generating bill";
        }
    }

    public static String payBill(int roomNumber)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String bookingQuery = "SELECT id FROM bookings WHERE room_number=? AND status='Booked' ORDER BY id DESC LIMIT 1";
            PreparedStatement bookingPs = conn.prepareStatement(bookingQuery);
            bookingPs.setInt(1, roomNumber);

            ResultSet bookingRs = bookingPs.executeQuery();

            if(!bookingRs.next())
            {
                return "No active booking found";
            }

            int bookingId = bookingRs.getInt("id");

            String billQuery = "SELECT payment_status FROM bills WHERE booking_id=? ORDER BY bill_id DESC LIMIT 1";
            PreparedStatement billPs = conn.prepareStatement(billQuery);
            billPs.setInt(1, bookingId);

            ResultSet billRs = billPs.executeQuery();

            if(!billRs.next())
            {
                return "Generate the bill first";
            }

            String paymentStatus = billRs.getString("payment_status");

            if(paymentStatus.equalsIgnoreCase("Paid"))
            {
                return "Bill is already paid";
            }

            String update = "UPDATE bills SET payment_status='Paid', paid_at=NOW() WHERE booking_id=?";
            PreparedStatement updatePs = conn.prepareStatement(update);
            updatePs.setInt(1, bookingId);
            updatePs.executeUpdate();

            LogUtil.logAsync("Bill paid for room: " + roomNumber);

            return "Bill marked as paid";
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error while paying bill";
        }
    }

    public static boolean isBillPaid(int roomNumber)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String bookingQuery = "SELECT id FROM bookings WHERE room_number=? AND status='Booked' ORDER BY id DESC LIMIT 1";
            PreparedStatement bookingPs = conn.prepareStatement(bookingQuery);
            bookingPs.setInt(1, roomNumber);

            ResultSet bookingRs = bookingPs.executeQuery();

            if(!bookingRs.next())
            {
                return false;
            }

            int bookingId = bookingRs.getInt("id");

            String billQuery = "SELECT payment_status FROM bills WHERE booking_id=? ORDER BY bill_id DESC LIMIT 1";
            PreparedStatement billPs = conn.prepareStatement(billQuery);
            billPs.setInt(1, bookingId);

            ResultSet billRs = billPs.executeQuery();

            if(!billRs.next())
            {
                return false;
            }

            return billRs.getString("payment_status").equalsIgnoreCase("Paid");
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return false;
        }
    }

    public static String getBillStatus(int roomNumber)
    {
        try
        {
            Connection conn = DBConnection.getConnection();

            String bookingQuery = "SELECT id FROM bookings WHERE room_number=? AND status='Booked' ORDER BY id DESC LIMIT 1";
            PreparedStatement bookingPs = conn.prepareStatement(bookingQuery);
            bookingPs.setInt(1, roomNumber);

            ResultSet bookingRs = bookingPs.executeQuery();

            if(!bookingRs.next())
            {
                return "No active booking found";
            }

            int bookingId = bookingRs.getInt("id");

            String billQuery = "SELECT * FROM bills WHERE booking_id=? ORDER BY bill_id DESC LIMIT 1";
            PreparedStatement billPs = conn.prepareStatement(billQuery);
            billPs.setInt(1, bookingId);

            ResultSet rs = billPs.executeQuery();

            if(!rs.next())
            {
                return "Bill not generated yet";
            }

            return "Customer: " + rs.getString("customer_name")
                    + "\nBase: " + rs.getDouble("base_amount")
                    + "\nTax: " + rs.getDouble("tax")
                    + "\nTotal: " + rs.getDouble("total")
                    + "\nPayment Status: " + rs.getString("payment_status");
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return "Error getting bill status";
        }


    }
}

/**BillDAO Flow (Short Explanation)**

        **1. generateBill(roomNumber)**

        * Fetch latest active booking (ORDER BY id DESC LIMIT 1)
* If none → return “No active booking”
        * Extract customer + amount details
* Calculate: base = room + amenity, tax = 10%, total = base + tax
* Check if bill already exists
* If exists → return existing bill (avoid duplicate)
* Else insert new bill with status “Unpaid”
        * Log and return bill details

---

        **2. payBill(roomNumber)**

        * Fetch latest booking → get bookingId
* If none → return error
* Check bill status
* If no bill → “Generate bill first”
        * If already paid → return message
* Else update payment_status = “Paid”
        * Log and return success

---

        **3. isBillPaid(roomNumber)**

        * Fetch latest booking
* Fetch bill status
* Return true if “Paid”, else false

        ---

        **4. getBillStatus(roomNumber)**

        * Fetch latest booking
* Fetch latest bill
* If none → “Bill not generated”
        * Else return customer + base + tax + total + status

---

        **Overall Logic**

        * Always works on latest booking using ORDER BY DESC LIMIT 1
        * Prevents duplicate bills
* Maintains full billing lifecycle: generate → pay → check status
**/