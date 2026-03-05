// 🔐 Verifica autenticação ANTES de renderizar
(async () => {
  await checkAuth();

// ---------- Navbar ----------
function Navbar() {
  const [notifCount, setNotifCount] = React.useState(0);

  React.useEffect(() => {
    fetch(`/notificacoes/nao-lidas`, { credentials: 'include' })
      .then(res => res.json())
      .then(data => setNotifCount(data.count || 0))
      .catch(err => console.error("Erro ao carregar notificações:", err));
  }, []);

  const handleLogout = () => {
    fetch('/usuarios/logout', { method: 'POST', credentials: 'include' })
      .then(() => {
        localStorage.clear();
        window.location.href = 'auth.html';
      });
  };

  return (
    <header className="flex justify-between items-center px-8 py-4 bg-white shadow-sm sticky top-0 z-10 navbar-custom">
      <nav>
        <ul className="flex space-x-6 text-gray-800 font-medium">
          <li><a href="index.html" className="hover:text-[#e63946] transition-colors">Início</a></li>
          <li><a href="perfil.html" className="text-[#e63946] font-semibold nav-active">Perfil</a></li>
          <li><a href="treino_gerenciamento.html" className="hover:text-[#e63946] transition-colors">Treino</a></li>
          <li><a href="social.html" className="hover:text-[#e63946] transition-colors">Social</a></li>
          <li><a href="gamificacao.html" className="hover:text-[#e63946] transition-colors">Gamificação</a></li>
          <li>
            <a href="notificacoes.html" className="hover:text-[#e63946] transition-colors relative">
              Notificações
              {notifCount > 0 && (
                <span className="absolute -top-2 -right-2 bg-red-600 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                  {notifCount}
                </span>
              )}
            </a>
          </li>
        </ul>
      </nav>
    </header>
  );
}

// ---------- Componente Perfil ----------
function PerfilUsuario() {
  const [usuario, setUsuario] = React.useState(null);
  const [form, setForm] = React.useState({ nome: "", email: "", senhaHash: "", fotoPerfil: "" });
  const [imagePreview, setImagePreview] = React.useState(null);

  // Carrega dados do usuário logado
  React.useEffect(() => {
    fetch(`/usuarios/me`, { credentials: 'include' })
      .then(res => res.json())
      .then(data => {
        if (data.error || !data.idUsuario) {
          alert(data.error || "Usuário não encontrado");
          window.location.href = "auth.html";
        } else {
          setUsuario(data);
          setForm({ 
            nome: data.nome, 
            email: data.email, 
            senhaHash: "",
            fotoPerfil: data.fotoPerfil || ""
          });
          if (data.fotoPerfil) setImagePreview(data.fotoPerfil);
        }
      })
      .catch(err => {
        console.error(err);
        alert("Erro ao carregar dados do usuário.");
      });
  }, []);

  // Handle imagem upload
  const handleImageUpload = (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => {
        setImagePreview(event.target.result);
        setForm({ ...form, fotoPerfil: event.target.result });
      };
      reader.readAsDataURL(file);
    }
  };

  // Atualiza perfil
  const atualizarUsuario = async () => {
    try {
      // Prepare update data - only send password if it was changed
      const updateData = {
        idUsuario: usuario.idUsuario,
        nome: form.nome,
        email: form.email,
        fotoPerfil: form.fotoPerfil
      };
      
      // Only include password if user entered a new one
      if (form.senhaHash.trim()) {
        updateData.senhaHash = form.senhaHash;
      }
      
      const res = await fetch(`/usuarios/${usuario.idUsuario}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        credentials: 'include',
        body: JSON.stringify(updateData)
      });
      
      if (!res.ok) {
        alert("Erro ao atualizar dados. Status: " + res.status);
        return;
      }
      
      const data = await res.json();
      
      // Check if response is a string (success message) or object (user data)
      if (typeof data === 'string') {
        // Success message
        if (data.includes("sucesso")) {
          alert("✅ Dados atualizados com sucesso!");
          // Clear password field after successful update
          setForm({ 
            nome: form.nome, 
            email: form.email, 
            senhaHash: "",
            fotoPerfil: form.fotoPerfil
          });
        } else {
          alert("❌ " + data);
        }
      } else if (data.idUsuario) {
        // User object returned
        alert("✅ Dados atualizados com sucesso!");
        setUsuario(data);
        setForm({ 
          nome: data.nome, 
          email: data.email, 
          senhaHash: "",
          fotoPerfil: data.fotoPerfil || ""
        });
      } else {
        alert("❌ Resposta inesperada do servidor");
      }
    } catch (err) {
      console.error(err);
      alert("❌ Erro ao atualizar dados: " + err.message);
    }
  };

  // Exclui conta
  const excluirConta = async () => {
    if (!confirm("Deseja realmente excluir sua conta?")) return;
    try {
      const res = await fetch(`/usuarios/${usuario.idUsuario}`, { method: "DELETE", credentials: 'include' });
      const data = await res.json();
      if (data.error) alert(data.error);
      else {
        alert("Conta excluída com sucesso!");
        window.location.href = "auth.html";
      }
    } catch (err) {
      console.error(err);
      alert("Erro ao excluir conta.");
    }
  };

  // NOVO: Sair da conta
  const sairDaConta = () => {
    if (!confirm("Deseja realmente sair da conta?")) return;

    // Limpa possíveis armazenamentos locais (caso use)
    localStorage.clear();
    sessionStorage.clear();

    alert("Sessão encerrada com sucesso!");
    window.location.href = "auth.html";
  };

  if (!usuario) return (
    <div className="perfil-container flex justify-center items-center min-h-screen">
      Carregando...
    </div>
  );

  return (
    <div className="perfil-container">
      <div className="perfil-card fade-in">
        <i className="fa-solid fa-user icon-perfil"></i>

        <div className="avatar-section">
          <div className="avatar" style={{ backgroundImage: imagePreview ? `url(${imagePreview})` : 'linear-gradient(135deg, #e63946, #a0e639)', backgroundSize: 'cover', backgroundPosition: 'center' }}>
            {!imagePreview && <i className="fa-solid fa-user"></i>}
          </div>
          <label htmlFor="photoUpload" className="cursor-pointer text-blue-500 hover:text-blue-700 font-semibold mt-2 block">
            <i className="fa-solid fa-camera mr-1"></i> Mudar Foto de Perfil
          </label>
          <input
            id="photoUpload"
            type="file"
            accept="image/*"
            onChange={handleImageUpload}
            className="hidden"
          />
          <h1 className="text-2xl font-bold text-gray-800">{form.nome}</h1>
          <p className="text-gray-500">{form.email}</p>
          {usuario && <p className="text-yellow-600 font-semibold text-lg mt-2">⭐ Nível {usuario.nivel || 0}</p>}
        </div>

        <div className="section-title">Editar Perfil</div>

        <input
          type="text"
          className="input-field"
          placeholder="Nome"
          value={form.nome}
          onChange={e => setForm({ ...form, nome: e.target.value })}
        />
        <input
          type="email"
          className="input-field"
          placeholder="Email"
          value={form.email}
          onChange={e => setForm({ ...form, email: e.target.value })}
        />
        <input
          type="password"
          className="input-field"
          placeholder="Nova senha"
          value={form.senhaHash}
          onChange={e => setForm({ ...form, senhaHash: e.target.value })}
        />

        <button onClick={atualizarUsuario} className="btn-red mb-4">
          <i className="fa-solid fa-pen mr-2"></i> Atualizar
        </button>

        <button onClick={excluirConta} className="btn-danger mb-4">
          <i className="fa-solid fa-trash mr-2"></i> Excluir Conta
        </button>

        {/* Botão Sair da Conta */}
        <button onClick={sairDaConta} className="btn-red">
          <i className="fa-solid fa-right-from-bracket mr-2"></i> Sair da Conta
        </button>
      </div>
    </div>
  );
}

// ---------- App ----------
function App() {
  const userId = checkAuth();

  if (!userId) {
    alert("Usuário não logado! Redirecionando para login...");
    window.location.href = "auth.html";
    return null;
  }

  return (
    <>
      <Navbar />
      <PerfilUsuario />
    </>
  );
}

// Renderiza a aplicação
ReactDOM.createRoot(document.getElementById("root")).render(<App />);
})();