
const apiBase = "http://localhost:8080/api/v1";

// ========================================
// CONFIGURAÇÕES E UTILITÁRIOS
// ========================================

const formSala = document.getElementById("formSala");
const formUsuario = document.getElementById("formUsuario");
const formReserva = document.getElementById("formReserva");

const listaSalas = document.getElementById("listaSalas");
const listaUsuarios = document.getElementById("listaUsuarios");
const listaReservas = document.getElementById("listaReservas");

const selectSala = document.getElementById("idSala");
const selectUsuario = document.getElementById("idUsuario");

// Mensagens dinâmicas sem necessidade de alterar o HTML
function mostrarMensagem(form, mensagem, tipo = "success") {
    let elemento = form.nextElementSibling;

    if (!elemento || !elemento.classList.contains("form-message")) {
        elemento = document.createElement("p");
        elemento.className = "form-message";
        elemento.setAttribute("role", "status");
        elemento.setAttribute("aria-live", "polite");
        form.insertAdjacentElement("afterend", elemento);
    }

    elemento.textContent = mensagem;
    elemento.dataset.type = tipo;
}

// Requisição HTTP centralizada
async function requisicao(endpoint, options = {}) {
    let resposta;

    try {
        resposta = await fetch(`${apiBase}${endpoint}`, {
            ...options,
            headers: {
                "Content-Type": "application/json",
                ...options.headers
            }
        });
    } catch (error) {
        throw new Error("Não foi possível conectar ao servidor.");
    }

    const contentType = resposta.headers.get("content-type") || "";

    let dados = null;

    if (contentType.includes("application/json")) {
        dados = await resposta.json();
    } else {
        dados = await resposta.text();
    }

    if (!resposta.ok) {
        const mensagem =
            dados?.message ||
            dados?.mensagem ||
            dados?.error ||
            (typeof dados === "string" && dados) ||
            `Erro na requisição (${resposta.status}).`;

        throw new Error(mensagem);
    }

    return dados;
}

// Executa ações desabilitando o botão durante o processamento
async function executarAcao(form, callback) {
    const botao = form.querySelector('button[type="submit"]');

    if (botao.disabled) return;

    const textoOriginal = botao.textContent;

    botao.disabled = true;
    botao.textContent = "Processando...";

    try {
        await callback();
    } catch (error) {
        mostrarMensagem(form, error.message, "error");
    } finally {
        botao.disabled = false;
        botao.textContent = textoOriginal;
    }
}

// Cria elementos de lista com segurança
function criarItemLista(lista, conteudo) {
    const item = document.createElement("li");

    item.textContent = conteudo;

    lista.appendChild(item);
}

// Formata datas para exibição
function formatarData(data) {
    if (!data) return "Não informado";

    const dataFormatada = new Date(data);

    if (Number.isNaN(dataFormatada.getTime())) {
        return data;
    }

    return dataFormatada.toLocaleString("pt-BR");
}


// ========================================
// SALAS
// ========================================

async function carregarSalas() {
    const salas = await requisicao("/salas");

    listaSalas.replaceChildren();

    selectSala.replaceChildren(
        new Option("Selecione uma sala", "")
    );

    salas.forEach(sala => {
        criarItemLista(
            listaSalas,
            `${sala.id} - ${sala.nome} (${sala.capacidade} lugares)`
        );

        selectSala.add(
            new Option(
                `${sala.nome} (${sala.capacidade} lugares)`,
                sala.id
            )
        );
    });

    return salas;
}

formSala.addEventListener("submit", async (e) => {
    e.preventDefault();

    await executarAcao(formSala, async () => {
        const nome = document.getElementById("nomeSala").value.trim();

        const capacidade = Number(
            document.getElementById("capacidadeSala").value
        );

        if (!nome || !Number.isInteger(capacidade) || capacidade < 1) {
            throw new Error("Informe um nome e uma capacidade válida.");
        }

        await requisicao("/salas", {
            method: "POST",
            body: JSON.stringify({
                nome,
                capacidade
            })
        });

        formSala.reset();

        await carregarSalas();

        mostrarMensagem(formSala, "Sala cadastrada com sucesso!");
    });
});


