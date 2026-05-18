package view;

import service.ComplaintService;
import service.DashboardService;
import dao.AmenityDAO;
import dao.BillDAO;
import dao.BookingDAO;
import dao.ReviewDAO;
import dao.RoomDAO;
import javafx.scene.layout.HBox;
import model.Room;

import javafx.scene.chart.*;
import javafx.geometry.Pos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class DashboardView
{
    private static TableView<Room> tableRef;

    public static void show(Stage stage)
    {
        TabPane tabPane = new TabPane();

        /* ================= ADD ROOM ================= */

        TextField roomNoField = new TextField();
        roomNoField.setPromptText("Room Number");

        TextField typeField = new TextField();
        typeField.setPromptText("Room Type");

        TextField priceField = new TextField();
        priceField.setPromptText("Price");

        Button addBtn = new Button("Add Room");
        Label addMsg = new Label();

        addBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(roomNoField.getText());
                String type = typeField.getText();
                double price = Double.parseDouble(priceField.getText());

                Room room = new Room(roomNo, type, price, "Available");

                addMsg.setText(RoomDAO.addRoom(room));
                refreshTable();
            }
            catch(Exception ex)
            {
                addMsg.setText("Invalid input");
            }
        });

        VBox addBox = new VBox(10, roomNoField, typeField, priceField, addBtn, addMsg);
        addBox.setStyle("-fx-padding:20;");
        Tab addTab = new Tab("Add Room", addBox);

        /* ================= BOOKING ================= */

        TextField roomField = new TextField();
        roomField.setPromptText("Room Number");

        TextField nameField = new TextField();
        nameField.setPromptText("Customer Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        DatePicker checkIn = new DatePicker();
        checkIn.setPromptText("Check In");

        DatePicker checkOut = new DatePicker();
        checkOut.setPromptText("Check Out");

        TextField guestsField = new TextField();
        guestsField.setPromptText("Guests");

        Label amenityLabel = new Label("Amenities");

        CheckBox wifi = new CheckBox("WiFi");
        CheckBox ac = new CheckBox("AC/Heater");
        CheckBox breakfast = new CheckBox("Breakfast");
        CheckBox pool = new CheckBox("Swimming Pool");
        CheckBox bed = new CheckBox("Extra Bed");

        Button bookBtn = new Button("Book Room");
        Button checkoutBtn = new Button("Checkout");

        Label msg = new Label();

        /* ================= RECOMMEND / REVIEW AREA ================= */

        TextField budgetField = new TextField();
        budgetField.setPromptText("Budget");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Any", "Standard", "Deluxe", "Suite");
        typeBox.setValue("Any");

        TextArea suggestArea = new TextArea();
        suggestArea.setWrapText(true);

        Button suggestBtn = new Button("Smart Suggest");

        suggestBtn.setOnAction(e ->
        {
            try
            {
                double budget = Double.parseDouble(budgetField.getText());
                String type = typeBox.getValue();

                List<Room> rooms = RoomDAO.getRecommendedRoomsAdvanced(budget, type);

                StringBuilder sb = new StringBuilder();

                for(Room r : rooms)
                {
                    double W = budget * 0.05; // 5% of budget
                    double rating = ReviewDAO.getAverageRating(r.getRoomNumber());
                    double score = (budget - r.getPrice()) + (rating * W);

                    sb.append("Room ")
                      .append(r.getRoomNumber())
                      .append(" | ")
                      .append(r.getType())
                      .append(" | ₹")
                      .append(r.getPrice())
                      .append(" | Score: ")
                      .append(score)
                      .append("\n");
                }

                if(sb.length() == 0)
                {
                    suggestArea.setText("No match found");
                }
                else
                {
                    suggestArea.setText(sb.toString());
                }
            }
            catch(Exception ex)
            {
                suggestArea.setText("Invalid input");
            }
        });

        Button viewReviewBtn = new Button("View Reviews");

        viewReviewBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(roomField.getText());

                String reviews = ReviewDAO.getReviewsByRoom(roomNo);

                if(reviews == null || reviews.trim().isEmpty())
                {
                    suggestArea.setText("No reviews yet");
                }
                else
                {
                    suggestArea.setText(reviews);
                }
            }
            catch(Exception ex)
            {
                suggestArea.setText("Enter valid room number");
            }
        });

        /* ================= BOOK ACTION ================= */

        bookBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(roomField.getText());

                double amenityCost = 0;
                StringBuilder selectedAmenities = new StringBuilder();

                if(wifi.isSelected())
                {
                    amenityCost += AmenityDAO.getAmenityPrice("WiFi");
                    selectedAmenities.append("WiFi, ");
                }

                if(ac.isSelected())
                {
                    amenityCost += AmenityDAO.getAmenityPrice("AC");
                    selectedAmenities.append("AC, ");
                }

                if(breakfast.isSelected())
                {
                    amenityCost += AmenityDAO.getAmenityPrice("Breakfast");
                    selectedAmenities.append("Breakfast, ");
                }

                if(pool.isSelected())
                {
                    amenityCost += AmenityDAO.getAmenityPrice("Swimming Pool");
                    selectedAmenities.append("Swimming Pool, ");
                }

                if(bed.isSelected())
                {
                    amenityCost += AmenityDAO.getAmenityPrice("Extra Bed");
                    selectedAmenities.append("Extra Bed, ");
                }

                String amenitiesText = selectedAmenities.toString();
                if(amenitiesText.endsWith(", "))
                {
                    amenitiesText = amenitiesText.substring(0, amenitiesText.length() - 2);
                }

                String result = BookingDAO.bookRoomAdvanced(
                        roomNo,
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        checkIn.getValue(),
                        checkOut.getValue(),
                        Integer.parseInt(guestsField.getText()),
                        amenityCost,
                        amenitiesText
                );

                msg.setText(result);
                refreshTable();
            }
            catch(Exception ex)
            {
                msg.setText("Invalid input");
            }
        });

        /* ================= CHECKOUT ACTION ================= */

        checkoutBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(roomField.getText());

                String billStatus = BillDAO.getBillStatus(roomNo);

                if(!BillDAO.isBillPaid(roomNo))
                {
                    msg.setText("Checkout blocked. " + billStatus);
                    return;
                }

                TextInputDialog ratingDialog = new TextInputDialog();
                ratingDialog.setTitle("Rating");
                ratingDialog.setHeaderText("Enter rating (1-5)");

                String ratingValue = ratingDialog.showAndWait().orElse("");
                if(ratingValue.trim().isEmpty())
                {
                    msg.setText("Checkout cancelled");
                    return;
                }

                int rating = Integer.parseInt(ratingValue);

                TextInputDialog commentDialog = new TextInputDialog();
                commentDialog.setTitle("Review");
                commentDialog.setHeaderText("Enter review");

                String comment = commentDialog.showAndWait().orElse("");

                ReviewDAO.addReview(roomNo, nameField.getText(), rating, comment);

                String result = BookingDAO.checkoutRoom(roomNo);
                msg.setText(result + " + Review saved");

                refreshTable();
            }
            catch(Exception ex)
            {
                msg.setText("Error");
            }
        });

        VBox bookingContent = new VBox(
                10,
                new Label("Booking Details"),
                roomField, nameField, emailField, phoneField,
                checkIn, checkOut, guestsField,
                amenityLabel, wifi, ac, breakfast, pool, bed,
                bookBtn, checkoutBtn,
                new Label("Recommendation / Reviews"),
                budgetField, typeBox, suggestBtn, viewReviewBtn, suggestArea,
                msg
        );

        bookingContent.setStyle("-fx-padding:20;");

        ScrollPane scroll = new ScrollPane(bookingContent);
        scroll.setFitToWidth(true);

        Tab bookTab = new Tab("Booking", scroll);

        /* ================= VIEW ROOMS ================= */

        tableRef = new TableView<>();

        TableColumn<Room, Integer> c1 = new TableColumn<>("Room");
        c1.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getRoomNumber()).asObject());

        TableColumn<Room, String> c2 = new TableColumn<>("Type");
        c2.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getType()));

        TableColumn<Room, Double> c3 = new TableColumn<>("Price");
        c3.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getPrice()).asObject());

        TableColumn<Room, String> c4 = new TableColumn<>("Status");
        c4.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getStatus()));

        tableRef.getColumns().addAll(c1, c2, c3, c4);

        refreshTable();

        VBox viewBox = new VBox(tableRef);
        viewBox.setStyle("-fx-padding:20;");
        Tab viewTab = new Tab("View Rooms", viewBox);

        /* ================= BILLING ================= */

        TextField billRoom = new TextField();
        billRoom.setPromptText("Room Number");

        TextArea billArea = new TextArea();
        billArea.setWrapText(true);

        Button billGenerateBtn = new Button("Generate Bill");
        Button billPayBtn = new Button("Pay Bill");
        Button billStatusBtn = new Button("Check Bill Status");

        billGenerateBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(billRoom.getText());
                billArea.setText(BillDAO.generateBill(roomNo));
            }
            catch(Exception ex)
            {
                billArea.setText("Invalid input");
            }
        });

        billPayBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(billRoom.getText());
                billArea.setText(BillDAO.payBill(roomNo));
            }
            catch(Exception ex)
            {
                billArea.setText("Invalid input");
            }
        });

        billStatusBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(billRoom.getText());
                billArea.setText(BillDAO.getBillStatus(roomNo));
            }
            catch(Exception ex)
            {
                billArea.setText("Invalid input");
            }
        });

        VBox billBox = new VBox(10, billRoom, billGenerateBtn, billPayBtn, billStatusBtn, billArea);
        billBox.setStyle("-fx-padding:20;");
        Tab billTab = new Tab("Billing", billBox);

        /* ================= OPERATIONS ================= */

        TextField opRoomField = new TextField();
        opRoomField.setPromptText("Room Number");

        Button markUnavailableBtn = new Button("Mark Unavailable");
        Button markAvailableBtn = new Button("Mark Available");

        Label opMsg = new Label();

        markUnavailableBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(opRoomField.getText());
                opMsg.setText(RoomDAO.markRoomUnavailable(roomNo));
                refreshTable();
            }
            catch(Exception ex)
            {
                opMsg.setText("Invalid room number");
            }
        });

        markAvailableBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(opRoomField.getText());
                opMsg.setText(RoomDAO.markRoomAvailable(roomNo));
                refreshTable();
            }
            catch(Exception ex)
            {
                opMsg.setText("Invalid room number");
            }
        });

        VBox operationsBox = new VBox(10, opRoomField, markUnavailableBtn, markAvailableBtn, opMsg);
        operationsBox.setStyle("-fx-padding:20;");
        Tab operationsTab = new Tab("Room Operations", operationsBox);

        /*===Analytics Tab=======*/
        // Labels
        Label totalRoomsLbl = new Label();
        Label availableLbl = new Label();
        Label occupiedLbl = new Label();
        Label revenueLbl = new Label();

        // Style (matches my dark UI)
        totalRoomsLbl.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        availableLbl.setStyle("-fx-text-fill: #00ffcc;");
        occupiedLbl.setStyle("-fx-text-fill: #ff6666;");
        revenueLbl.setStyle("-fx-text-fill: #ffd700;");

        // Pie Chart
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Room Status");

        // Line Chart (visual only, no DB dependency)
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Revenue Trend");

        lineChart.getData().clear();
        lineChart.getData().add(service.DashboardService.getRevenueSeries());

       // Refresh Button
        Button refreshBtn = new Button("Refresh Dashboard");

        refreshBtn.setOnAction(e ->
        {
            int total = service.DashboardService.getTotalRooms();
            int available = service.DashboardService.getAvailableRooms();
            int occupied = service.DashboardService.getOccupiedRooms();
            double revenue = service.DashboardService.getTotalRevenue();

            totalRoomsLbl.setText("Total Rooms: " + total);
            availableLbl.setText("Available: " + available);
            occupiedLbl.setText("Occupied: " + occupied);
            revenueLbl.setText("Revenue: ₹" + revenue);

            pieChart.getData().clear();
            pieChart.getData().add(new PieChart.Data("Available", available));
            pieChart.getData().add(new PieChart.Data("Occupied", occupied));
        });

        // Load initially--Runs refresh logic above when automatically screen loads
        refreshBtn.fire();

        // Layout
        VBox statsBox = new VBox(10, totalRoomsLbl, availableLbl, occupiedLbl, revenueLbl);
        statsBox.setAlignment(Pos.CENTER_LEFT);

        HBox chartBox = new HBox(20, pieChart, lineChart);

        VBox analyticsLayout = new VBox(20,
                new Label("Analytics Dashboard"),
                statsBox,
                chartBox,
                refreshBtn
        );

        analyticsLayout.setStyle(
                "-fx-padding:20;" +
                        "-fx-background-color: rgba(0,0,0,0.6);" +
                        "-fx-background-radius:10;"
        );

        Tab analyticsTab = new Tab("Analytics", analyticsLayout);

        /*====Complaint Tab=====*/
        TextField roomNoFieldC = new TextField();
        roomNoFieldC.setPromptText("Room Number");

        TextField nameFieldC = new TextField();
        nameFieldC.setPromptText("Customer Name");

        TextField issueField = new TextField();
        issueField.setPromptText("Complaint");

        Button submitBtn = new Button("Submit Complaint");
        Button resolveBtn = new Button("Mark Resolved");

        ListView<String> complaintList = new ListView<>();

        Label msgC = new Label();

        submitBtn.setOnAction(e ->
        {
            try
            {
                int roomNo = Integer.parseInt(roomNoFieldC.getText());

                String result = service.ComplaintService.addComplaint(
                        roomNo,
                        nameFieldC.getText(),
                        issueField.getText()
                );

                msgC.setText(result);

                List<String> temp = ComplaintService.getComplaints();
                java.util.Collections.reverse(temp);
                complaintList.getItems().setAll(temp);

                roomNoFieldC.clear();
                nameFieldC.clear();
                issueField.clear();
            }
            catch(Exception ex)
            {
                msgC.setText("Invalid input");
            }
        });

        resolveBtn.setOnAction(e ->
        {
            int index = complaintList.getSelectionModel().getSelectedIndex();

            if(index < 0)
            {
                msgC.setText("Select complaint first");
                return;
            }

            int actualIndex = ComplaintService.getComplaints().size() - 1 - index;
            service.ComplaintService.resolveComplaint(actualIndex);

            complaintList.getItems().setAll(service.ComplaintService.getComplaints());
            msgC.setText("Marked as resolved");
        });

// Load
        complaintList.getItems().setAll(service.ComplaintService.getComplaints());

        VBox complaintBox = new VBox(10,
                new Label("Complaint Management"),
                roomNoFieldC,
                nameFieldC,
                issueField,
                submitBtn,
                resolveBtn,
                complaintList,
                msgC
        );

        Tab complaintTab = new Tab("Complaints", complaintBox);
        /* ================= ROOT ================= */

        tabPane.getTabs().addAll(addTab, bookTab, viewTab, billTab, operationsTab, analyticsTab, complaintTab);

        Label title = new Label("Hotel Management System");

        VBox root = new VBox(10, title, tabPane);

        String imagePath = DashboardView.class
                .getResource("/images/bg.jpg")
                .toExternalForm();

        root.setStyle(
                "-fx-background-image: url('" + imagePath + "');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center center;"
        );
        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
                DashboardView.class.getResource("/style.css").toExternalForm()
        );
        stage.setScene(scene);
        stage.setTitle("Dashboard");
        stage.show();
    }

    private static void refreshTable()
    {
        ObservableList<Room> data =
                FXCollections.observableArrayList(RoomDAO.getAllRooms());

        tableRef.setItems(data);
    }
}