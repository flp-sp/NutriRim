package br.com.nutririm.service;

import br.com.nutririm.model.Usuario;
import br.com.nutririm.service.chatbot.HistoricoConversa;

/**
 * Usuário logado no momento (Singleton). Todas as telas consultam a mesma sessão.
 * Também guarda a memória da conversa do chatbot, que some quando o usuário sai.
 */
public final class Sessao {

    private static final Sessao INSTANCIA = new Sessao();

    private Usuario usuario;
    private final HistoricoConversa historicoConversa = new HistoricoConversa();

    private Sessao() {
    }

    public static Sessao getInstancia() {
        return INSTANCIA;
    }

    public void iniciar(Usuario usuario) {
        this.usuario = usuario;
        historicoConversa.limpar();
    }

    public void encerrar() {
        this.usuario = null;
        historicoConversa.limpar();
    }

    public boolean isLogado() {
        return usuario != null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    // devolve o usuário já com o tipo certo, ex.: getUsuario(Nutricionista.class)
    public <T extends Usuario> T getUsuario(Class<T> tipo) {
        if (!tipo.isInstance(usuario)) {
            throw new IllegalStateException("Nenhum " + tipo.getSimpleName() + " logado");
        }
        return tipo.cast(usuario);
    }

    public HistoricoConversa getHistoricoConversa() {
        return historicoConversa;
    }
}
