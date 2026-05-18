package util;

import model.Room;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class SerializationUtil
{
    private static final String FILE_PATH = "resources/data/rooms_backup.ser";

    public static void saveRooms(ArrayList<Room> rooms)
    {
        try
        {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_PATH));
            out.writeObject(new ArrayList<>(rooms));
            out.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Room> loadRooms()
    {
        try
        {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_PATH));
            ArrayList<Room> rooms = (ArrayList<Room>) in.readObject();
            in.close();
            return rooms;
        }
        catch(Exception e)
        {
            return new ArrayList<>();
        }
    }
}

/**
 * Serialization is used to convert the list of Room objects into a byte stream
 * and store it in a file. In this project, after every modification like add
 * , delete, or update, the latest room data is fetched from the database and
 * saved into a serialized file for backup and quick access.*/