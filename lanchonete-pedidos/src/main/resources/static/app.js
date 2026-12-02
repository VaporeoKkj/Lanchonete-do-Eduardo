const API_URL = '/api/pedidos';
const form = document.getElementById('pedido-form');
const btnCancelar = document.getElementById('btn-cancelar');
const btnAddItem = document.getElementById('btn-add-item');
const mensagemVazia = document.getElementById('mensagem-vazia');
const mensagemItensVazia = document.getElementById('mensagem-itens-vazia');
const corpoTabela = document.getElementById('corpo-tabela');
const itensContainer = document.getElementById('itens-container');
const radiosTipoEntrega = document.querySelectorAll('input[name="tipoEntrega"]');
const grupoEndereco = document.getElementById('grupo-endereco');
const grupoDistancia = document.getElementById('grupo-distancia');
let editandoId = null;
let itens = [];

// Inicialização
document.addEventListener('DOMContentLoaded', () => {
    listarPedidos();
    btnAddItem.addEventListener('click', adicionarItemForm);

    // Mostrar/esconder campos de entrega baseado na seleção
    radiosTipoEntrega.forEach(radio => {
        radio.addEventListener('change', () => {
            const isEntrega = radio.value === 'ENTREGA' && radio.checked;
            grupoEndereco.style.display = isEntrega ? 'block' : 'none';
            grupoDistancia.style.display = isEntrega ? 'block' : 'none';
        });
    });
});

// Listar pedidos (Read)
async function listarPedidos() {
    try {
        const resposta = await fetch(API_URL);
        if (!resposta.ok) throw new Error('Erro ao listar pedidos');
        const pedidos = await resposta.json();
        renderTabela(pedidos);
    } catch (erro) {
        console.error(erro);
        alert('Erro ao carregar pedidos: ' + erro.message);
    }
}

// Renderizar tabela principal
function renderTabela(pedidos) {
    corpoTabela.innerHTML = '';
    if (!pedidos || pedidos.length === 0) {
        mensagemVazia.style.display = 'block';
        return;
    }
    mensagemVazia.style.display = 'none';
    pedidos.forEach(pedido => {
        const linha = document.createElement('tr');
        const dataFormatada = new Date(pedido.dataPedido).toLocaleString('pt-BR');
        const resumoItens = (pedido.itens || []).map(i => `${i.descricao} (${i.quantidade})`).join(', ');
        const tipoEntregaTexto = pedido.tipoEntrega === 'ENTREGA' ? '🚚 Entrega' : '🏪 Retirada';
        const entregaInfo = pedido.tipoEntrega === 'ENTREGA'
            ? `<br><small>${escapeHtml(pedido.endereco || '')} • ${pedido.distancia} km • Taxa: R$ ${formatarMoeda(pedido.taxaEntrega)}</small>`
            : '';
        linha.innerHTML = `
            <td>${pedido.id}</td>
            <td>${escapeHtml(pedido.cliente)}</td>
            <td>${escapeHtml(resumoItens)}${entregaInfo}</td>
            <td class="total">R$ ${formatarMoeda(pedido.valorTotal)}</td>
            <td><span class="status-badge status-${pedido.status}">${pedido.status.replace('_', ' ')}</span> <br><small>${tipoEntregaTexto}</small></td>
            <td>${dataFormatada}</td>
            <td>
                <button class="btn btn-success" onclick="abrirEdicao(${pedido.id})">Editar</button>
                <button class="btn btn-danger" onclick="deletarPedido(${pedido.id})">Excluir</button>
            </td>
        `;
        corpoTabela.appendChild(linha);
    });
}

// Adicionar item ao formulário
function adicionarItemForm() {
    const descricao = document.getElementById('item-descricao');
    const quantidade = document.getElementById('item-quantidade');
    const preco = document.getElementById('item-preco');

    if (!descricao || !quantidade || !preco) {
        criarCampoItem();
        return;
    }

    const d = descricao.value.trim();
    const q = parseInt(quantidade.value);
    const p = parseFloat(preco.value);

    if (!d || !q || !p) {
        alert('Preencha todos os campos do item');
        return;
    }

    const item = { descricao: d, quantidade: q, precoUnitario: p };
    itens.push(item);
    renderizarItens();

    descricao.value = '';
    quantidade.value = '1';
    preco.value = '';
    descricao.focus();
    mensagemItensVazia.style.display = 'none';
}

