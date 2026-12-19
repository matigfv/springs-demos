package com.matigfv.bff.web;

import java.math.BigDecimal;

record ProductPage(String name, BigDecimal price, int stock, ReviewClient.Reviews reviews) {

    static ProductPage of(ProductClient.Product product, StockClient.Stock stock, ReviewClient.Reviews reviews) {
        return new ProductPage(product.name(), product.price(), stock.units(), reviews);
    }
}
