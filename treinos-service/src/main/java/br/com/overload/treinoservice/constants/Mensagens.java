package br.com.overload.treinoservice.constants;

public final class Mensagens {

    private Mensagens() {
    }

    public static final String NOME_OBRIGATORIO = "O nome é obrigatório.";

    public static final String NOME_TAMANHO_MAXIMO = "O nome deve ter no máximo {max} caracteres.";

    public static final String REQUISICAO_MAL_FORMATADA = "Corpo da requisição inválido ou mal formatado.";

    public static final String IDENTIFICACAO_AUSENTE = "Identificação do usuário ausente na requisição.";

    public static final String PARAMETRO_INVALIDO = "O parâmetro '%s' possui um valor inválido.";

    public static final String INTEGRIDADE_DE_DADOS_VIOLADA = "A operação conflita com dados já existentes.";

    public static final String ROTA_NAO_ENCONTRADA = "Essa rota não existe.";

    public static final String METODO_NAO_SUPORTADO = "O método HTTP, '%s', não é suportado para este endereço.";

    public static final String TIPO_CONTEUDO_NAO_SUPORTADO = "O tipo de conteúdo enviado não é suportado.";

    public static final String ERRO_INESPERADO = "Um erro inesperado aconteceu. Tente novamente.";

    public static final String TREINO_NAO_ENCONTRADO = "Treino não encontrado.";

    public static final String NOME_JA_UTILIZADO = "Já existe um treino com esse nome para esse usuário.";
}
