package br.com.overload.treinoservice.exception;

import br.com.overload.treinoservice.constants.Mensagens;

public class TreinoNaoEncontradoException extends RuntimeException{

    public TreinoNaoEncontradoException() {
        super(Mensagens.TREINO_NAO_ENCONTRADO);
    }
}
