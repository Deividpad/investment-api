package com.investment.api.application.ports.out;

import com.investment.api.domain.model.Client;
import java.util.Optional;

public interface ClientRepository {
    Optional<Client> findById(String id);
    Client save(Client client);
    boolean existsByEmail(String email);
}