// ========================================
// USUÁRIOS
// ========================================

async function carregarUsuarios() {
    const usuarios = await requisicao("/usuarios");

    listaUsuarios.replaceChildren();

    selectUsuario.replaceChildren(
        new Option("Selecione um usuário", "")
    );

    usuarios.forEach(usuario => {
        criarItemLista(
            listaUsuarios,
            `${usuario.id} - ${usuario.nome} (${usuario.email})`
        );

        selectUsuario.add(
            new Option(usuario.nome, usuario.id)
        );
    });

    return usuarios;
}

formUsuario.addEventListener("submit", async (e) => {
    e.preventDefault();

    await executarAcao(formUsuario, async () => {
        const nome = document.getElementById("nomeUsuario").value.trim();

        const email = document.getElementById("emailUsuario").value.trim();

        const senha = document.getElementById("senhaUsuario").value;

        if (!nome || !email || senha.length < 8) {
            throw new Error("Preencha os campos corretamente. A senha deve ter pelo menos 8 caracteres.");
        }

        await requisicao("/usuarios", {
            method: "POST",
            body: JSON.stringify({
                nome,
                email,
                senha
            })
        });

        formUsuario.reset();

        await carregarUsuarios();

        mostrarMensagem(formUsuario, "Usuário cadastrado com sucesso!");
    });
});


// ========================================
// RESERVAS
// ========================================

async function carregarReservas() {
    const reservas = await requisicao("/reservas");

    listaReservas.replaceChildren();

    reservas.forEach(reserva => {
        const sala = reserva.sala?.nome || "Sala não encontrada";
        const usuario = reserva.usuario?.nome || "Usuário não encontrado";

        const inicio = formatarData(reserva.inicio);
        const fim = formatarData(reserva.fim);

        criarItemLista(
            listaReservas,
            `ID: ${reserva.id} | Sala: ${sala} | Usuário: ${usuario} | Início: ${inicio} | Fim: ${fim}`
        );
    });

    return reservas;
}

formReserva.addEventListener("submit", async (e) => {
    e.preventDefault();

    await executarAcao(formReserva, async () => {
        const salaId = Number(selectSala.value);
        const usuarioId = Number(selectUsuario.value);

        const inicio = document.getElementById("inicioReserva").value;
        const fim = document.getElementById("fimReserva").value;

        if (!salaId || !usuarioId) {
            throw new Error("Selecione uma sala e um usuário.");
        }

        if (!inicio || !fim) {
            throw new Error("Informe os horários da reserva.");
        }

        if (new Date(fim) <= new Date(inicio)) {
            throw new Error("O término deve ser posterior ao início.");
        }

        await requisicao("/reservas", {
            method: "POST",
            body: JSON.stringify({
                salaId,
                usuarioId,
                inicio,
                fim
            })
        });

        formReserva.reset();

        await carregarReservas();

        mostrarMensagem(formReserva, "Reserva realizada com sucesso!");
    });
});


// ========================================
// INICIALIZAÇÃO DO SISTEMA
// ========================================

async function inicializarAgendix() {
    const carregamentos = [
        {
            nome: "Salas",
            formulario: formSala,
            funcao: carregarSalas
        },
        {
            nome: "Usuários",
            formulario: formUsuario,
            funcao: carregarUsuarios
        },
        {
            nome: "Reservas",
            formulario: formReserva,
            funcao: carregarReservas
        }
    ];

    const resultados = await Promise.allSettled(
        carregamentos.map(item => item.funcao())
    );

    resultados.forEach((resultado, index) => {
        if (resultado.status === "rejected") {
            mostrarMensagem(
                carregamentos[index].formulario,
                `Não foi possível carregar ${carregamentos[index].nome.toLowerCase()}. ${resultado.reason.message}`,
                "error"
            );
        }
    });
}

inicializarAgendix();
