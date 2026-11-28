package org.ecommerce.services;

import org.ecommerce.dao.JogoDao;
import org.ecommerce.model.jogo.Jogo;

import java.util.List;

public class JogoService {

    private final JogoDao jogoDao = new JogoDao();

    public Jogo salvar(Jogo jogo) {
        return jogoDao.inserir(jogo);
    }

    public List<Jogo> listarTodos() {
        return jogoDao.listarTodos();
    }

    public int verificarEstoque(Long jogoId) {
        return jogoDao.verificarEstoque(jogoId);
    }

    public void reduzirEstoque(Long jogoId, int quantidade) {
        jogoDao.reduzirEstoque(jogoId, quantidade);
    }
}
