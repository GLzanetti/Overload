package br.com.overload.treinoservice.exception;

import br.com.overload.treinoservice.constants.Mensagens;

public class NomeJaUtilizadoException extends RuntimeException{

    public NomeJaUtilizadoException() {
        super(Mensagens.NOME_JA_UTILIZADO);
    }
}
