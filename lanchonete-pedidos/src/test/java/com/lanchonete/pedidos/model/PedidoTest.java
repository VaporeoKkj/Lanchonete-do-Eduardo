package com.lanchonete.pedidos.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private Pedido pedido;

    @BeforeEach
    void setUp() {
        pedido = new Pedido("Cliente Teste", "RECEBIDO", "RETIRADA");
    }

    @Test
    @DisplayName("Deve calcular valor total com um item")
    void deveCalcularValorTotalComUmItem() {
        ItemPedido item = new ItemPedido("X-Burguer", 2, new BigDecimal("15.00"));
        item.calcularSubtotal();
        pedido.adicionarItem(item);
        pedido.calcularValorTotal();

        assertEquals(new BigDecimal("30.00"), pedido.getValorTotal());
    }

    @Test
    @DisplayName("Deve calcular valor total com multiplos itens")
    void deveCalcularValorTotalComMultiplosItens() {
        ItemPedido item1 = new ItemPedido("X-Burguer", 1, new BigDecimal("20.00"));
        item1.calcularSubtotal();
        ItemPedido item2 = new ItemPedido("Refrigerante", 2, new BigDecimal("5.00"));
        item2.calcularSubtotal();

        pedido.adicionarItem(item1);
        pedido.adicionarItem(item2);
        pedido.calcularValorTotal();

        assertEquals(new BigDecimal("30.00"), pedido.getValorTotal());
    }

    @Test
    @DisplayName("Deve calcular taxa entrega para distancia curta (<= 2 km)")
    void deveCalcularTaxaEntregaDistanciaCurta() {
        pedido.setTipoEntrega("ENTREGA");
        pedido.setDistancia(new BigDecimal("1.0"));
        pedido.calcularTaxaEntrega();

        assertEquals(new BigDecimal("5.00"), pedido.getTaxaEntrega());
    }

    @Test
    @DisplayName("Deve calcular taxa entrega para distancia media (> 2 e <= 5 km)")
    void deveCalcularTaxaEntregaDistanciaMedia() {
        pedido.setTipoEntrega("ENTREGA");
        pedido.setDistancia(new BigDecimal("3.5"));
        pedido.calcularTaxaEntrega();

        assertEquals(new BigDecimal("7.50"), pedido.getTaxaEntrega());
    }

    @Test
    @DisplayName("Deve calcular taxa entrega para distancia longa (> 5 km)")
    void deveCalcularTaxaEntregaDistanciaLonga() {
        pedido.setTipoEntrega("ENTREGA");
        pedido.setDistancia(new BigDecimal("8.0"));
        pedido.calcularTaxaEntrega();

        assertEquals(new BigDecimal("10.00"), pedido.getTaxaEntrega());
    }

    @Test
    @DisplayName("Nao deve cobrar taxa para retirada")
    void naoDeveCobrarTaxaParaRetirada() {
        pedido.setTipoEntrega("RETIRADA");
        pedido.setDistancia(new BigDecimal("10.0"));
        pedido.calcularTaxaEntrega();

        assertEquals(BigDecimal.ZERO, pedido.getTaxaEntrega());
        assertNull(pedido.getEndereco());
        assertNull(pedido.getDistancia());
    }

    @Test
    @DisplayName("Deve adicionar item ao pedido")
    void deveAdicionarItemAoPedido() {
        ItemPedido item = new ItemPedido("X-Salada", 1, new BigDecimal("18.00"));
        item.calcularSubtotal();
        pedido.adicionarItem(item);

        assertEquals(1, pedido.getItens().size());
        assertEquals("X-Salada", pedido.getItens().get(0).getDescricao());
        assertEquals(pedido, item.getPedido());
    }

    @Test
    @DisplayName("Valor total deve ser zero quando nao ha itens")
    void valorTotalDeveSerZeroSemItens() {
        pedido.calcularValorTotal();

        assertEquals(BigDecimal.ZERO, pedido.getValorTotal());
    }
}