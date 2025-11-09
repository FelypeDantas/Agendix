const apiBase = "http://localhost:8080/api/v1"; // sua API Spring Boot

// --- SALAS ---
const formSala = document.getElementById("formSala");
const listaSalas = document.getElementById("listaSalas");

formSala.addEventListener("submit", async (e) => {
  e.preventDefault();
  const nome = document.getElementById("nomeSala").value;
  const capacidade = document.getElementById("capacidadeSala").value;

  const resp = await fetch(`${apiBase}/salas`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nome, capacidade })
  });

  if (resp.ok) {
    alert("Sala criada!");
    carregarSalas();
    formSala.reset();
  } else {
    alert("Erro ao criar sala!");
  }
});

async function carregarSalas() {
  const resp = await fetch(`${apiBase}/salas`);
  const salas = await resp.json();
  listaSalas.innerHTML = salas.map(s => `<li>${s.id} - ${s.nome} (${s.capacidade} lugares)</li>`).join("");
}
carregarSalas();


// --- USUÁRIOS ---
const formUsuario = document.getElementById("formUsuario");
const listaUsuarios = document.getElementById("listaUsuarios");

formUsuario.addEventListener("submit", async (e) => {
  e.preventDefault();
  const nome = document.getElementById("nomeUsuario").value;
  const email = document.getElementById("emailUsuario").value;
  const senha = document.getElementById("senhaUsuario").value;

  const resp = await fetch(`${apiBase}/usuarios`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nome, email, senha })
  });

  if (resp.ok) {
    alert("Usuário cadastrado!");
    carregarUsuarios();
    formUsuario.reset();
  } else {
    alert("Erro ao cadastrar usuário!");
  }
});

async function carregarUsuarios() {
  try {
    const resp = await fetch(`${apiBase}/usuarios`);
    if (!resp.ok) throw new Error("Erro ao buscar usuários");
    
    const usuarios = await resp.json();
    listaUsuarios.innerHTML = usuarios
      .map(u => `<li>${u.id} - ${u.nome} (${u.email})</li>`)
      .join("");
  } catch (error) {
    alert("Erro ao carregar usuários.");
  }
}

carregarUsuarios();


// --- RESERVAS ---
const formReserva = document.getElementById("formReserva");
const listaReservas = document.getElementById("listaReservas");

formReserva.addEventListener("submit", async (e) => {
  e.preventDefault();
  const idSala = document.getElementById("idSala").value;
  const idUsuario = document.getElementById("idUsuario").value;
  const inicio = document.getElementById("inicioReserva").value;
  const fim = document.getElementById("fimReserva").value;

  const resp = await fetch(`${apiBase}/reservas`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      salaId: idSala,
      usuarioId: idUsuario,
      inicio,
      fim
    })
  });

  if (resp.ok) {
    alert("Reserva criada!");
    carregarReservas();
    formReserva.reset();
  } else {
    alert("Erro ao criar reserva!");
  }
});

async function carregarReservas() {
  const resp = await fetch(`${apiBase}/reservas`);
  const reservas = await resp.json();
  listaReservas.innerHTML = reservas.map(r =>
    `<li>ID: ${r.id} | Sala: ${r.sala.nome} | Usuário: ${r.usuario.nome} | Início: ${r.inicio} | Fim: ${r.fim}</li>`
  ).join("");
}
carregarReservas();
