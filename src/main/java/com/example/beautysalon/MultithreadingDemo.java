
package com.example.beautysalon;

import com.example.beautysalon.model.Client;
import com.example.beautysalon.storage.BeautySalonStorage;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class MultithreadingDemo {

    public static void main(String[] args)
            throws InterruptedException {

        BeautySalonStorage storage = new BeautySalonStorage();



        storage.addClient(new Client(
                "Анна", "Иванова", null,
                "+79991111111",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 1)
        ));

        storage.addClient(new Client(
                "Мария", "Петрова", null,
                "+79992222222",
                "maria@mail.ru",
                LocalDate.of(2026, 10, 2)
        ));

        storage.addClient(new Client(
                "Ольга", "Смирнова", null,
                "+79993333333",
                "olga@mail.ru",
                LocalDate.of(2026, 10, 3)
        ));

        storage.addClient(new Client(
                "Елена", "Соколова", null,
                "+79994444444",
                "elena@mail.ru",
                LocalDate.of(2026, 10, 4)
        ));



        List<Client> clients = storage.getAllClients();



        AtomicInteger threadCounter = new AtomicInteger(1);

        ThreadFactory threadFactory = task -> {
            Thread thread = new Thread(task);

            thread.setName(
                    "Обработчик-клиентов-" +
                            threadCounter.getAndIncrement()
            );

            return thread;
        };



        ExecutorService executor =
                Executors.newFixedThreadPool(2, threadFactory);



        int middle = clients.size() / 2;

        List<Client> firstPart =
                clients.subList(0, middle);

        List<Client> secondPart =
                clients.subList(middle, clients.size());



        Runnable firstTask = () -> {
            processClients(firstPart);
        };



        Runnable secondTask = () -> {
            processClients(secondPart);
        };



        executor.submit(firstTask);
        executor.submit(secondTask);



        executor.shutdown();

        boolean finished =
                executor.awaitTermination(10, TimeUnit.SECONDS);

        if (!finished) {
            executor.shutdownNow();
            throw new IllegalStateException(
                    "Потоки не завершились вовремя"
            );
        }

        System.out.println(
                "Все клиенты обработаны"
        );
    }

    private static void processClients(List<Client> clients) {

        String threadName =
                Thread.currentThread().getName();

        for (Client client : clients) {

            System.out.println(
                    "[" + threadName + "] "
                            + "Обрабатывает клиента: "
                            + client.getName()
            );
        }
    }
}

