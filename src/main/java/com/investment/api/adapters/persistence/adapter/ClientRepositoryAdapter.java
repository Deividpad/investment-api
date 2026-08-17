package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.ClientDocument;
import com.investment.api.adapters.persistence.mapper.ClientRepositoryMapper;
import com.investment.api.adapters.persistence.repository.ClientMongoRepository;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.domain.model.Client;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ClientRepositoryAdapter implements ClientRepository {

    private final ClientMongoRepository repository;
    private final ClientRepositoryMapper mapper = ClientRepositoryMapper.INSTANCE;

    public ClientRepositoryAdapter(ClientMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Client> findById(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Client save(Client client) {
        ClientDocument saved = repository.save(mapper.toDocument(client));
        return mapper.toDomain(saved);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }
}
