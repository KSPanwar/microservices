package com.example.InventoryService.common.exception;


import java.util.UUID;

public class InventoryNotFoundException extends RuntimeException{
    public InventoryNotFoundException(UUID productID){
        super("Inventory Not Found for product" + productID);
    }
}
