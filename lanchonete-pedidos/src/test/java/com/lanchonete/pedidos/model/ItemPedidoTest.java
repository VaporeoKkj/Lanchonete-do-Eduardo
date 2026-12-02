package com.lanchonete.pedidos.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ItemPedidoTest {

    @Test
    @DisplayName("Deve calcular subtotal do item")
    void deveCalcularSubtotalDoItem() {
        ItemPedido item = new ItemPedido("X-Burguer", 3, new BigDecimal("10.00"));
        item.calcularSubtotal();

        assertEquals(new BigDecimal("30.00"), item.getSubtotal());
    }

    @Test
    @DisplayName("Deve calcular subtotal com quantidade 1")
    void deveCalcularSubtotalQuantidadeUm() {
        ItemPedido item = new ItemPedido("Refrigerante", 1, new BigDecimal("5.50"));
        item.calcularSubtotal();

        assertEquals(new BigDecimal("5.50"), item.getSubtotal());
    }

    @Test
    @DisplayName("Preco unitario deve ser igual ao subtotal quando quantidade e 1")
    void precoUnitarioDeveSerIgualAoSubtotalQuandoQuantidadeEhUm() {
        ItemPedido item = new ItemPedido("Suco", 1, new BigDecimal("7.00"));
        item.calcularSubtotal();

        assertEquals(item.getPrecoUnitario(), item.getSubtotal());
    }
}