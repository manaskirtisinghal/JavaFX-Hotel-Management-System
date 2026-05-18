package util;

import java.io.RandomAccessFile;
import java.time.LocalDateTime;

public class LogUtil
{
    private static final String LOG_FILE = "logs.txt";

    public static void logAsync(String message)
    {
        System.out.println("LOG CALLED: " + message);
        Thread t = new Thread(() ->
        {
            writeLog(message);
        });

        t.start();
    }

    public static synchronized void writeLog(String message)
    {
        System.out.println("WRITING LOG...");
        System.out.println("LOG FILE PATH: " + new java.io.File(LOG_FILE).getAbsolutePath());
        try
        {
            RandomAccessFile raf = new RandomAccessFile(LOG_FILE, "rw");
            raf.seek(raf.length());
            raf.writeBytes(LocalDateTime.now() + " - " + message + System.lineSeparator());
            raf.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}

//Basically write all back up through whatever
// action done like add a rome in log.txt