// Criar campos de input para o primeiro item
function criarCampoItem() {
    const container = document.createElement('div');
    container.className = 'form-row';
    container.innerHTML = `
        <div class="form-group">
            <label>Descrição do Item</label>
            <input type="text" id="item-descricao" placeholder="Ex: X-Burguer" required>
        </div>
        <div class="form-group">
            <label>Qtd.</label>
            <input type="number" id="item-quantidade" min="1" value="1" required>
        </div>
        <div class="form-group">
            <label>Preço (R$)</label>
            <input type="number" id="item-preco" min="0.01" step="0.01" required>
        </div>
    `;
    itensContainer.parentNode.insertBefore(container, itensContainer);
}

// Renderizar tabela de itens no formulário
function renderizarItens() {
    itensContainer.innerHTML = '';
    if (itens.length === 0) {
        mensagemItensVazia.style.display = 'block';
        return;
    }
    mensagemItensVazia.style.display = 'none';
    const table = document.createElement('table');
    table.className = 'itens-table';
    table.innerHTML = `
        <thead>
            <tr>
                <th>Descrição</th>
                <th>Qtd.</th>
                <th>Preço Unit.</th>
                <th>Subtotal</th>
                <th class="item-actions">Ação</th>
            </tr>
        </thead>
        <tbody></tbody>
    `;
    const tbody = table.querySelector('tbody');
    itens.forEach((item, index) => {
        const subtotal = item.quantidade * item.precoUnitario;
        const tr = document.createElement('tr');
        tr.className = 'item-row';
        tr.innerHTML = `
            <td>${escapeHtml(item.descricao)}</td>
            <td>${item.quantidade}</td>
            <td>R$ ${formatarMoeda(item.precoUnitario)}</td>
            <td class="item-subtotal">R$ ${formatarMoeda(subtotal)}</td>
            <td class="item-actions">
                <button type="button" class="btn btn-danger" onclick="removerItem(${index})" style="padding:4px 8px; font-size:0.8rem;">Remover</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
    const totalTr = document.createElement('tr');
    const totalGeral = itens.reduce((sum, i) => sum + (i.quantidade * i.precoUnitario), 0);
    totalTr.innerHTML = `
        <td colspan="3"><strong>Total do Pedido:</strong></td>
        <td class="item-subtotal"><strong>R$ ${formatarMoeda(totalGeral)}</strong></td>
        <td></td>
    `;
    tbody.appendChild(totalTr);
    itensContainer.appendChild(table);
}

// Remover item da lista
window.removerItem = function(index) {
    itens.splice(index, 1);
    renderizarItens();
    if (itens.length === 0) {
        mensagemItensVazia.style.display = 'block';
    }
};

// Criar ou atualizar pedido (Create / Update)
form.addEventListener('submit', async (evento) => {
    evento.preventDefault();

    const cliente = document.getElementById('cliente').value.trim();
    const status = document.getElementById('status').value;
    const tipoEntrega = document.querySelector('input[name="tipoEntrega"]:checked').value;
    const endereco = document.getElementById('endereco').value.trim();
    const distancia = document.getElementById('distancia').value ? parseFloat(document.getElementById('distancia').value) : null;

    if (itens.length === 0) {
        alert('Adicione pelo menos um item ao pedido');
        return;
    }

    // Validar campos de entrega
    if (tipoEntrega === 'ENTREGA' && !endereco) {
        alert('Informe o endereço para entrega');
        return;
    }
    if (tipoEntrega === 'ENTREGA' && !distancia) {
        alert('Informe a distância para entrega');
        return;
    }

    const dto = {
        cliente,
        status,
        tipoEntrega,
        endereco: tipoEntrega === 'ENTREGA' ? endereco : null,
        distancia: tipoEntrega === 'ENTREGA' ? distancia : null,
        itens: itens.map(i => ({
            descricao: i.descricao,
            quantidade: i.quantidade,
            precoUnitario: i.precoUnitario
        }))
    };

    try {
        let resposta;
        if (editandoId) {
            resposta = await fetch(`${API_URL}/${editandoId}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(dto)
            });
        } else {
            resposta = await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(dto)
            });
        }

        if (!resposta.ok) {
            const errorBody = await resposta.json();
            throw new Error(JSON.stringify(errorBody) || 'Erro ao salvar pedido');
        }

        resetarFormulario();

        listarPedidos();
    } catch (erro) {
        console.error(erro);
        alert('Erro ao salvar pedido: ' + erro.message);
    }
});

