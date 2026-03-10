package com.example.webapp.service;

import com.example.webapp.model.Item;
import com.example.webapp.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    public Item saveItem(Item item) {
        return itemRepository.save(item);
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public Optional<Item> findByPurchaseInvoiceNumber(String purchaseInvoiceNumber) {
        return itemRepository.findByPurchaseInvoiceNumber(purchaseInvoiceNumber);
    }

    public Optional<Item> findBySellingInvoiceNumber(String sellingInvoiceNumber) {
        return itemRepository.findBySellingInvoiceNumber(sellingInvoiceNumber);
    }

    public Optional<Item> findById(Long id) {
        return itemRepository.findById(id);
    }
}
