package com.example.demo.controller;

import com.example.demo.entity.Client;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.service.ClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // список клиентов + простой поиск по названию
    @GetMapping
    public String list(Model model, @RequestParam(name = "q", required = false) String q) {
        var all = clientService.findAll();
        if (q != null && !q.isBlank()) {
            var qq = q.trim().toLowerCase();
            all = all.stream()
                    .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(qq))
                    .toList();
            model.addAttribute("query", q);
        } else {
            model.addAttribute("query", "");
        }
        model.addAttribute("clients", all);
        return "clients/list";
    }

    // форма создания
    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("client")) {
            model.addAttribute("client", new Client());
        }
        model.addAttribute("mode", "create");
        return "clients/form";
    }

    // создание
    @PostMapping
    public String create(@ModelAttribute("client") Client client, Model model) {
        try {
            clientService.create(client);
            return "redirect:/clients";
        } catch (BusinessException ex) {
            model.addAttribute("mode", "create");
            model.addAttribute("error", ex.getMessage());
            return "clients/form";
        }
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        try {
            model.addAttribute("client", clientService.getById(id));
            model.addAttribute("mode", "edit");
            return "clients/form";
        } catch (NotFoundException ex) {
            model.addAttribute("error", ex.getMessage());
            return "clients/list";
        }
    }

    // обновление
    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id,
                         @ModelAttribute("client") Client client,
                         Model model) {
        try {
            clientService.update(id, client);
            return "redirect:/clients";
        } catch (BusinessException ex) {
            model.addAttribute("mode", "edit");
            model.addAttribute("error", ex.getMessage());
            return "clients/form";
        }
    }

    // удаление
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        clientService.delete(id);
        return "redirect:/clients";
    }
}
