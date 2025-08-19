package com.example.demo.service;

import com.example.demo.entity.Client;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client getById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиент не найден: id=" + id));
    }

    @Transactional
    public Client create(Client dto) {
        validateName(dto.getName());
        String name = dto.getName().trim();
        if (clientRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Клиент с таким названием уже существует: " + name);
        }
        Client c = new Client();
        c.setName(name);
        c.setContactEmail(dto.getContactEmail());
        c.setPhone(dto.getPhone());
        return clientRepository.save(c);
    }

    @Transactional
    public Client update(Long id, Client dto) {
        Client existing = getById(id);
        validateName(dto.getName());
        String name = dto.getName().trim();
        clientRepository.findByNameIgnoreCase(name).ifPresent(found -> {
            if (!found.getId().equals(id)) {
                throw new BusinessException("Клиент с таким названием уже существует: " + name);
            }
        });
        existing.setName(name);
        existing.setContactEmail(dto.getContactEmail());
        existing.setPhone(dto.getPhone());
        return clientRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        // При необходимости здесь можно запретить удаление клиента, если к нему привязаны проекты.
        clientRepository.deleteById(id);
    }

    private void validateName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("Наименование клиента не может быть пустым");
        }
    }
}
