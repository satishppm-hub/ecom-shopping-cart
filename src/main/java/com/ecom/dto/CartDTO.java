package com.ecom.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartDTO {
    private Long id;
    private List<Item> items;

    public static class Item {
    	public Item() {}
    	public Item(Long productId, Integer quantity) {
    		this.productId = productId;
    		this.quantity = quantity;
    	}
        public Long itemId;
        public Long productId;
        public String productName;
        public Integer quantity;
        public BigDecimal price;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
}
