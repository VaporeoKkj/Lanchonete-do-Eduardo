package com.lanchonete.pedidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public class PedidoRequestDTO {

    @NotBlank(message = "O nome do cliente é obrigatório")
    private String cliente;

    @NotNull(message = "O status do pedido é obrigatório")
    private String status;

    @NotNull(message = "O tipo de entrega é obrigatório")
    private String tipoEntrega; // ENTREGA ou RETIRADA

    private String endereco;

    private BigDecimal distancia; // em km

    @NotNull(message = "O pedido deve conter pelo menos um item")
    @Size(min = 1, message = "O pedido deve conter pelo menos um item")
    private List<ItemPedidoRequestDTO> itens;

    public PedidoRequestDTO() {
    }

    public PedidoRequestDTO(String cliente, String status, String tipoEntrega,
                            String endereco, BigDecimal distancia, List<ItemPedidoRequestDTO> itens) {
        this.cliente = cliente;
        this.status = status;
        this.tipoEntrega = tipoEntrega;
        this.endereco = endereco;
        this.distancia = distancia;
        this.itens = itens;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTipoEntrega() {
        return tipoEntrega;
    }

    public void setTipoEntrega(String tipoEntrega) {
        this.tipoEntrega = tipoEntrega;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public BigDecimal getDistancia() {
        return distancia;
    }

    public void setDistancia(BigDecimal distancia) {
        this.distancia = distancia;
    }

    public List<ItemPedidoRequestDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoRequestDTO> itens) {
        this.itens = itens;
    }
}