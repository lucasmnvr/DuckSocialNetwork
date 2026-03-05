package Service;

import Domain.Event;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;

public final class AsyncEventService implements AutoCloseable
{
    private final ServiceEvent serviceEvent;
    private final ExecutorService executor;
    public AsyncEventService(ServiceEvent serviceEvent)
    {
        this.serviceEvent = Objects.requireNonNull(serviceEvent);
        this.executor = Executors.newFixedThreadPool(
                Math.max(2,Runtime.getRuntime().availableProcessors())
        );
    }
    public CompletableFuture<Void> addEventAsync(String type, String name)
    {
        return CompletableFuture.runAsync(() -> serviceEvent.service_add_event(type, name), executor);
    }
    public CompletableFuture<Void> deleteEventAsync(String name)
    {
        return CompletableFuture.runAsync(() -> serviceEvent.service_delete_event(name), executor);
    }
    public CompletableFuture<Void> subscribeAsync(String eventName, String username)
    {
        return CompletableFuture.runAsync(() -> serviceEvent.service_subscribe(eventName, username), executor);
    }
    public CompletableFuture<Void> unsubscribeAsync(String eventName, String username)
    {
        return CompletableFuture.runAsync(() -> serviceEvent.service_unsubscribe(eventName, username), executor);
    }
    public CompletableFuture<Void> notifySubscribersAsync(String eventName, String message)
    {
        return CompletableFuture.runAsync(() -> serviceEvent.service_notify_subscribers(eventName, message), executor);
    }
    public CompletableFuture<Void> startEventAsync(String eventName, Map<String, Object> params)
    {
        return CompletableFuture.runAsync(() -> serviceEvent.service_start_event(eventName, params), executor);
    }
    public CompletableFuture<List<Event>> getEventsAsync()
    {
        return CompletableFuture.supplyAsync(serviceEvent::service_get_events, executor);
    }
    @Override
    public void close()
    {
        executor.shutdown();
        try
        {
            if (!executor.awaitTermination(2,TimeUnit.SECONDS))
            {
                executor.shutdownNow();
            }
        }
        catch (InterruptedException e)
        {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
