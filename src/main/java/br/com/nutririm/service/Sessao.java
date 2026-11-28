package br.com.nutririm.service;

import br.com.nutririm.model.Usuario;
import br.com.nutririm.service.chatbot.HistoricoConversa;

/**
 * Usuário logado no momento (Singleton). Todas as telas consultam a mesma sessão.
 * Também guarda a memória da conversa do chatbot, que é trocada a cada login.
 *
 * Os métodos são synchronized porque o chatbot e o banco são acessados em segundo plano
 * (outra thread) enquanto a tela pode fazer login ou logout.
 */
public final class Sessao {

    private static final Sessao INSTANCIA = new Sessao();

    private Usuario usuario;
    private HistoricoConversa historicoConversa = new HistoricoConversa();

    private Sessao() {
    }

    public static Sessao getInstancia() {
        return INSTANCIA;
    }

    // cada login ganha uma memória nova; quem ainda tiver a antiga não mexe na do novo usuário
    public synchronized void iniciar(Usuario usuario) {
        this.usuario = usuario;
        this.historicoConversa = new HistoricoConversa();
    }

    public synchronized void encerrar() {
        this.usuario = null;
        this.historicoConversa = new HistoricoConversa();
    }

    public synchronized boolean isLogado() {
        return usuario != null;
    }

    public synchronized Usuario getUsuario() {
        return usuario;
    }

    // devolve o usuário já com o tipo certo, ex.: getUsuario(Nutricionista.class)
    public synchronized <T extends Usuario> T getUsuario(Class<T> tipo) {
        if (!tipo.isInstance(usuario)) {
            throw new IllegalStateException("Nenhum " + tipo.getSimpleName() + " logado");
        }
        return tipo.cast(usuario);
    }

    // true se o usuário logado agora é o mesmo (mesmo tipo e mesmo id) que o informado
    public synchronized boolean isMesmoUsuario(Usuario outro) {
        return usuario != null && outro != null
                && usuario.getClass() == outro.getClass() && usuario.getId() == outro.getId();
    }

    public synchronized HistoricoConversa getHistoricoConversa() {
        return historicoConversa;
    }
}
