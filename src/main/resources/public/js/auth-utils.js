// 🔐 Utilidades de autenticação - Proteção contra acesso não autorizado

// Verifica se usuário está logado, redireciona para login se não
async function checkAuth() {
    const userId = localStorage.getItem('userId');
    if (userId) {
        return parseInt(userId);
    }
    
    // Tenta validar com o servidor (sessão HTTP) - AGUARDA A RESPOSTA
    try {
        const res = await fetch('/usuarios/me', { credentials: 'include' });
        if (res.ok) {
            const data = await res.json();
            // Restaura localStorage se sessão for válida
            localStorage.setItem('userId', data.idUsuario);
            localStorage.setItem('userName', data.nome);
            localStorage.setItem('userEmail', data.email);
            return parseInt(data.idUsuario);
        } else {
            // Sessão inválida
            localStorage.clear();
            window.location.href = 'auth.html';
            return null;
        }
    } catch (err) {
        // Sem conexão ou erro - redireciona
        console.error('Erro ao validar autenticação:', err);
        localStorage.clear();
        window.location.href = 'auth.html';
        return null;
    }
}

// Pega dados do usuário logado
function getCurrentUser() {
    return {
        id: parseInt(localStorage.getItem('userId')),
        nome: localStorage.getItem('userName'),
        email: localStorage.getItem('userEmail')
    };
}

// Logout - limpa sessão e redireciona
function logout() {
    fetch('/usuarios/logout', { 
        method: 'POST',
        credentials: 'include' 
    })
        .then(() => {
            localStorage.clear();
            window.location.href = 'auth.html';
        })
        .catch(err => {
            console.error('Erro no logout:', err);
            localStorage.clear();
            window.location.href = 'auth.html';
        });
}

// Verifica se está na página de login e usuário já está logado
function redirectIfLoggedIn() {
    const userId = localStorage.getItem('userId');
    if (userId && window.location.pathname.includes('auth.html')) {
        window.location.href = 'index.html';
    }
}