// Abrir formulário para edição
window.abrirEdicao = async (id) => {
    try {
        // Remove inputs órfãos de item que possam ter ficado de uma sessão de criação anterior
        // Eles possuem atributo 'required' e bloqueiam o submit HTML5 se ficarem vazios
        const linhasItemOrfas = document.querySelectorAll('.form-row');
        linhasItemOrfas.forEach(linha => linha.remove());

        const resposta = await fetch(`${API_URL}/${id}`);
        if (!resposta.ok) throw new Error('Pedido não encontrado');

        const pedido = await resposta.json();

        document.getElementById('pedido-id').value = pedido.id;
        document.getElementById('cliente').value = pedido.cliente;
        document.getElementById('status').value = pedido.status;

        // Selecionar tipo de entrega
        const radioSelecionado = document.querySelector(`input[name="tipoEntrega"][value="${pedido.tipoEntrega}"]`);
        if (radioSelecionado) {
            radioSelecionado.checked = true;
            const isEntrega = pedido.tipoEntrega === 'ENTREGA';
            grupoEndereco.style.display = isEntrega ? 'block' : 'none';
            grupoDistancia.style.display = isEntrega ? 'block' : 'none';
        }

        document.getElementById('endereco').value = pedido.endereco || '';
        document.getElementById('distancia').value = pedido.distancia || '';

        itens = (pedido.itens || []).map(i => ({
            descricao: i.descricao,
            quantidade: i.quantidade,
            precoUnitario: i.precoUnitario
        }));
        renderizarItens();

        editandoId = id;
        document.getElementById('form-title').textContent = 'Editar Pedido';
        btnCancelar.style.display = 'inline-block';
        document.getElementById('btn-salvar').textContent = 'Atualizar Pedido';

        window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (erro) {
        console.error(erro);
        alert('Erro ao carregar pedido para edição: ' + erro.message);
    }
};

// Cancelar edição
btnCancelar.addEventListener('click', () => {
    resetarFormulario();
});

// Resetar formulário para novo pedido
function resetarFormulario() {
    form.reset();
    editandoId = null;
    itens = [];
    document.getElementById('pedido-id').value = '';
    document.getElementById('form-title').textContent = 'Novo Pedido';
    btnCancelar.style.display = 'none';
    document.getElementById('btn-salvar').textContent = 'Salvar Pedido';

    // Garantir que campos de entrega fiquem escondidos (tipo padrão: RETIRADA)
    grupoEndereco.style.display = 'none';
    grupoDistancia.style.display = 'none';

    // Manter os inputs de item no DOM, apenas limpar a lista renderizada
    itensContainer.innerHTML = '';
    mensagemItensVazia.style.display = 'block';
}

// Deletar pedido (Delete)
window.deletarPedido = async (id) => {
    if (!confirm('Tem certeza que deseja excluir este pedido?')) return;

    try {
        const resposta = await fetch(`${API_URL}/${id}`, {
            method: 'DELETE'
        });

        if (!resposta.ok) throw new Error('Erro ao excluir pedido');

        listarPedidos();
    } catch (erro) {
        console.error(erro);
        alert('Erro ao excluir pedido: ' + erro.message);
    }
};

// Utilitários
function formatarMoeda(valor) {
    return valor.toFixed(2).replace('.', ',');
}

function escapeHtml(texto) {
    const div = document.createElement('div');
    div.textContent = texto;
    return div.innerHTML;
}