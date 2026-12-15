package com.matigfv.agentdemo.tienda;

public record Pedido(String id, String cliente, String tarjeta, String producto, int cantidad, double total) {
}
