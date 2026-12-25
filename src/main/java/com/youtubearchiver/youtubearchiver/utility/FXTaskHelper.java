package com.youtubearchiver.youtubearchiver.utility;

import YoutubeArchiverDatabase.Utility.ApplicationLog;
import javafx.application.Platform;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FXTaskHelper
{
    /// Runs list of tasks on a virtual thread (avoiding platform threads). These are handled
    /// in a try / catch. Should those complete successfully, the virtual thread is then closed; and the
    /// method returns. If there is an exception, the error handler is run on a platform thread (UI).
    /// @param tasks Long running task(s) to put on the virtual (background) thread
    /// @param successHandler UI-related success callback
    /// @param errorHandler UI-related error callback
    public static <TIn, TOut> void RunAsync(Runnable successHandler, Consumer<Throwable> errorHandler, FXTask<TIn, TOut>...tasks)
    {
        var error = new AtomicReference<Throwable>(null);

        // Virtual Thread:  Allows platform threads to process while long running operation
        //                  takes place.
        try
        {
            // -> Virtual Thread (start)
            Thread.startVirtualThread(() ->
            {
                // Task Sequence...
                for (FXTask<TIn, TOut> task : tasks)
                {
                    // Execute (sync) (virtual thread)
                    var result = task.run();

                    // TODO: Add some functions in the task to handle exceptions during the run for reporting
                    // Optional: Stop the series if a task failed or was cancelled
//                    if (!result)
//                    {
//                        break;
//                    }
                }

                // -> Main Thread
                Platform.runLater(() -> {

                    // Error
                    if (error.get() != null)
                        errorHandler.accept(error.get());

                    // Success
                    else
                        successHandler.run();
                });
            });
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error running task:  " + e.getMessage(), e);

            // -> Error Handler
            errorHandler.accept(e);
        }
    }

    /// Runs supplier, then consumer, on a virtual thread (avoiding platform threads). These are handled
    /// in a try / catch. Should those complete successfully, the virtual thread is then closed; and the
    /// method returns. If there is an exception, the error handler is run on a platform thread (UI).
    public static <T> void RunAsync(Runnable successHandler,
                                    Consumer<Throwable> errorHandler,
                                    Supplier<T> supplier,
                                    Consumer<T> consumer)
    {
        var error = new AtomicReference<Throwable>(null);

        // Virtual Thread:  Allows platform threads to process while long running operation
        //                  takes place.
        try
        {
            // -> Virtual Thread (start)
            Thread.startVirtualThread(() ->
            {
                // Run Supplier (sync)
                var result = supplier.get();

                // Run Consumer (sync)
                consumer.accept(result);

                // -> Main Thread (Success!)
                Platform.runLater(successHandler);
            });
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error running task:  " + e.getMessage(), e);

            // -> Error Handler
            errorHandler.accept(e);
        }
    }
}
