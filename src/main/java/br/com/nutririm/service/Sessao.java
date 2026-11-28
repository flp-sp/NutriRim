package br.com.nutririm.service;

import br.com.nutririm.model.Usuario;

/**
 * Usuário logado no momento (Singleton). Todas as telas consultam a mesma sessão.
 */
public final class Sessao {

    private static final Sessao INSTANCIA = new Sessao();

    private Usuario usuario;

    private Sessao() {
    }

    public static Sessao getInstancia() {
        return INSTANCIA;
    }

    public void iniciar(Usuario usuario) {
        this.usuario = usuario;
    }

    public void encerrar() {
        this.usuario = null;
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
}
