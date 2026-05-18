package thread;

import javafx.application.Platform;

public class AutoRefreshTask extends Thread
{
    private Runnable action;
    private boolean running = true;

    public AutoRefreshTask(Runnable action)
    {
        this.action = action;
    }

    @Override
    public void run()
    {
        while(running)
        {
            try
            {
                Thread.sleep(4000);

                Platform.runLater(() ->
                {
                    action.run();
                });
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    public void stopTask()
    {
        running = false;
    }
}

/*
* **AutoRefreshTask Flow (Short Explanation)**

* Custom thread that runs continuously in background
* Sleeps for 4 seconds in each cycle
* Uses Platform.runLater() to safely update JavaFX UI
* Executes given action (Runnable) repeatedly
* Can be stopped using running flag

---

**Logic in Project**

* Used for auto-refreshing UI (rooms, bookings, dashboard)
* Avoids manual refresh button clicks
* Ensures UI updates happen on JavaFX Application Thread

---

**Concepts Used**

* Multithreading (Thread class)
* Runnable (functional interface for task logic)
* Platform.runLater() (UI thread safety)
* Controlled loop using boolean flag

* */