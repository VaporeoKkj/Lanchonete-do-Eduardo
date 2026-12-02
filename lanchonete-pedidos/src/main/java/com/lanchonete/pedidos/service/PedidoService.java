package com.lanchonete.pedidos.service;

import com.lanchonete.pedidos.dto.ItemPedidoRequestDTO;
import com.lanchonete.pedidos.dto.ItemPedidoResponseDTO;
import com.lanchonete.pedidos.dto.PedidoRequestDTO;
import com.lanchonete.pedidos.dto.PedidoResponseDTO;
import com.lanchonete.pedidos.model.ItemPedido;
import com.lanchonete.pedidos.model.Pedido;
import com.lanchonete.pedidos.repository.ItemPedidoRepository;
import com.lanchonete.pedidos.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ItemPedidoRepository itemPedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + id));
        return toResponseDTO(pedido);
    }

    @Transactional
    public PedidoResponseDTO criar(PedidoRequestDTO dto) {
        Pedido pedido = new Pedido(dto.getCliente(), dto.getStatus(), dto.getTipoEntrega());
        pedido.setEndereco(dto.getEndereco());
        pedido.setDistancia(dto.getDistancia());
        pedido.calcularTaxaEntrega();

        for (ItemPedidoRequestDTO itemDto : dto.getItens()) {
            ItemPedido item = new ItemPedido(
                    itemDto.getDescricao(),
                    itemDto.getQuantidade(),
                    itemDto.getPrecoUnitario()
            );
            item.calcularSubtotal();
            pedido.adicionarItem(item);
        }

        pedido.calcularValorTotal();
        Pedido salvo = pedidoRepository.save(pedido);
        return toResponseDTO(salvo);
    }

    @Transactional
    public PedidoResponseDTO atualizar(Long id, PedidoRequestDTO dto) {
        Pedido pedidoExistente = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + id));

        pedidoExistente.setCliente(dto.getCliente());
        pedidoExistente.setStatus(dto.getStatus());
        pedidoExistente.setTipoEntrega(dto.getTipoEntrega());
        pedidoExistente.setEndereco(dto.getEndereco());
        pedidoExistente.setDistancia(dto.getDistancia());
        pedidoExistente.calcularTaxaEntrega();

        // Remove itens antigos e adiciona os novos
        pedidoExistente.getItens().clear();
        for (ItemPedidoRequestDTO itemDto : dto.getItens()) {
            ItemPedido item = new ItemPedido(
                    itemDto.getDescricao(),
                    itemDto.getQuantidade(),
                    itemDto.getPrecoUnitario()
            );
            item.calcularSubtotal();
            pedidoExistente.adicionarItem(item);
        }

        pedidoExistente.calcularValorTotal();
        Pedido atualizado = pedidoRepository.save(pedidoExistente);
        return toResponseDTO(atualizado);
    }

    @Transactional
    public void deletar(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new RuntimeException("Pedido não encontrado com ID: " + id);
        }
        pedidoRepository.deleteById(id);
    }

    private PedidoResponseDTO toResponseDTO(Pedido pedido) {
        List<ItemPedidoResponseDTO> itensDto = pedido.getItens().stream()
                .map(item -> new ItemPedidoResponseDTO(
                        item.getId(),
                        item.getDescricao(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .collect(Collectors.toList());

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getCliente(),
                pedido.getStatus(),
                pedido.getTipoEntrega(),
                pedido.getEndereco(),
                pedido.getDistancia(),
                pedido.getTaxaEntrega(),
                pedido.getDataPedido(),
                pedido.getValorTotal(),
                itensDto
        );
    }
}