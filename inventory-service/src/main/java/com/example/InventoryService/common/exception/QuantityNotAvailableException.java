package com.example.InventoryService.common.exception;

import java.util.UUID;

public class QuantityNotAvailableException extends RuntimeException{
    public QuantityNotAvailableException(UUID productID){
        super("Requested Quantity is Not Available for product " + productID);
    }
}
