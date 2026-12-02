package com.lanchonete.pedidos.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.lanchonete.pedidos.dto.ItemPedidoRequestDTO;
import com.lanchonete.pedidos.dto.PedidoRequestDTO;
import com.lanchonete.pedidos.model.Pedido;
import com.lanchonete.pedidos.repository.ItemPedidoRepository;
import com.lanchonete.pedidos.repository.PedidoRepository;

class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Deve buscar pedido por id com sucesso")
    void deveBuscarPedidoPorIdComSucesso() {
        Pedido pedido = new Pedido("João", "RECEBIDO", "RETIRADA");
        pedido.setId(1L);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        var resultado = pedidoService.buscarPorId(1L);

        assertEquals("João", resultado.getCliente());
        assertEquals(1L, resultado.getId());
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar pedido inexistente")
    void deveLancarExcecaoAoBuscarPedidoInexistente() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        Exception ex = assertThrows(RuntimeException.class, () -> pedidoService.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("não encontrado"));
    }

    @Test
    @DisplayName("Deve criar pedido com itens")
    void deveCriarPedidoComItens() {
        PedidoRequestDTO dto = new PedidoRequestDTO();
        dto.setCliente("Maria");
        dto.setStatus("RECEBIDO");
        dto.setTipoEntrega("RETIRADA");
        dto.setEndereco(null);
        dto.setDistancia(null);

        ItemPedidoRequestDTO itemDto = new ItemPedidoRequestDTO();
        itemDto.setDescricao("X-Burguer");
        itemDto.setQuantidade(2);
        itemDto.setPrecoUnitario(new BigDecimal("15.00"));
        dto.setItens(List.of(itemDto));

        Pedido salvo = new Pedido("Maria", "RECEBIDO", "RETIRADA");
        salvo.setId(1L);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        var resultado = pedidoService.criar(dto);

        assertEquals("Maria", resultado.getCliente());
        assertEquals(1L, resultado.getId());
        assertEquals(1, resultado.getItens().size());
        assertEquals("X-Burguer", resultado.getItens().get(0).getDescricao());
        assertEquals(new BigDecimal("30.00"), resultado.getValorTotal());
    }
}