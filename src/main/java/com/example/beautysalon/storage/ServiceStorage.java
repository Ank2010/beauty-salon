package com.example.beautysalon.storage;

import com.example.beautysalon.model.Service;
import java.util.List;

public interface ServiceStorage {

    void addService(Service service);

    Service findServiceByName(String name);

    boolean removeService(String name);

    List<Service> getAllServices();
}
