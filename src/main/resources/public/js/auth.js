const showMessage = (msg, isError = false) => {
    const messageBox = document.createElement('div');
    messageBox.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background-color: ${isError ? '#e63946' : '#a0e639'};
        color: white;
        padding: 15px 25px;
        border-radius: 10px;
        box-shadow: 0 4px 15px rgba(0,0,0,0.2);
        z-index: 1000;
        opacity: 0;
        transition: opacity 0.5s, transform 0.5s;
        transform: translateY(-20px);
        font-family: 'Poppins', sans-serif;
        font-weight: 600;
    `;
    messageBox.textContent = msg;
    document.body.appendChild(messageBox);

    // Animação de entrada
    setTimeout(() => {
        messageBox.style.opacity = '1';
        messageBox.style.transform = 'translateY(0)';
    }, 10);

    // Animação de saída e remoção
    setTimeout(() => {
        messageBox.style.opacity = '0';
        messageBox.style.transform = 'translateY(-20px)';
        setTimeout(() => messageBox.remove(), 500);
    }, 3000);
};

function AuthForm() {
    const [isLogin, setIsLogin] = React.useState(true);
    const [nome, setNome] = React.useState('');
    const [email, setEmail] = React.useState('');
    const [senha, setSenha] = React.useState('');

    const toggleForm = () => setIsLogin(!isLogin);

    const handleLogin = async () => {
        if (!email || !senha) { showMessage("Preencha todos os campos!", true); return; }

        try {
            const res = await fetch("/usuarios/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "include", // 🔐 Importante: inclui cookies na requisição
                body: JSON.stringify({ email, senhaHash: senha })
            });
            const data = await res.json();

            if (res.ok) {
                showMessage("Login realizado com sucesso!", false);
                // 🔐 Salva dados no localStorage para checkAuth()
                localStorage.setItem('userId', data.idUsuario);
                localStorage.setItem('userName', data.nome);
                localStorage.setItem('userEmail', data.email);
                // Aguarda para garantir que o localStorage foi sincronizado
                // e a sessão HTTP está válida no servidor
                setTimeout(() => {
                    window.location.href = "index.html";
                }, 1000);
            } else {
                const errorMessage = data || "Credenciais inválidas ou erro desconhecido.";
                showMessage(errorMessage, true);
            }
        } catch (err) {
            console.error("Erro na requisição de login:", err);
            showMessage("Erro ao tentar conectar com o servidor.", true);
        }
    };

    const handleCadastro = async () => {
        if (!nome || !email || !senha) { showMessage("Preencha todos os campos!", true); return; }

        try {
            const res = await fetch("/usuarios", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ nome, email, senhaHash: senha })
            });

            if (res.ok) {
                showMessage("Cadastro realizado com sucesso! Faça login para continuar.", false);
                setIsLogin(true);
                setNome(''); setEmail(''); setSenha('');
            } else {
                const data = await res.json(); 
                const errorMessage = data || `Erro de Cadastro (Status ${res.status}): Verifique o console.`;
                showMessage(errorMessage, true);
            }
        } catch (err) {
            console.error("Erro na requisição de cadastro:", err);
            showMessage("Erro fatal ao cadastrar usuário.", true);
        }
    };

    return (
        <div className="login-container">
            <div className="auth-card fade-in">
                <i className="fa-solid fa-dumbbell icon-auth"></i>
                <div className="logo">
                    <h1>🏋️‍♂️ FitTrack</h1>
                    <p>Sua jornada fitness começa aqui</p>
                </div>
                <h2 className="form-title">{isLogin ? "Bem-vindo de volta!" : "Crie sua conta"}</h2>
                {isLogin ? (
                    <div className="form-section">
                        <input type="email" className="input-field" placeholder="📧 Seu email" value={email} onChange={e => setEmail(e.target.value)} />
                        <input type="password" className="input-field" placeholder="🔒 Sua senha" value={senha} onChange={e => setSenha(e.target.value)} />
                        <button onClick={handleLogin} className="btn-red mb-4"><i className="fa-solid fa-sign-in-alt mr-2"></i> Entrar</button>
                        <p className="toggle-link" onClick={toggleForm}>Não tem conta? <span className="font-semibold">Cadastre-se</span></p>
                    </div>
                ) : (
                    <div className="form-section">
                        <input type="text" className="input-field" placeholder="👤 Nome completo" value={nome} onChange={e => setNome(e.target.value)} />
                        <input type="email" className="input-field" placeholder="📧 Email" value={email} onChange={e => setEmail(e.target.value)} />
                        <input type="password" className="input-field" placeholder="🔒 Crie uma senha" value={senha} onChange={e => setSenha(e.target.value)} />
                        <button onClick={handleCadastro} className="btn-red mb-4"><i className="fa-solid fa-user-plus mr-2"></i> Cadastrar</button>
                        <p className="toggle-link" onClick={toggleForm}>Já tem conta? <span className="font-semibold">Faça login</span></p>
                    </div>
                )}
            </div>
        </div>
    );
}


const alert = (msg) => showMessage(msg, true);

ReactDOM.createRoot(document.getElementById("root")).render(<AuthForm />);