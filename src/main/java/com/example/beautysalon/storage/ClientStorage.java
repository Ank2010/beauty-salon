package com.example.beautysalon.storage;

import com.example.beautysalon.model.Client;

import java.util.List;

public interface ClientStorage {

    void addClient(Client client);

    Client findClientByPhone(String phone);

    boolean removeClient(String phone);

    List<Client> getAllClients();
}
