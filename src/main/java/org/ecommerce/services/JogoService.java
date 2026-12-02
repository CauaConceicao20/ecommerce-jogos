package org.ecommerce.services;

import org.ecommerce.dao.JogoDao;
import org.ecommerce.model.jogo.Jogo;

import java.sql.SQLException;
import java.util.List;

public class JogoService {

    private final JogoDao jogoDao = new JogoDao();

    public Jogo salvar(Jogo jogo) {
        return jogoDao.inserir(jogo);
    }

    public void atualizar(Jogo jogo) {
        jogoDao.atualizar(jogo);
    }

    public void desativar(Long id) {
        jogoDao.desativar(id);
    }

    public void deletar(Long id) throws SQLException {
        jogoDao.deletar(id);
    }

    public List<Jogo> listarTodos() {
        return jogoDao.listarTodos();
    }

    public int verificarEstoque(Long jogoId) {
        return jogoDao.verificarEstoque(jogoId);
    }

}
