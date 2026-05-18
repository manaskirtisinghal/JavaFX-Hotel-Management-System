package service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.LinkedList;
import java.util.List;

public class ActivityService
{
    private static final String LOG_FILE = "resources/data/logs.txt";

    public static List<String> getRecentActivities()
    {
        LinkedList<String> list = new LinkedList<>();

        try
        {
            BufferedReader br = new BufferedReader(new FileReader(LOG_FILE));

            String line;

            while((line = br.readLine()) != null)
            {
                list.addFirst(line); // latest first

                if(list.size() >= 10) // limit
                {
                    break;
                }
            }

            br.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return list;
    }
}

/**
 * **ActivityService Flow (Short Explanation)**
 *
 * **getRecentActivities()**
 *
 * * Reads log file (`logs.txt`) using BufferedReader
 * * Iterates line by line
 * * Adds each line at the beginning of list (latest first using addFirst)
 * * Stops after 10 entries (limit applied)
 * * Returns list of recent activities
 *
 * ---
 *
 * **Logic in Project**
 *
 * * Logs are generated using LogUtil (async logging)
 * * This service reads those logs
 * * Displays recent system actions (booking, billing, room updates) in UI/dashboard
 *
 * ---
 *
 * **Overall Concept**
 *
 * * File handling + LinkedList usage
 * * Reverses order to show latest activities first
 * * Limits output for performance and UI clarity*/