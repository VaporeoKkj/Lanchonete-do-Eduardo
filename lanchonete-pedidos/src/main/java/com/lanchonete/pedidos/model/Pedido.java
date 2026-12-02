package com.lanchonete.pedidos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do cliente é obrigatório")
    @Column(nullable = false)
    private String cliente;

    @NotNull(message = "O status do pedido é obrigatório")
    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido;

    @Column(name = "tipo_entrega", nullable = false, length = 10)
    private String tipoEntrega; // ENTREGA ou RETIRADA

    @Column(length = 200)
    private String endereco;

    @Column(precision = 5, scale = 2)
    private BigDecimal distancia; // em km

    @Column(precision = 10, scale = 2)
    private BigDecimal taxaEntrega;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(String cliente, String status, String tipoEntrega) {
        this.cliente = cliente;
        this.status = status;
        this.tipoEntrega = tipoEntrega;
        this.dataPedido = LocalDateTime.now();
    }

    public void calcularValorTotal() {
        BigDecimal subtotalItens = itens.stream()
                .map(ItemPedido::getSubtotal)
                .filter(subtotal -> subtotal != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taxa = (taxaEntrega != null) ? taxaEntrega : BigDecimal.ZERO;
        this.valorTotal = subtotalItens.add(taxa);
    }

    public void calcularTaxaEntrega() {
        if (!"ENTREGA".equalsIgnoreCase(tipoEntrega)) {
            this.taxaEntrega = BigDecimal.ZERO;
            this.endereco = null;
            this.distancia = null;
            return;
        }

        if (distancia == null) {
            this.taxaEntrega = BigDecimal.ZERO;
            return;
        }

        BigDecimal d = distancia;
        if (d.compareTo(BigDecimal.valueOf(2)) <= 0) {
            this.taxaEntrega = new BigDecimal("5.00");
        } else if (d.compareTo(BigDecimal.valueOf(5)) <= 0) {
            this.taxaEntrega = new BigDecimal("7.50");
        } else {
            this.taxaEntrega = new BigDecimal("10.00");
        }
    }

    public void adicionarItem(ItemPedido item) {
        item.setPedido(this);
        this.itens.add(item);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDateTime dataPedido) {
        this.dataPedido = dataPedido;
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

    public BigDecimal getTaxaEntrega() {
        return taxaEntrega;
    }

    public void setTaxaEntrega(BigDecimal taxaEntrega) {
        this.taxaEntrega = taxaEntrega;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }
}