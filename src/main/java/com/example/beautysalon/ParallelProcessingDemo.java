package com.example.beautysalon;

import com.example.beautysalon.model.Client;
import com.example.beautysalon.model.Service;
import com.example.beautysalon.storage.BeautySalonStorage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.*;

public class ParallelProcessingDemo {

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        BeautySalonStorage storage = new BeautySalonStorage();

        storage.addClient(new Client(
                "Анна", "Иванова", null,
                "+79991234567",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 14)
        ));

        storage.addClient(new Client(
                "Ольга", "Смирнова", null,
                "+79997654321",
                "olga@mail.ru",
                LocalDate.of(2026, 10, 14)
        ));

        storage.addService(new Service(
                "Маникюр",
                "Ногтевой сервис",
                "Маникюр с покрытием",
                90,
                new BigDecimal("1500.00")
        ));

        storage.addService(new Service(
                "Наращивание ресниц",
                "Ресницы",
                "Классическое наращивание",
                120,
                new BigDecimal("2000.00")
        ));

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        Callable<Integer> countClientsTask = () -> {

            System.out.println(
                    "Подсчёт клиентов: " +
                            Thread.currentThread().getName()
            );

            return storage.getAllClients().size();
        };

        Callable<BigDecimal> totalPriceTask = () -> {

            System.out.println(
                    "Подсчёт стоимости: " +
                            Thread.currentThread().getName()
            );

            BigDecimal total = BigDecimal.ZERO;

            for (Service service : storage.getAllServices()) {
                total = total.add(service.getPrice());
            }

            return total;
        };

        Future<Integer> clientsFuture =
                executor.submit(countClientsTask);

        Future<BigDecimal> priceFuture =
                executor.submit(totalPriceTask);

        System.out.println(
                "Количество клиентов: " + clientsFuture.get()
        );

        System.out.println(
                "Общая стоимость услуг: " + priceFuture.get()
        );

        executor.shutdown();
    }
}
